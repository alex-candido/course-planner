# Integra Universidade · Planejador de Curso

Trabalho final de **Programação Orientada a Objetos (SMD0017)**, Universidade Federal do Ceará.

## 1. Equipe

Turma 01A.

| Nome | Matrícula | Curso | Papel | O que implementou |
|---|---|---|---|---|
| Alex Candido Mourão | 606243 | Engenharia de Computação | Base do sistema | Migrations do banco, models (entidades e regras de pré-requisito), repositories, diagrama de classes e seed com os dados da UFC (cursos, estruturas curriculares, cadeiras, pré-requisitos, equivalências e trilhas) |
| Ícaro Adriano de Santana Marreira | 609310 | Engenharia de Computação | Serviços da aplicação | Services (progresso, disponibilidade e plano de estudos), DTOs e controllers da API |
| José Herbet Vieira Câmara | 607864 | Engenharia Elétrica | Frontend | Páginas, componentes e composables do frontend, integração com a API e manual de instruções |

## 2. O projeto

O **Integra Universidade** é um planejador de curso: funciona como uma calculadora de integralização para cursos de graduação. O aluno escolhe a instituição e o curso, marca o que já cursou e recebe:

- **quanto falta** para se formar, por grupo de horas (obrigatórias, optativas e atividades);
- **o que pode cursar agora** e o que está bloqueado, com o pré-requisito que falta;
- **um plano semestre a semestre** até a formatura, respeitando pré-requisitos, carga por semestre e uma trilha de interesse opcional.

Não há cadastro nem login. Tudo o que o aluno marca fica no endereço da página (copiar o link compartilha o plano), e os planos salvos ficam no próprio navegador.

O sistema é genérico para qualquer curso de graduação. Os dados carregados são **reais**, tirados das fontes públicas da UFC (seção 7): o Campus do Pici, com Engenharia de Computação (2024.1), Engenharia Elétrica (2023.1) e Engenharia de Telecomunicações (2024.1), num catálogo de 259 cadeiras.

## 3. Manual de instruções

### 3.1 O que é preciso

- **Docker** com o **Compose** (Docker Desktop no Windows e no macOS; `docker` e `docker compose` no Linux).
- Portas livres: **3000** (site), **8080** (API) e **5437** (banco, opcional).

Não é preciso instalar Java, Maven, Node nem PostgreSQL: tudo roda em containers.

### 3.2 Como executar

Na pasta do projeto (onde está o `docker-compose.yml`):

```bash
cp .env.example .env          # no Windows (PowerShell): copy .env.example .env
docker compose up --build
```

A primeira vez demora alguns minutos (baixa as imagens e compila). Está pronto quando aparecer no log `Started CoursePlannerApplication` e o site responder.

| O quê | Endereço |
|---|---|
| Site | http://localhost:3000 |
| API (JSON) | http://localhost:8080/api/institutions |
| Documentação da API (Swagger) | http://localhost:8080/swagger-ui.html |

Na primeira subida o banco é criado e carregado com os dados da UFC. Para parar: `Ctrl+C` e depois `docker compose down` (os dados ficam guardados para a próxima vez).

### 3.3 Roteiro de uso

1. **Início**: busque "ufc" (ou "fortaleza") e clique no card da **UFC**.
2. **Instituição**: escolha **Engenharia de Computação** (há filtros por campus, turno e grau).
3. **Etapa 2, o que já cursei**:
   - marque as cadeiras que você já fez (há "marcar todas" em cada semestre);
   - informe as horas de atividades (complementares e extensão);
   - o painel à direita mostra o progresso e avisa incoerências: marque **Cálculo II** sem **Cálculo I** e veja o alerta de pré-requisito;
   - clique em **Ver meu plano**.
