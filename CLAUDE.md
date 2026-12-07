# CLAUDE.md

Integra Universidade: planejador de curso, uma calculadora de integralização e plano de estudos para cursos de graduação.
Trabalho final de Programação Orientada a Objetos (SMD0017, UFC). O autor vai reimplementar o projeto à mão depois.

**Documentação:** [docs/documentacao.md](docs/documentacao.md) é o documento único da entrega (vira o Word/PDF): manual, arquitetura, diagrama de classes e critérios de POO com arquivo e linha. Mudou o código citado? Atualize as referências e o diagrama. As fontes dos dados e o coletor do SIGAA ficam no projeto separado `curriculum-crawler` (pasta irmã).

## Stack

`backend/`: Spring Boot 4.1 + Java 21 + Lombok (`@Getter`, `@RequiredArgsConstructor`), PostgreSQL 17 + Flyway, só API REST (`/api/**`). `frontend/`: Nuxt 4 (SSR) + bun + Tailwind v4, Vue com `<template lang="pug">`; o Nuxt repassa `/api/**` para o backend. Tudo em Docker.

```bash
cp .env.example .env
docker compose up --build                            # db + api + web: http://localhost:3000
docker compose up -d db api web-dev                  # front com hot reload
```

## Como trabalhar

- **Aprovação explícita** antes de avançar de etapa e antes de cada commit ("sim", "pode commitar", "pode seguir"). "Ótimo" ou "perfeito" não é aprovação.
- **Modelagem conceitual primeiro**: entidade só para conceito, agente ou ator real do domínio; nada de classe de propósito específico. Classificação que depende do contexto vira atributo da associação.
- **Explicações simples e objetivas**: frase curta + cardinalidade + um exemplo real; aprofundar só se pedirem.
- Respostas em português do Brasil.

## Convenções do código

- Pacotes por camada em `br.ufc.courseplanner` (backend): `model`, `repository`, `service`, `dto`, `controller`, `config`. O Java fica com o domínio e as regras; textos e formatos de tela ficam no front.
- **`model/`**: na raiz só entidades e os enums das colunas delas; o que não é entidade fica em `model/support/` (`BaseEntity`, `Transcript`, `HourGroup`, `Equivalence`, as regras de `Requirement`). `support/` vale para qualquer camada: em `service/support/` ficam os passos que os services usam (`StudyPriority`, `TermPlanner`, `ComponentNames`), para os services ficarem curtos.
- **Front (`frontend/app/`):** `components/` tem uma pasta por página (`home`, `institutions`, `curricula`, `plan`, `plans`) mais `site` (layout) e `common` (usados em várias páginas); arquivo com nome curto e o Nuxt prefixa a pasta (`plan/TermCard.vue` → `<PlanTermCard>`). A raiz de cada componente tem o rótulo `integra-<pasta>-<arquivo>` (`integra-plan-term-card`; nunca `fb-`). Dados: `composables/api/useX.ts` devolve as funções `fetchX` (`$fetch`); a página chama com `useAsyncData` e `useSeoMeta`; o estado de busca fica em composables como `useInstitutionSearch` (filtros na URL, `update(patch)`). Tipos gerados do OpenAPI (`bun run api:types` → `types/api.d.ts`, atalhos em `types/integra.ts`). Templates em Pug; o estilo fica no `<style>` dele, aninhado sob o rótulo, com `@apply`. Tokens e primitivas (`card`, `badge`, `btn-*`, `chip`, `field`) no `assets/css/main.css`. O estado do aluno fica na URL (`done`, `h.CODIGO`, `track`, `hours`, `courses`, `skip`); "Meus planos" no `localStorage` (`integra.plans`).
- **Dados reais apenas:** o seed só tem o que veio das fontes públicas (hoje, a UFC); nada de dados fictícios no site.
- **Nomes em inglês** no código; textos da interface em português.
- **Enums gravados como número fixo** (como o `enum` do Rails): campo `int value` com `@EnumeratedValue` no enum e `@Enumerated(EnumType.ORDINAL)` na entidade; coluna `SMALLINT` com CHECK e comentário na migration dizendo o que cada número significa. Discriminador de herança também numérico (`INTEGER`).
- **Sem comentários no código**: o código precisa se explicar pelos nomes (o professor avalia um projeto enxuto). Só têm comentários os CSVs do seed, as rotas dos controllers e as migrations.
- **Configuração por variáveis de ambiente**, documentadas no `.env.example` e validadas na subida (`PlannerProperties`).
- **Migrations**: uma por model (`V1__create_institution` … `V7__create_track`); nunca editar uma que já foi commitada, crie a próxima (`V8__...`).
- Commits em português, no formato `tipo(escopo): descrição`.
