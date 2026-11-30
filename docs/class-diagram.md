# Diagrama de classes

Sempre igual ao código entregue. Por enquanto, só o modelo (`br.ufc.courseplanner.model`); os services e controllers entram quando forem criados.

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
    -String prerequisites
    -String equivalences
    +completedHours(Transcript)* int
    +kindLabel()* String
    +isCompletedBy(Transcript) bool
    +canBeTakenBy(Transcript) bool
    +prerequisite() Requirement
    +equivalence() Requirement
    +credits() int
  }

  class Discipline {
    +completedHours(Transcript) int
    +kindLabel() String
  }

  class Activity {
    -ActivityType type
    +completedHours(Transcript) int
    +kindLabel() String
  }

  class CurriculumComponent {
    -Nature nature
    -Integer suggestedTerm
    +isMandatory() bool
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
  }

  class Requirement {
    <<abstract>>
    +isSatisfiedBy(Transcript)* bool
    +missingFor(Transcript)* List~String~
    +describe()* String
    +parse(expression)$ Requirement
    +none()$ Requirement
  }

  class ComponentRequirement {
    -String code
  }
  class AllOfRequirement
  class AnyOfRequirement

  BaseEntity <|-- Course
  BaseEntity <|-- Curriculum
  BaseEntity <|-- CurricularComponent
  BaseEntity <|-- CurriculumComponent
  BaseEntity <|-- Track
  CurricularComponent <|-- Discipline
  CurricularComponent <|-- Activity
  Requirement <|-- ComponentRequirement
  Requirement <|-- AllOfRequirement
  Requirement <|-- AnyOfRequirement

  Course "1" *-- "1..*" Curriculum : composição
  Curriculum *-- HourLimits
  Curriculum "1" *-- "*" CurriculumComponent : composição
  Curriculum "1" *-- "*" Track : composição
  CurriculumComponent "*" --> "1" CurricularComponent : associação
  CurriculumComponent --> Nature
  Activity --> ActivityType
  Track "*" o-- "*" CurricularComponent : agregação
  AllOfRequirement o-- "*" Requirement : filhos
  AnyOfRequirement o-- "*" Requirement : filhos
  CurricularComponent ..> Transcript : dependência
  CurricularComponent ..> Requirement : dependência
  Requirement ..> Transcript : dependência
```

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
| `+` `#` `-` | `public`, `protected`, `private` |