4. **Etapa 3, o plano**:
   - veja quanto falta e a formatura prevista;
   - escolha uma **trilha** (as optativas dela vêm primeiro, marcadas com ★), a **carga** e o limite de **cadeiras** por semestre;
   - em cada semestre, **adiar** tira a cadeira dali (o que depende dela desce junto) e **+ adicionar cadeira** põe uma cadeira ali (só aparece o que tem os pré-requisitos cumpridos antes);
   - "Seus ajustes" mostra o efeito de cada mudança, e o ✕ desfaz;
   - as abas **Pode cursar agora**, **Bloqueadas** (com o que falta) e **Cursadas** completam a visão;
   - **Salvar plano** guarda o plano no navegador.
5. **Meus planos** (no topo): abrir, duplicar, renomear ou apagar os planos salvos.

### 3.4 Problemas comuns

| Sintoma | Solução |
|---|---|
| `port is already allocated` | Outra aplicação usa a porta. Troque no `.env` (`INTEGRA_WEB_PORT`, `INTEGRA_API_PORT`, `INTEGRA_DB_PORT`) e suba de novo. |
| `required variable INTEGRA_... is missing` | Falta o `.env`: rode `cp .env.example .env`. |
| O site abre, mas sem instituições | A API ainda está subindo: espere o `Started CoursePlannerApplication` e recarregue. |
| Quero começar do zero | `docker compose down -v` apaga o banco; na próxima subida ele é recarregado. |

### 3.5 Acessar o banco (opcional)

Com o projeto no ar, conecte um cliente PostgreSQL (DBeaver, extensão do VS Code) em `localhost:5437`, banco `courseplanner`, usuário e senha `courseplanner`.

## 4. Arquitetura

| Parte | Tecnologia | Papel |
|---|---|---|
| `backend/` | Java 21, Spring Boot 4, Spring Data JPA, Flyway, Lombok | O domínio, as regras e a API JSON em `/api/**` |
| `frontend/` | Nuxt 4 (Vue), Tailwind CSS | As páginas; consome a API |
| banco | PostgreSQL 17 | Instituições, cursos, matrizes, cadeiras, pré-requisitos e trilhas |

O backend é organizado em camadas: `model` (entidades e regras) → `repository` (acesso ao banco) → `service` (progresso, disponibilidade e plano) → `controller` (API).

| API | O que devolve |
|---|---|
| `GET /api/institutions` | as instituições |
| `GET /api/institutions/{slug}` | os cursos da instituição, por campus |
| `GET /api/curricula/{slug}` | a estrutura curricular: cadeiras, pré-requisitos e trilhas |
| `GET /api/curricula/{slug}/check` | o progresso e os avisos de coerência do que o aluno marcou |
| `GET /api/curricula/{slug}/plan` | o plano até a formatura |

## 5. Diagrama de classes

O diagrama representa o código Java do backend (`backend/src/main/java/br/ufc/courseplanner`) e está dividido em duas partes: o **modelo** (`model` e `model.support`) e os **serviços e a API** (`service`, `service.support`, `controller`). As respostas da API (`dto/`) e os repositórios (interfaces do Spring Data) foram omitidos para não poluir.

> Para o documento final, cole cada bloco em https://mermaid.live e exporte a imagem em PNG ou SVG.

### 5.1 Modelo

