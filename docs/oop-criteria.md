# Critérios de orientação a objetos

Onde cada critério do trabalho final (SMD0017) está no código Java. Caminhos a partir de `backend/src/main/java/br/ufc/courseplanner/`; o diagrama está em [class-diagram.md](class-diagram.md).

## a) Pelo menos 7 classes (2,0)

São 61 tipos no backend. As classes centrais do domínio:

| Classe | Papel |
|---|---|
| `model/Institution` | universidade (UFC), dona do catálogo de cadeiras |
| `model/Campus` | espaço físico (Campus do Pici) |
| `model/Course` | curso de graduação |
| `model/Curriculum` | estrutura curricular (a matriz 2024.1) |
| `model/CurricularComponent` | a cadeira (abstrata) |
| `model/Discipline`, `model/Activity` | disciplina e atividade (TCC, estágio, complementares, extensão) |
| `model/CurriculumComponent` | a cadeira dentro de uma matriz (natureza, semestre, pré-requisitos) |
| `model/Track` | trilha sugerida de optativas |
| `model/support/Transcript` | o histórico informado pelo aluno |
| `model/support/Requirement` e subclasses | regras de pré-requisito e equivalência |
| `service/*Service`, `service/support/TermPlanner` | progresso, disponibilidade e o plano |

## b) Pelo menos 3 heranças genuínas (2,0)

| Herança | Por que é genuína |
|---|---|
| `Discipline extends CurricularComponent` | conta como cursada quando foi aprovada ou por equivalência (`Discipline.java:19`) |
| `Activity extends CurricularComponent` | conta pelas horas informadas, até a carga exigida (`Activity.java:27`) |
| `ComponentRequirement extends Requirement` | regra-folha: exige uma cadeira (`model/support/ComponentRequirement.java`) |
| `AllOfRequirement extends RequirementGroup extends Requirement` | exige todas as regras filhas (pré-requisitos "E") |
| `AnyOfRequirement extends RequirementGroup extends Requirement` | basta uma alternativa (equivalências "OU") |

A vantagem da generalização: o progresso, o plano e a disponibilidade tratam qualquer cadeira como `CurricularComponent` e qualquer regra como `Requirement`, sem `if` por tipo. As regras formam o padrão **Composite** (um grupo contém regras, que podem ser grupos).

`BaseEntity` (o `id` comum das entidades) também é herança, mas não é contada aqui por ser só técnica.

## c) Pelo menos 5 associações, com os 4 tipos (1,5)

| Tipo | Onde |
|---|---|
| **Composição** | `Institution ◆ Campus ◆ Course ◆ Curriculum ◆ CurriculumComponent`: `@OneToMany(cascade = ALL, orphanRemoval = true)` em `Campus.java:69`, `Course.java:85`, `Curriculum.java:81` e `Institution.java:71`; `RequirementGroup` compõe as regras filhas |
| **Agregação** | `Track` agrupa cadeiras que existem sem ela (`Track.java:57`, `@ManyToMany`); os pré-requisitos de `CurriculumComponent` (`CurriculumComponent.java:69`) |
| **Associação simples** | `CurriculumComponent → CurricularComponent` (`CurriculumComponent.java:57`); `CurriculumService → ProgressService`, `AvailabilityService` e `StudyPlanService` (`service/CurriculumService.java:40-42`); `TermPlanner → PlanOptions` |
| **Dependência** | `CurricularComponent.completedHours(Transcript)` e `Requirement.isSatisfiedBy(Transcript)` recebem o histórico sem guardá-lo; `StudyPlanService` cria o `TermPlanner` (`service/StudyPlanService.java:32`) |

## d) 2 classes abstratas ou interfaces (1,5)

