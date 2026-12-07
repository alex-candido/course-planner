# Plano de implementação da equipe

O projeto pronto neste repositório é a referência. A equipe o reimplementa à mão, em três frentes que andam em paralelo e se encontram em contratos combinados no início.

> Os nomes abaixo são provisórios (escolhidos ao acaso). Troque pelos nomes reais da equipe antes de entregar.

| Quem | Frente | Pastas |
|---|---|---|
| **Ana Ribeiro** | Domínio e dados: entidades, regras de requisito, banco e seed | `backend/.../model`, `repository`, `config`, `resources/db`, `resources/seed` |
| **Bruno Teixeira** | Regras de negócio e API: progresso, disponibilidade, plano, endpoints | `backend/.../service`, `dto`, `controller` |
| **Carla Menezes** | Site: páginas, componentes, estado na URL, Meus planos | `frontend/` |

Cada um é dono da sua frente, mas **todos programam orientação a objetos**: a Ana fica com a modelagem (herança, associações, polimorfismo das regras); o Bruno, com os serviços e o algoritmo do plano; a Carla, com o consumo da API e a interface.

## Contratos (semana 1, os três juntos)

Antes de cada um seguir sozinho, fecham juntos:

1. **Diagrama de classes** (`docs/class-diagram.md`): entidades, cardinalidades e nomes. Dono: Ana.
2. **Formato da API**: os records de `dto/` (`InstitutionSummary`, `CurriculumDetail`, `TranscriptCheck`, `PlanView`) e as rotas. Dono: Bruno. O OpenAPI (`/v3/api-docs`) passa a ser o contrato com o front.
3. **Telas e URL**: `docs/ui/pages.md` e os parâmetros (`done`, `h.CODIGO`, `track`, `hours`, `courses`, `skip`, `add`). Dona: Carla.

Mudou um contrato depois? Quem muda avisa os outros dois no PR.

## Fases

| Fase | Ana (domínio) | Bruno (API) | Carla (site) |
|---|---|---|---|
| **1. Base** | Docker do banco, Flyway V1, `BaseEntity`, enums gravados como número | Spring Boot, `Clock`, springdoc, esqueleto dos controllers devolvendo dados fixos de teste | Nuxt + Tailwind + Pug, tokens e primitivas (`card`, `btn`, `chip`), layout (`site/`) |
| **2. Catálogo** | `Institution`, `Campus`, `Course`, `Curriculum` + seed da UFC | `CatalogService`, `GET /api/institutions` e `/{slug}` | Início (busca e filtros na URL) e página da instituição |
| **3. Matriz** | `CurricularComponent` (`Discipline`, `Activity`), `CurriculumComponent`, `Track`, `Requirement` (pré-requisito e equivalência), `Transcript` | `ProgressService`, alertas de coerência, `GET /curricula/{slug}` e `/check` | Etapa 2: seções por semestre, optativas, atividades com horas, painel ao vivo |
| **4. Plano** | Ajustes de modelo que o plano pedir; testes do seed (cargas horárias conferidas) | `AvailabilityService`, `StudyPlanService` + `TermPlanner`, `PlanOptions` (carga, adiar, adicionar), `GET /plan` | Etapa 3: resumo, opções, abas (Plano, Pode cursar, Bloqueadas, Cursadas), adiar/adicionar, Meus planos |
| **5. Fechamento** | Diagrama de classes final | Testes dos services e da API | Revisão visual e de acessibilidade |

Na fase 1 a Carla não espera a API: usa as rotas com dados fixos de teste do Bruno. A partir da fase 2, só dados reais do seed.

## Pontos de encontro

- **Fim da fase 2:** a Carla busca "ufc" no site e chega na página da instituição com dados do banco.
- **Fim da fase 3:** marcar cadeiras na etapa 2 atualiza o progresso e os alertas.
- **Fim da fase 4:** o plano completo, com adiar, adicionar e salvar.

## Como trabalhar

- Uma branch por tarefa (`ana/requisitos`, `bruno/plano`, `carla/etapa-2`) e PR revisado por um dos outros dois antes do merge.
- Commits em português, `tipo(escopo): descrição`.
- Teste junto com a regra: modelo e seed (Ana), services e API (Bruno). O site é conferido no navegador (Carla).
- `docker compose run --rm test` verde antes de abrir o PR.

## Apresentação

Cada um apresenta a sua frente, na ordem do fluxo do aluno:

1. **Ana:** o domínio e o diagrama de classes (herança `CurricularComponent`, regras `Requirement`).
2. **Bruno:** como o plano é calculado (prioridade, pré-requisitos, carga, adiar e adicionar).
3. **Carla:** a demonstração no site, da busca da instituição até salvar o plano.