```mermaid
classDiagram
  direction LR

  class BaseEntity {
    <<abstract>>
    -Long id
    +getId() Long
    +equals(Object) bool
    +hashCode() int
  }

  class Institution {
    -String slug
    -String acronym
    -String name
    -AdministrativeCategory category
    -AcademicOrganization organization
    -String city
    -String state
    +addCampus(slug, name, city) Campus
    +addComponent(component) CurricularComponent
  }

  class Campus {
    -String slug
    -String name
    -String city
    -String state
    -String country
    +addCourse(slug, name, icon, color) Course
  }

  class Course {
    +String DEFAULT_ICON$
    -String slug
    -String name
    -String icon
    -String color
    -Degree degree
    -Modality modality
    -Shift shift
    +addCurriculum(code, limits) Curriculum
    +currentCurriculum() Optional~Curriculum~
    +getPublicSlug() String
  }

  class Curriculum {
    -String code
    -boolean current
    -HourLimits limits
    -int minSemesters
    -int standardSemesters
    -int maxSemesters
    +include(component, nature, term) CurriculumComponent
    +addTrack(slug, name, description) Track
    +findTrack(slug) Optional~Track~
    +resolve(Transcript) Transcript
    +pendingFor(Transcript) List~CurriculumComponent~
    +markAsCurrent()
  }

  class HourLimits {
    <<record>>
    totalMinHours
    mandatoryHours
    electiveMinHours
    activityHours
    minHoursPerTerm
    maxHoursPerTerm
  }

  class CurricularComponent {
    <<abstract>>
    #String code
    #String name
    #int workloadHours
    -Set~Equivalence~ equivalences
    +completedHours(Transcript)* int
    +kindLabel()* String
    +isScheduledInTerms()* bool
    +hourGroup(Nature)* HourGroup
    +isCompletedBy(Transcript) bool
    +equivalence() Requirement
    +addEquivalence(alternative, code)
  }

  class Discipline {
    +completedHours(Transcript) int
    +kindLabel() String
    +isScheduledInTerms() bool
    +hourGroup(Nature) HourGroup
  }

  class Activity {
    -ActivityType type
    +completedHours(Transcript) int
    +kindLabel() String
    +isScheduledInTerms() bool
    +hourGroup(Nature) HourGroup
  }

  class CurriculumComponent {
    -Nature nature
    -Integer suggestedTerm
    -Set~CurricularComponent~ prerequisites
    +isMandatory() bool
    +hourGroup() HourGroup
    +prerequisite() Requirement
    +addPrerequisite(CurricularComponent)
    +canBeTakenBy(Transcript) bool
  }

  class Track {
    -String slug
    -String name
    -String description
    +add(CurricularComponent)
    +contains(CurricularComponent) bool
  }

  class Transcript {
    <<final>>
    -Set~String~ passedCodes
    -Map~String,Integer~ activityHours
    +of(passed, hours)$ Transcript
    +hasPassed(code) bool
    +hoursOf(code) int
    +withPassed(codes) Transcript
  }

  class Equivalence {
    <<record>>
    alternative
    code
  }

  class Requirement {
    <<abstract>>
    +isSatisfiedBy(Transcript)* bool
    +missingFor(Transcript)* List~String~
    +describe()* String
    +none()$ Requirement
    +allOf(codes)$ Requirement
    +anyOf(alternatives)$ Requirement
  }

  class RequirementGroup {
    <<abstract>>
    -List~Requirement~ children
    #connector()* String
    +describe() String
  }
  class ComponentRequirement {
    -String code
    +isSatisfiedBy(Transcript) bool
    +missingFor(Transcript) List~String~
    +describe() String
  }
  class AllOfRequirement {
    +isSatisfiedBy(Transcript) bool
    +missingFor(Transcript) List~String~
    #connector() String
  }
  class AnyOfRequirement {
    +isSatisfiedBy(Transcript) bool
    +missingFor(Transcript) List~String~
    #connector() String
  }

  class Nature {
    <<enumeration>>
    MANDATORY
    ELECTIVE
  }
  class HourGroup {
    <<enumeration>>
    MANDATORY
    ELECTIVE
    ACTIVITY
  }
  class ActivityType {
    <<enumeration>>
    FINAL_PROJECT
    INTERNSHIP
    COMPLEMENTARY
    EXTENSION
  }
  class AdministrativeCategory {
    <<enumeration>>
    FEDERAL
    STATE
    MUNICIPAL
    PRIVATE
  }
  class AcademicOrganization {
    <<enumeration>>
    UNIVERSITY
    FEDERAL_INSTITUTE
    UNIVERSITY_CENTER
    COLLEGE
  }
  class Degree {
    <<enumeration>>
    BACHELOR
    LICENTIATE
    TECHNOLOGIST
  }
  class Modality {
    <<enumeration>>
    IN_PERSON
    DISTANCE
    BLENDED
  }
  class Shift {
    <<enumeration>>
    MORNING
    AFTERNOON
    EVENING
    FULL_TIME
  }

  BaseEntity <|-- Institution
  BaseEntity <|-- Campus
  BaseEntity <|-- Course
  BaseEntity <|-- Curriculum
  BaseEntity <|-- CurricularComponent
  BaseEntity <|-- CurriculumComponent
  BaseEntity <|-- Track
  CurricularComponent <|-- Discipline
  CurricularComponent <|-- Activity
  Requirement <|-- ComponentRequirement
  Requirement <|-- RequirementGroup
  RequirementGroup <|-- AllOfRequirement
  RequirementGroup <|-- AnyOfRequirement

  Institution "1" *-- "*" Campus : composição
  Campus "1" *-- "*" Course : composição
  Institution "1" *-- "*" CurricularComponent : composição (catálogo)
  Course "1" *-- "1..*" Curriculum : composição
  Curriculum *-- HourLimits
  Curriculum "1" *-- "*" CurriculumComponent : composição
  Curriculum "1" *-- "*" Track : composição
  CurricularComponent "1" *-- "*" Equivalence : composição
  RequirementGroup "1" *-- "*" Requirement : composição (filhos)
  CurriculumComponent "*" --> "1" CurricularComponent : associação
  Track "*" o-- "*" CurricularComponent : agregação
  CurriculumComponent "*" o-- "*" CurricularComponent : agregação (pré-requisitos)
  Institution --> AdministrativeCategory
  Institution --> AcademicOrganization
  Course --> Degree
  Course --> Modality
  Course --> Shift
  CurriculumComponent --> Nature
  Activity --> ActivityType
  CurricularComponent ..> Transcript : dependência
  Requirement ..> Transcript : dependência
  CurricularComponent ..> Requirement : dependência (cria)
  CurriculumComponent ..> Requirement : dependência (cria)
  CurricularComponent ..> HourGroup : dependência
```

