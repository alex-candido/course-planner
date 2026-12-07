# Diagrama de classes

Representa o código entregue (backend Java, `backend/src/main/java/br/ufc/courseplanner`). Está dividido em duas partes para caber na tela: o **modelo** (`model` e `model.support`) e os **serviços e a API** (`service`, `service.support`, `controller`). Os *records* de `dto/` (as respostas da API) e os *repositories* (interfaces do Spring Data) não aparecem para não poluir.

Para gerar a imagem: abra este arquivo no GitHub (o Mermaid é desenhado na página) ou cole cada bloco em https://mermaid.live e exporte em PNG/SVG.

## 1. Modelo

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
    +int HOURS_PER_CREDIT$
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
    +credits() int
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
    +empty()$ Transcript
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

## 2. Serviços e API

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
    +hours(max)$ PlanOptions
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
  CurriculumService ..> ComponentNames : dependência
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

## Legenda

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
