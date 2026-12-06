# CLAUDE.md

Planejador de Curso: calculadora de integralização e plano de estudos para cursos de graduação.
Trabalho final de Programação Orientada a Objetos (SMD0017, UFC). O autor vai reimplementar o projeto à mão depois.

**Estado e próximos passos:** [docs/next-steps.md](docs/next-steps.md). Leia antes de continuar.

## Stack

Spring Boot 4.1 + Java 21, PostgreSQL 17 + Flyway, páginas em Pug (spring-pug4j) + Tailwind v4, tudo em Docker.

```bash
cp .env.example .env
docker compose up --build                            # app em http://localhost:8080
docker compose --profile dev up db dev assets        # desenvolvimento (Pug e CSS sem rebuild)
docker compose run --rm test                         # testes (base courseplanner_test)
docker compose run --rm test mvn -B test -Dtest=SchemaAnnotationTest -Dannotate=write   # annotate
```

## Como trabalhar

- **Aprovação explícita** antes de avançar de etapa e antes de cada commit ("sim", "pode commitar", "pode seguir"). "Ótimo" ou "perfeito" não é aprovação.
- **Modelagem conceitual primeiro**: entidade só para conceito, agente ou ator real do domínio; nada de classe de propósito específico. Classificação que depende do contexto vira atributo da associação.
- **Explicações simples e objetivas**: frase curta + cardinalidade + um exemplo real; aprofundar só se pedirem.
- Respostas em português do Brasil.

## Convenções do código

- Pacotes por camada em `br.ufc.courseplanner`: `model`, `repository`, `service`, `dto`, `controller`, `config`.
- **`model/`**: na raiz só entidades e os enums das colunas delas; o que não é entidade fica em `model/support/` (`BaseEntity`, `Transcript`, `HourGroup`, `Equivalence`, as regras de `Requirement`). `support/` vale para qualquer camada: em `service/support/` ficam os passos que os services usam (`StudyPriority`, `TermPlanner`, `ComponentNames`), para os services ficarem curtos.
- **Rótulo nos componentes** (como o `fb-` do gandalf, com o prefixo do produto): a raiz de cada mixin Pug tem a classe `integra-<arquivo>-<mixin>` (`components/ui.pug` + `progressBar` → `integra-ui-progress-bar`); as páginas, `integra-page-<nome>`. Elementos internos com nome curto e composto (`progress-bar-track`), estados com `is-*`. O estilo fica em `assets/components/<arquivo>.css`, aninhado sob o rótulo; o `app.tailwind.css` só tem tokens e primitivas (`card`, `badge`, `btn-*`).
- **Layout:** `+siteHeader`, `+siteFooter`, `+container` e `+section` em `components/layout.pug`. **htmx e Alpine.js** já carregados em todas as páginas, para usar quando precisar.
- **Nomes em inglês** no código; textos da interface em português.
- **Enums gravados como número fixo** (como o `enum` do Rails): campo `int value` com `@EnumeratedValue` no enum e `@Enumerated(EnumType.ORDINAL)` na entidade; coluna `SMALLINT` com CHECK e comentário na migration dizendo o que cada número significa. Discriminador de herança também numérico (`INTEGER`).
- **Sem excesso de comentários**: nada de Javadoc em tudo; comentário de uma linha só onde a regra não é óbvia.
- **Configuração por variáveis de ambiente**, documentadas no `.env.example` e validadas na subida (`PlannerProperties`).
- **Migrations**: nunca editar uma que já foi commitada; crie a próxima (`V3__...`). Depois de cada migration, rode o annotate.
- **Testes** onde há regra de verdade (modelo, services, seed); a base de testes é recriada a cada suíte.
- Commits em português, no formato `tipo(escopo): descrição`.