| Tipo | O que abstrai |
|---|---|
| `abstract class CurricularComponent` (`CurricularComponent.java:64`) | "quanto desta cadeira o aluno cumpriu": `completedHours`, `kindLabel`, `isScheduledInTerms`, `hourGroup` são abstratos (linhas 97-103) |
| `abstract class Requirement` (`model/support/Requirement.java:8`) | "esta regra está cumprida?": `isSatisfiedBy`, `missingFor`, `describe` |
| `abstract class RequirementGroup` (`model/support/RequirementGroup.java:5`) | método-gabarito `describe()` que usa o `connector()` abstrato ("E" ou "OU") |
| `StudyPriority implements Comparator` (`service/support/StudyPriority.java:11`) | a ordem em que as cadeiras pendentes são sugeridas |
| `CurriculumSeeder implements ApplicationRunner` (`config/CurriculumSeeder.java:34`) | carga do seed na subida |

## e) Pelo menos 3 chamadas polimórficas (1,5)

| Chamada | Onde | O que muda conforme a subclasse |
|---|---|---|
| `component.completedHours(transcript)` | `service/ProgressService.java:36`, `CurricularComponent.java:106` | disciplina: tudo ou nada; atividade: as horas informadas |
| `component.isScheduledInTerms()` | `service/StudyPlanService.java:52` | disciplina entra em semestre; complementares e extensão ficam "ao longo do curso" |
| `component.kindLabel()` | `dto/ComponentView.java:20` | "Disciplina" ou o tipo da atividade ("Trabalho de Conclusão de Curso"…) |
| `component.hourGroup(nature)` | `CurriculumComponent.java:87` | em qual grupo de horas a cadeira conta |
| `prerequisite().isSatisfiedBy(transcript)` | `CurriculumComponent.java:104`, `service/CurriculumService.java:119` | uma cadeira, todas (E) ou uma das alternativas (OU) |
| `prerequisite().missingFor(transcript)` | `service/AvailabilityService.java:27` | o que falta, conforme a regra |

## f) Modificadores public, protected e private (1,5)

- **public**: a API das classes (`Curriculum.resolve`, `Transcript.of`…).
- **protected**: `CurricularComponent.code`, `name` e `workloadHours` (`CurricularComponent.java:75-81`), usados pelas subclasses; construtores protegidos das entidades (`Discipline.java:11`); `RequirementGroup.connector()` (`RequirementGroup.java:12`).
- **private**: os atributos das entidades (`Curriculum.java:61-79`) e os métodos auxiliares dos services (`StudyPlanService.java:49`).

## g) Atributo e método estáticos (1,0)

- **Atributos**: `CurricularComponent.HOURS_PER_CREDIT` (`CurricularComponent.java:68`), usado em `credits()`; `Course.DEFAULT_ICON` (`Course.java:56`); `StudyPlanService.MAX_TERMS` (`StudyPlanService.java:24`).
- **Métodos** (fábricas): `Requirement.allOf()` e `anyOf()` (`Requirement.java:19-26`), `Transcript.of()` (`Transcript.java:17`), `PlanOptions.hours()`, `ComponentNames.of()`.

## h) Diagrama de classes (1,0)

[class-diagram.md](class-diagram.md): modelo e serviços, com herança, os 4 tipos de associação, abstratos, estáticos e modificadores.

## i) Manual de instruções (1,0)

[manual.md](manual.md): requisitos, como executar, roteiro de uso, testes e problemas comuns.

## Padrões de projeto usados (dica do enunciado)

| Padrão | Onde |
|---|---|
| **Composite** | `Requirement` / `RequirementGroup` / `AllOfRequirement` / `AnyOfRequirement` |
| **Template Method** | `RequirementGroup.describe()` chama o `connector()` das subclasses |
| **Strategy** | `StudyPriority` (um `Comparator`) define a ordem das sugestões |
| **Factory Method** | `Requirement.allOf/anyOf/none`, `Transcript.of`, `ComponentView.of` |
| **Value Object** | `Transcript` (imutável), `PlanOptions`, `HourLimits` |