### 5.2 Serviços e API

```mermaid
classDiagram
  direction LR

  class InstitutionController {
    -CatalogService catalog
    +index(q, category, uf) List~InstitutionSummary~
    +show(slug) InstitutionDetail
  }
  class CurriculumController {
    -CurriculumService curricula
    +show(slug) CurriculumDetail
    +check(slug, done, params) TranscriptCheck
    +plan(slug, done, track, hours, courses, skip, add, params) PlanView
  }
  class StudentParams {
    <<final>>
    +done(list)$ List~String~
    +hours(params)$ Map~String,Integer~
  }

  class CatalogService {
    -InstitutionRepository institutions
    +search(q, category, uf) List~InstitutionSummary~
    +find(slug) Optional~InstitutionDetail~
  }
  class CurriculumService {
    -CurriculumRepository curricula
    -ProgressService progress
    -AvailabilityService availability
    -StudyPlanService studyPlan
    -Clock clock
    +detail(slug) Optional~CurriculumDetail~
    +check(slug, done, hours) Optional~TranscriptCheck~
    +plan(slug, done, hours, track, options) Optional~PlanView~
  }
  class ProgressService {
    +calculate(curriculum, transcript, track) ProgressReport
  }
  class AvailabilityService {
    +check(curriculum, transcript, track) AvailabilityReport
  }
  class StudyPlanService {
    ~int MAX_TERMS$
    +plan(curriculum, transcript, track, options) PlanResult
  }
  class TermPlanner {
    -List~CurriculumComponent~ pending
    -PlanOptions options
    -int missingElectiveHours
    -int term
    -Transcript planned
    +nextTerm() List~CurriculumComponent~
    +remaining() List~CurriculumComponent~
    +missingElectiveHours() int
  }
  class PlanOptions {
    <<record>>
    maxHoursPerTerm
    maxComponentsPerTerm
    deferred
    added
    maxHoursWithAdded
    +within(HourLimits) PlanOptions
    +isDeferred(code, term) bool
    +addedTerm(code) OptionalInt
    +without(adjustment) PlanOptions
  }
  class StudyPriority {
    <<record>>
    -Optional~Track~ track
    +compare(first, second) int
    +inTrack(CurriculumComponent) bool
  }
  class Comparator~T~ {
    <<interface>>
    +compare(first, second) int
  }
  class ComponentNames {
    <<record>>
    +of(Curriculum)$ ComponentNames
    +namesOf(codes) List~String~
  }
  class Semester {
    <<record>>
    year
    half
    +after(today)$ Semester
    +labelOf(term) String
  }
  class PlanChange {
    <<record>>
    kind
    code
    term
    raw
    +parseAll(kind, values)$ Stream~PlanChange~
  }
  class CoherenceAlerts {
    <<final>>
    +of(Curriculum, Transcript)$ List~CoherenceAlert~
  }
  class Text {
    <<final>>
    +plain(text)$ String
    +value(enum)$ String
    +blankToNull(value)$ String
  }
  class CurriculumSeeder {
    -PlannerProperties properties
    +run(args)
  }
  class ApplicationRunner {
    <<interface>>
    +run(args)
  }

  Comparator <|.. StudyPriority
  ApplicationRunner <|.. CurriculumSeeder

  InstitutionController --> CatalogService : associação
  CurriculumController --> CurriculumService : associação
  CurriculumController ..> StudentParams : dependência
  CurriculumController ..> PlanOptions : dependência (cria)
  CurriculumService --> ProgressService : associação
  CurriculumService --> AvailabilityService : associação
  CurriculumService --> StudyPlanService : associação
  CurriculumService ..> CoherenceAlerts : dependência
  CurriculumService ..> Semester : dependência
  CurriculumService ..> PlanChange : dependência
  CoherenceAlerts ..> ComponentNames : dependência
  CurriculumService ..> StudyPriority : dependência
  StudyPlanService ..> TermPlanner : dependência (cria)
  StudyPlanService ..> StudyPriority : dependência
  TermPlanner --> PlanOptions : associação
  AvailabilityService ..> StudyPriority : dependência
  AvailabilityService ..> ComponentNames : dependência
  CatalogService ..> Text : dependência
  ProgressService ..> Curriculum : dependência
  AvailabilityService ..> Curriculum : dependência
  StudyPlanService ..> Curriculum : dependência
  TermPlanner ..> Transcript : dependência
```

