# Estado do projeto e próximos passos

Atualizado em 2026-12-06. Branch de trabalho: `main`.

## O que já está pronto

| Etapa | Commit | O que tem |
|---|---|---|
| Esqueleto | `8b2e645` | Spring Boot 4.1 + Java 21, PostgreSQL 17 + Flyway, Pug (spring-pug4j) + Tailwind v4, Docker (app, db, test, dev + assets) |
| Modelo | `f4763aa` | Course, Curriculum, CurricularComponent (Discipline, Activity), CurriculumComponent, Track; enums gravados como número (`@EnumeratedValue`) |
| Seed | `b15485f` | Matriz de Eng. Comp. 2024.1 em CSV (115 cadeiras, 44 obrigatórias, 71 optativas) e 4 trilhas sugeridas |
| Services | `e86487d` | Progresso, o que posso cursar, plano semestre a semestre; `CurriculumService.simulate` junta tudo |
| Requisitos + annotate | `2dc0ead` | Pré-requisitos e equivalências como árvore no banco (tabela `requirement`, V2); schema no topo de cada `@Entity`; código sem excesso de comentários |
| Design system | `c0231e6` | Base da identidade visual (tokens no Tailwind, logo, mixins de progresso e situação); a marca atual é **Integra**. Página `/design-system` |
| Instituição | `677f0f3` | `Institution 1 ◆ N Course` (V3); slug do curso único dentro da instituição; seed com a UFC |
| Requisitos como listas | — | Pré-requisito = auto-associação de `CurricularComponent` (`component_prerequisite`); equivalência = lista de alternativas (`component_equivalence`); V4 converte bancos antigos e remove a árvore; sai o `RequirementParser`; as regras (`Requirement` e subclasses) viram classes Java em `model/support/`, montadas das listas |
| Pré-requisito por matriz | — | O pré-requisito sai da cadeira e vai para o item da matriz (`CurriculumComponent`, V5 `curriculum_component_prerequisite`): a mesma cadeira exige coisas diferentes em cada curso (CB0707: CB0705 em Eng. Comp., TL0018 em Elétrica). A equivalência continua na cadeira |
| Campus e catálogo por instituição | — | `Institution ◆ Campus ◆ Course` (V6): o campus, como na API do SISU (`co_campus`, `no_campus`, município), e o slug do curso é único dentro do campus (Medicina em Fortaleza e em Sobral). O catálogo de cadeiras passa a ser da instituição, com o código único por instituição (UFC e UFRJ podem repetir códigos) |
| As 3 telas | — | Início com cards por instituição/campus; matriz por semestre com checkboxes, optativas, atividades, trilha e horas por semestre; resultado com progresso, disponibilidade e plano. `HomeController`, `CurriculumController`, `CurriculumPage` e mixins Pug |
| Campus, curso e trilhas | — | V7: campus é o espaço físico (Campus do Pici, Fortaleza/CE) e não o município; o curso ganha grau, modalidade e turno; a matriz ganha duração mínima/padrão/máxima em semestres. Trilhas sugeridas para os três cursos |

| Integração das telas | `0bec185`…`8a698ba` | Instituição ganha categoria, organização e sede (V8); slugs públicos (`/curricula/ufc-pici-engenharia-de-computacao-2024-1`); plano com limite de cadeiras e "adiar". O backend vai para `backend/` como API REST e sai o Pug |
| Front em Nuxt | — | `frontend/` (Nuxt 4): início, instituição, etapa 2 (o que já cursei), etapa 3 (plano com semestres no calendário) e Meus planos (`localStorage`) |

65 testes passando (`docker compose run --rm test`). Site em http://localhost:3000; especificação das telas em [ui/pages.md](ui/pages.md).

## Decisões já tomadas

- **Calculadora sem usuário:** escolhe o curso → marca o que cursou → vê o resultado. Nada do aluno é salvo; o estado fica na URL (e no `localStorage` como conveniência).
- **Sistema genérico** para qualquer curso de graduação; Eng. Comp. (UFC) é só o dado de exemplo.
- **Dados do seed** vêm das fontes públicas da UFC (estrutura curricular publicada), não do SIGAA logado.
- **Entidades em inglês**, interface em português. Entidade só para conceito, agente ou ator real do domínio.
- **Nomes que ficam:** `CurricularComponent` = a cadeira; `CurriculumComponent` = a cadeira dentro de uma matriz (natureza e semestre).
- **`Course`** tem `icon` (nome de ícone do Lucide) e `color`.
- **`StudyPlan` salvo** (simulação com link curto `/s/{code}`) fica para depois.

## Coleta de mais cursos

Engenharia Elétrica (2023.1) e Engenharia de Telecomunicações (2024.1) foram coletadas das fontes públicas da UFC e estão no seed, junto com Eng. Comp. 2024.1: 3 engenharias, 259 cadeiras no catálogo, os totais de cada curso conferidos no teste do seed. Fontes, CSVs e achados (inclusive o de pré-requisito por matriz) estão em [research/ufc-engineering/](research/ufc-engineering/README.md).

## Etapas (em ordem)

### 1. Identidade visual — feito (Integra)

