# Diagrama de classes

Sempre igual ao código entregue. O modelo (`br.ufc.courseplanner.model`; o que não é entidade fica em `model.support`, como o `Transcript`, o `HourGroup`, a `Equivalence` e as regras de requisito, montadas em memória a partir das listas do banco), os services (`br.ufc.courseplanner.service`) e os controllers (`br.ufc.courseplanner.controller`).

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
    +addCampus(slug, name, city) Campus
    +addComponent(component) CurricularComponent
  }

  class Campus {
    -String slug
    -String name
    -String city
    +addCourse(slug, name, icon, color) Course
  }

  class Course {
    +String DEFAULT_ICON$
    -String slug
    -String name
    -String icon
    -String color
    +addCurriculum(code, limits) Curriculum
    +currentCurriculum() Optional~Curriculum~
  }

  class Curriculum {
    -String code
    -boolean current
    -HourLimits limits
    +include(component, nature, term) CurriculumComponent
    +addTrack(slug, name, description) Track
    +findTrack(slug) Optional~Track~
    +resolve(Transcript) Transcript
    +pendingFor(Transcript) List~CurriculumComponent~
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

  class Transcript {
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
  }
  class AllOfRequirement {
    #connector() String
  }
  class AnyOfRequirement {
    #connector() String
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
  CurriculumComponent "*" --> "1" CurricularComponent : associação
  CurriculumComponent --> Nature
  Activity --> ActivityType
  Track "*" o-- "*" CurricularComponent : agregação
  RequirementGroup "1" *-- "*" Requirement : composição (filhos)
  CurriculumComponent "*" o-- "*" CurricularComponent : agregação (pré-requisitos, por matriz)
  CurricularComponent "1" *-- "*" Equivalence : composição (equivalências)
  CurricularComponent ..> Requirement : dependência (cria)
  CurriculumComponent ..> Requirement : dependência (cria)
  CurricularComponent ..> Transcript : dependência
  Requirement ..> Transcript : dependência
  CurricularComponent ..> HourGroup : dependência

  class CurriculumService {
    -CourseRepository courses
    -CurriculumRepository curricula
    +listCourses() List~CourseOption~
    +groupedCourses() List~InstitutionGroup~
    +page(institution, campus, course, code, transcript, track, maxHours) Optional~CurriculumPage~
    +find(institution, campus, course, code) Optional~Curriculum~
    +simulate(institution, campus, course, code, transcript, track, maxHours) Optional~Simulation~
  }
  class ProgressService {
    +calculate(curriculum, transcript, track) ProgressReport
  }
  class AvailabilityService {
    +check(curriculum, transcript, track) AvailabilityReport
  }
  class StudyPlanService {
    ~int MAX_TERMS$
    +plan(curriculum, transcript, track, maxHours) PlanResult
  }
  class StudyPriority {
    <<record>>
    -Optional~Track~ track
    +compare(first, second) int
    +inTrack(CurriculumComponent) bool
  }
  class TermPlanner {
    -List~CurriculumComponent~ pending
    -int maxHoursPerTerm
    -int missingElectiveHours
    -Transcript planned
    +nextTerm() List~CurriculumComponent~
    +remaining() List~CurriculumComponent~
    +missingElectiveHours() int
  }
  class ComponentNames {
    <<record>>
    +of(Curriculum)$ ComponentNames
    +namesOf(codes) List~String~
  }
  class TranscriptQuery {
    +from(done, params)$ Transcript
    +blankToNull(value)$ String
  }
  class HomeController {
    +index(model) String
    +designSystem() String
  }
  class CurriculumController {
    +show(institution, campus, course, curriculum, done, track, maxHours, params, model) String
    +result(institution, campus, course, curriculum, done, track, maxHours, params, request, model) String
  }

  CurriculumService --> ProgressService : associação
  CurriculumService --> AvailabilityService : associação
  CurriculumService --> StudyPlanService : associação
  ProgressService ..> Curriculum : dependência
  AvailabilityService ..> Curriculum : dependência
  StudyPlanService ..> Curriculum : dependência
  AvailabilityService ..> StudyPriority : dependência
  AvailabilityService ..> ComponentNames : dependência
  StudyPlanService ..> StudyPriority : dependência
  StudyPlanService ..> TermPlanner : dependência (cria)
  HomeController ..> CurriculumService : dependência
  CurriculumController ..> CurriculumService : dependência
  CurriculumController ..> TranscriptQuery : dependência
```

Os services devolvem *records* de `dto/` (`CourseOption`, `InstitutionGroup`, `CampusGroup`, `CourseInfo`, `CurriculumPage`, `Simulation`, `ProgressReport`, `ProgressBar`, `AvailabilityReport`, `ComponentView`, `PlanResult`, `PlannedTerm`), que não aparecem no diagrama para não poluí-lo.

## Legenda

| Símbolo | Significado |
|---|---|
| `<\|--` | herança (`extends`) |
| `*--` | composição: a parte não existe sem o todo |
| `o--` | agregação: a parte existe por conta própria |
| `-->` | associação simples |
| `..>` | dependência: usa como parâmetro ou cria, sem guardar |
| `$` | atributo ou método estático |
| `*` depois do método | método abstrato |
| `+` `#` `-` `~` | `public`, `protected`, `private`, pacote |