### 5.3 Legenda

| Símbolo | Significado |
|---|---|
| `<\|--` | herança (`extends`) |
| `<\|..` | implementa interface (`implements`) |
| `*--` | composição: a parte não existe sem o todo (apagar o todo apaga as partes) |
| `o--` | agregação: a parte existe por conta própria |
| `-->` | associação simples: guarda uma referência |
| `..>` | dependência: usa como parâmetro ou cria, sem guardar |
| `$` | atributo ou método estático |
| `*` depois do método | método abstrato |
| `+` `#` `-` `~` | `public`, `protected`, `private`, pacote |

## 6. Critérios de orientação a objetos

Onde cada critério do trabalho está no código. Caminhos a partir de `backend/src/main/java/br/ufc/courseplanner/`.

### a) Pelo menos 7 classes

O backend tem 62 tipos. As classes centrais do domínio:

| Classe | Papel |
|---|---|
| `model/Institution` | universidade (UFC), dona do catálogo de cadeiras |
| `model/Campus` | espaço físico (Campus do Pici) |
| `model/Course` | curso de graduação |
| `model/Curriculum` | estrutura curricular (a matriz 2024.1) |
| `model/CurricularComponent` | a cadeira (abstrata) |
| `model/Discipline`, `model/Activity` | disciplina e atividade (TCC, estágio, complementares, extensão) |
| `model/CurriculumComponent` | a cadeira dentro de uma matriz (natureza, semestre e pré-requisitos) |
| `model/Track` | trilha sugerida de optativas |
| `model/support/Transcript` | o histórico informado pelo aluno |
| `model/support/Requirement` e subclasses | as regras de pré-requisito e de equivalência |
| `service/*Service`, `service/support/TermPlanner` | progresso, disponibilidade e o plano |