A identidade aplicada é **Integra**: símbolo de rota, azul-petróleo, laranja e verde, com Space Grotesk + Inter. A página `/design-system` reúne tokens, logo, tipografia e componentes. A documentação anterior chamava essa direção de "Rumo". Falta só o ícone do curso (Lucide) no card.

**Resolvido (V6):** o código da cadeira é único por instituição, então outra universidade pode repetir códigos.

Direções consideradas:

| | Rota (aplicada) | "I" segmentado | Grade |
|---|---|---|---|
| Ideia | o caminho até a formatura | a integralização do curso | a grade que se vai marcando |
| Símbolo | rota com 3 marcos, o último maior | barra segmentada formando um "I" | grade 3×3 com casas marcadas |
| Cores | azul-petróleo `#0f4c5c`, laranja `#f28c28`, verde `#2a9d8f` | índigo `#3730a3`, verde-limão `#a3e635` | grafite `#1f2937`, amarelo `#facc15` |
| Fonte | Space Grotesk + Inter | Plus Jakarta Sans | IBM Plex Sans + Plex Mono |

Em qualquer uma: cores fixas no resultado (concluído = verde, pode cursar = destaque, bloqueado = cinza, trilha = selo na cor do curso) e uma página `/design-system` com logo, paleta, tipografia e componentes.

### 2. As 3 telas — implementadas (em revisão)

| Rota | Tela | Conteúdo |
|---|---|---|
| `GET /` | Início | Cards dos cursos agrupados por instituição/campus e escolha da estrutura curricular (a vigente pré-selecionada) |
| `GET /{instituição}/{campus}/{curso}/{estrutura}` | Marcar o que cursei | Matriz por semestre com checkbox nas disciplinas, campo de horas nas atividades, optativas, select de trilha e de horas por semestre |
| `GET /{instituição}/{campus}/{curso}/{estrutura}/result?done=...&h.CÓDIGO=...&track=...&maxHours=...` | Resultado | Barras de progresso, "pode cursar agora" (com o que falta nas bloqueadas) e o plano semestre a semestre |

- Tudo vem de `CurriculumService.listCourses()`, `groupedCourses()`, `page(...)` e `simulate(...)`.
- O resultado na URL permite salvar nos favoritos e compartilhar.
- `HomeController` e `CurriculumController` existem; os mixins reutilizáveis ficam em `templates/components/`.
- Cada curso tem uma ficha no card e no cabeçalho (grau, turno, carga horária, duração e campus com cidade/UF).
- A matriz e o resultado usam acordeões (`details`) para não despejar 115 itens de uma vez.
- Falta o ícone do curso (Lucide) no card e uma revisão de acessibilidade da matriz.

### 3. Refatoração geral (pedida)

- Reaproveitar código repetido entre os services (ordenação, montagem do `ComponentView`, filtros da matriz).
- Quebrar métodos longos em passos com nome claro (ex.: `StudyPlanService.plan` → `pendingItems`, `fillTerm`...).
- Conferir gargalos (consultas da matriz; o `default_batch_fetch_size` já evita o N+1).
- Código enxuto e fácil de entender; manter o diagrama igual ao código.

### 4. Entrega do trabalho (SMD0017)

- **README:** seções "Como usar" e "Orientação a objetos" (onde cada critério está no código).
- **`docs/class-diagram.md`:** gerar também o PNG; conferir que bate com o código.
- **`TEAM.txt`:** nome, matrícula, papel e quem fez o quê.

### Ideias registradas (opcionais)

- Comentário nas colunas numéricas (`COMMENT ON COLUMN requirement.kind IS '0 cadeira, 1 E, 2 OU'`, numa V3) e o annotate mostrando esse texto.
- Bloco curto de annotate nas subclasses (`Discipline`, `Activity`, `AllOfRequirement`...) apontando para a tabela da classe-mãe.
- `StudyPlan` salvo com link curto.

## Mapa dos critérios de POO (até agora)

| Critério | Onde |
|---|---|
| 7+ classes | ~30 classes (model, services, dto) |
| 3 heranças genuínas | `CurricularComponent` → `Discipline`, `Activity`; `Requirement` → `ComponentRequirement`, `RequirementGroup` → `AllOfRequirement`, `AnyOfRequirement` (as regras de requisito agora são classes Java em `model/support/`, sem JPA) |
| 2 abstratas/interfaces | `CurricularComponent`, `Requirement`, `RequirementGroup`, `BaseEntity` |
| Polimorfismo | `completedHours`, `hourGroup`, `isScheduledInTerms`, `kindLabel`; `isSatisfiedBy`, `missingFor`, `describe` |
| Associações | composição `Institution ◆ Course ◆ Curriculum ◆ CurriculumComponent`, `RequirementGroup ◆ Requirement`, `CurricularComponent ◆ Equivalence`; agregação `Track ◇ CurricularComponent`, `CurriculumComponent ◇ CurricularComponent` (pré-requisitos por matriz); simples `CurriculumComponent → CurricularComponent`; dependência services ..> `Curriculum`, `Transcript` |
| public/protected/private | campos `protected` em `CurricularComponent`, construtores `protected` (JPA), campos `private` |
| Estáticos | `CurricularComponent.HOURS_PER_CREDIT`, `Course.DEFAULT_ICON`; `Requirement.allOf`/`anyOf`, `Transcript.of` |
