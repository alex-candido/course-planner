# Integra · Planejador de Curso

**Quanto falta para você se formar?** Escolha o seu curso de graduação, marque o que já cursou e descubra:

- quanto falta em componentes obrigatórios, optativos e atividades;
- o que você já pode cursar agora (pré-requisitos cumpridos), com filtro por trilha;
- um plano semestre a semestre até a formatura.

Funciona como uma calculadora: sem cadastro e sem login. Trabalho final de Programação Orientada a Objetos (SMD0017, UFC).

> Documentação completa (manual, diagrama de classes e critérios de POO): [docs/documentacao.md](docs/documentacao.md).

## Como rodar

Só é preciso ter o **Docker** (com o Compose). O projeto tem duas partes: `backend/` (API Spring Boot) e
`frontend/` (site em Nuxt, que repassa `/api/**` para o backend).

```bash
cp .env.example .env
docker compose up --build              # banco + API + site: http://localhost:3000 (API em :8080)
```

### Desenvolvimento (editar e ver na hora)

```bash
docker compose up -d db api web-dev    # site com hot reload em http://localhost:3000
```

Depois de criar um componente `.vue` novo, se as classes do Tailwind não aparecerem: `docker compose restart web-dev`.

### Testes

```bash
docker compose run --rm test
```

## Como usar

Passo a passo para executar e um roteiro de uso: seção 3 de [docs/documentacao.md](docs/documentacao.md).

## Arquitetura

- **backend/**: Spring Boot 4 (Java 21), PostgreSQL com migrations Flyway; só API JSON em `/api/**`.
- **frontend/**: Nuxt 4 (SSR) + bun, Tailwind v4, componentes Vue com `<template lang="pug">`.

| API | O que devolve |
|---|---|
| `GET /api/institutions` | instituições (busca e filtros rodam no site) |
| `GET /api/institutions/{slug}` | cursos da instituição, por campus |
| `GET /api/curricula/{slug}` | a estrutura curricular: cadeiras, pré-requisitos e trilhas |
| `GET /api/curricula/{slug}/check?done=…&h.CODIGO=…` | progresso e avisos de coerência (etapa 2) |
| `GET /api/curricula/{slug}/plan?…&track=&hours=&courses=&skip=&add=` | plano até a formatura, com os semestres no calendário |

Camadas do backend: `model` (entidades e regras) → `repository` (Spring Data) → `service` (progresso, disponibilidade, plano) → `controller` (API). Diagrama de classes: seção 5 de [docs/documentacao.md](docs/documentacao.md).

## Orientação a objetos

Onde cada critério do trabalho final está no código (arquivo e linha): seção 6 de [docs/documentacao.md](docs/documentacao.md).