### b) Pelo menos 3 heranças genuínas

| Herança | Por que é genuína |
|---|---|
| `Discipline extends CurricularComponent` | conta como cursada quando foi aprovada ou por equivalência (`model/Discipline.java:19`) |
| `Activity extends CurricularComponent` | conta pelas horas informadas, até a carga exigida (`model/Activity.java:29`) |
| `ComponentRequirement extends Requirement` | regra-folha: exige uma cadeira |
| `AllOfRequirement extends RequirementGroup extends Requirement` | exige todas as regras filhas (pré-requisitos "E") |
| `AnyOfRequirement extends RequirementGroup extends Requirement` | basta uma alternativa (equivalências "OU") |

O progresso, o plano e a disponibilidade tratam qualquer cadeira como `CurricularComponent` e qualquer regra como `Requirement`, sem `if` por tipo. As regras formam o padrão **Composite**: um grupo contém regras, que podem ser outros grupos.

### c) Pelo menos 5 associações, com os 4 tipos

| Tipo | Onde |
|---|---|
| **Composição** | `Institution ◆ Campus ◆ Course ◆ Curriculum ◆ CurriculumComponent` e `Curriculum ◆ Track`, com `@OneToMany(cascade = ALL, orphanRemoval = true)` em `model/Institution.java:45`, `model/Campus.java:42`, `model/Course.java:55` e `model/Curriculum.java:48` e `:51`; `RequirementGroup` compõe as regras filhas |
| **Agregação** | `Track` agrupa cadeiras que existem sem ela (`model/Track.java:34`, `@ManyToMany`); os pré-requisitos de `CurriculumComponent` (`model/CurriculumComponent.java:43`) |
| **Associação simples** | `CurriculumComponent → CurricularComponent` (`model/CurriculumComponent.java:32`); `CurriculumService → ProgressService`, `AvailabilityService` e `StudyPlanService` (`service/CurriculumService.java:46-48`); `TermPlanner → PlanOptions` (`service/support/TermPlanner.java:13`) |
| **Dependência** | `CurricularComponent.completedHours(Transcript)` e `Requirement.isSatisfiedBy(Transcript)` recebem o histórico sem guardá-lo; `StudyPlanService` cria o `TermPlanner` (`service/StudyPlanService.java:27`) |

### d) 2 classes abstratas ou interfaces

| Tipo | O que abstrai |
|---|---|
| `abstract class CurricularComponent` (`model/CurricularComponent.java:36`) | "quanto desta cadeira o aluno cumpriu": `completedHours`, `kindLabel`, `isScheduledInTerms` e `hourGroup` são abstratos (linhas 67 a 73) |
| `abstract class Requirement` (`model/support/Requirement.java:6`) | "esta regra está cumprida?": `isSatisfiedBy`, `missingFor` e `describe` |
| `abstract class RequirementGroup` (`model/support/RequirementGroup.java:7`) | método-gabarito `describe()` (linha 17) que usa o `connector()` abstrato ("E" ou "OU") |
| `StudyPriority implements Comparator` (`service/support/StudyPriority.java:9`) | a ordem em que as cadeiras pendentes são sugeridas |
| `CurriculumSeeder implements ApplicationRunner` (`config/CurriculumSeeder.java:37`) | a carga dos dados na subida |

### e) Pelo menos 3 chamadas polimórficas

