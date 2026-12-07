# CLAUDE.md

Planejador de Curso: calculadora de integralização e plano de estudos para cursos de graduação.
Trabalho final de Programação Orientada a Objetos (SMD0017, UFC). O autor vai reimplementar o projeto à mão depois.

**Estado e próximos passos:** [docs/next-steps.md](docs/next-steps.md). Leia antes de continuar.

## Stack

`backend/`: Spring Boot 4.1 + Java 21, PostgreSQL 17 + Flyway, só API REST (`/api/**`). `frontend/`: Nuxt 4 (SSR) + bun + Tailwind v4, Vue com `<template lang="pug">`; o Nuxt repassa `/api/**` para o backend. Tudo em Docker.

```bash
cp .env.example .env
docker compose up --build                            # db + api + web: http://localhost:3000
docker compose up -d db api web-dev                  # front com hot reload
docker compose run --rm test                         # testes do backend (base courseplanner_test)
docker compose run --rm test mvn -B test -Dtest=SchemaAnnotationTest -Dannotate=write   # annotate
```

## Como trabalhar

- **Aprovação explícita** antes de avançar de etapa e antes de cada commit ("sim", "pode commitar", "pode seguir"). "Ótimo" ou "perfeito" não é aprovação.
- **Modelagem conceitual primeiro**: entidade só para conceito, agente ou ator real do domínio; nada de classe de propósito específico. Classificação que depende do contexto vira atributo da associação.
- **Explicações simples e objetivas**: frase curta + cardinalidade + um exemplo real; aprofundar só se pedirem.
- Respostas em português do Brasil.

## Convenções do código

- Pacotes por camada em `br.ufc.courseplanner` (backend): `model`, `repository`, `service`, `dto`, `controller`, `config`. O Java fica com o domínio e as regras; textos e formatos de tela ficam no front.
- **`model/`**: na raiz só entidades e os enums das colunas delas; o que não é entidade fica em `model/support/` (`BaseEntity`, `Transcript`, `HourGroup`, `Equivalence`, as regras de `Requirement`). `support/` vale para qualquer camada: em `service/support/` ficam os passos que os services usam (`StudyPriority`, `TermPlanner`, `ComponentNames`), para os services ficarem curtos.
- **Front (`frontend/app/`):** `components/` tem só `ui` (shadcn), `site` (layout), `common` (usados em várias telas) e `pages` (de uma tela, com o nome dela no arquivo: `PlanTermCard`); o nome do componente é o nome do arquivo. A raiz de cada componente tem o rótulo `integra-<tela ou pasta>-<nome>` (nunca `fb-`); o estilo fica no `<style>` dele, aninhado sob o rótulo, com `@apply`. Tokens e primitivas (`card`, `badge`, `btn-*`, `chip`, `field`) no `assets/css/main.css`. O estado do aluno fica na URL (`done`, `h.CODIGO`, `track`, `hours`, `courses`, `skip`); "Meus planos" no `localStorage` (`integra.plans`).
- **Dados reais apenas:** o seed só tem o que veio das fontes públicas (hoje, a UFC); nada de dados fictícios no site.
- **Nomes em inglês** no código; textos da interface em português.
- **Enums gravados como número fixo** (como o `enum` do Rails): campo `int value` com `@EnumeratedValue` no enum e `@Enumerated(EnumType.ORDINAL)` na entidade; coluna `SMALLINT` com CHECK e comentário na migration dizendo o que cada número significa. Discriminador de herança também numérico (`INTEGER`).
- **Sem excesso de comentários**: nada de Javadoc em tudo; comentário de uma linha só onde a regra não é óbvia.
- **Configuração por variáveis de ambiente**, documentadas no `.env.example` e validadas na subida (`PlannerProperties`).
- **Migrations**: nunca editar uma que já foi commitada; crie a próxima (`V3__...`). Depois de cada migration, rode o annotate.
- **Testes** onde há regra de verdade (modelo, services, seed); a base de testes é recriada a cada suíte.
- Commits em português, no formato `tipo(escopo): descrição`.