| Chamada | Onde | O que muda conforme a subclasse |
|---|---|---|
| `getComponent().completedHours(transcript)` | `service/ProgressService.java:35`, `model/CurricularComponent.java:76` | disciplina: tudo ou nada; atividade: as horas informadas |
| `getComponent().isScheduledInTerms()` | `service/StudyPlanService.java:53` | a disciplina entra num semestre; complementares e extensão ficam "ao longo do curso" |
| `component.kindLabel()` | `dto/ComponentView.java:26` | "Disciplina" ou o tipo da atividade ("Trabalho de Conclusão de Curso"…) |
| `component.hourGroup(nature)` | `model/CurriculumComponent.java:61` | em qual grupo de horas a cadeira conta |
| `prerequisite().isSatisfiedBy(transcript)` | `model/CurriculumComponent.java:78`, `service/CurriculumService.java:132`, `service/support/TermPlanner.java:47` | uma cadeira, todas (E) ou uma das alternativas (OU) |
| `prerequisite().missingFor(transcript)` | `service/AvailabilityService.java:26` | o que falta, conforme a regra |

### f) Modificadores public, protected e private

- **public**: a interface das classes (`Curriculum.resolve` em `model/Curriculum.java:83`, `Transcript.of`…).
- **protected**: `code`, `name` e `workloadHours` de `CurricularComponent` (`model/CurricularComponent.java:45-51`), usados pelas subclasses; os construtores protegidos das entidades (`model/Discipline.java:11`); `RequirementGroup.connector()` (`model/support/RequirementGroup.java:14`).
- **private**: os atributos das entidades (`model/Curriculum.java:28-52`), lidos por getters que o Lombok gera (`@Getter` na classe; coleções têm getter próprio que devolve cópia só de leitura) e os métodos auxiliares dos services (`service/StudyPlanService.java:58`).

### g) Atributo e método estáticos (além do main)

- **Atributos**: `Course.DEFAULT_ICON` (`model/Course.java:26`); `StudyPlanService.MAX_TERMS` (`service/StudyPlanService.java:23`).
- **Métodos** (fábricas): `Requirement.none()`, `allOf()` e `anyOf()` (`model/support/Requirement.java:13-29`), `Transcript.of()` (`model/support/Transcript.java:19`), `Semester.after()` (`service/support/Semester.java:6`), `CoherenceAlerts.of()` (`service/support/CoherenceAlerts.java:20`) e `ComponentNames.of()` (`service/support/ComponentNames.java:12`).

### h) Diagrama de classes

Seção 5: o modelo e os serviços, com herança, os 4 tipos de associação, abstratos, estáticos e modificadores.

### i) Manual de instruções

Seção 3: o que é preciso, como executar, roteiro de uso e problemas comuns.

### Padrões de projeto usados

| Padrão | Onde |
|---|---|
| **Composite** | `Requirement`, `RequirementGroup`, `AllOfRequirement` e `AnyOfRequirement` |
| **Template Method** | `RequirementGroup.describe()` chama o `connector()` das subclasses |
| **Strategy** | `StudyPriority` (um `Comparator`) define a ordem das sugestões |
| **Factory Method** | `Requirement.allOf`, `anyOf` e `none`, `Transcript.of`, `ComponentView.of` |
| **Value Object** | `Transcript` (imutável), `PlanOptions`, `HourLimits` |

## 7. Fontes dos dados

Todos os dados vêm de fontes públicas da UFC (páginas das coordenações, Projetos Pedagógicos dos Cursos e a lista pública de currículos do SIGAA), sem nenhum acesso com login.

| Curso | Estrutura | Cadeiras | Carga horária (obrigatórias + optativas + atividades) |
|---|---|---|---|
| Engenharia de Computação | 2024.1 | 115 | 2400 + 512 + 688 = 3600 h |
| Engenharia Elétrica | 2023.1 | 94 | 2624 + 576 + 588 = 3788 h |
| Engenharia de Telecomunicações | 2024.1 | 86 | 2128 + 768 + 704 = 3600 h |

Os documentos originais, os links de cada fonte e o script que coleta e confere os dados (`sigaa.py`) ficam em um projeto separado, o coletor que deu origem a este (`curriculum-crawler`).
