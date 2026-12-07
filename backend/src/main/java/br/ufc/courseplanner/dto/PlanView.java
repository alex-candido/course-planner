package br.ufc.courseplanner.dto;

import java.util.List;

// Etapa 3: o plano com os semestres no calendário (2027.1…) e as opções já ajustadas aos limites.
public record PlanView(ProgressReport progress, String track, int maxHoursPerTerm, Integer maxComponentsPerTerm,
		List<String> deferred, List<String> added, int minHoursPerTerm, int maxHoursAllowed, List<PlanTerm> terms,
		List<ComponentView> alongTheWay, List<ComponentView> unplanned, int missingElectiveHours,
		List<ComponentView> available, List<ComponentView> blocked, List<Completed> completed, List<Adjustment> adjustments, String graduation) {

	// addable: códigos que podem ser adicionados ao semestre (pré-requisitos cumpridos antes dele, cabe no máximo do curso)
	public record PlanTerm(int number, String label, int hours, List<ComponentView> components, List<String> addable) {
	}

	// um "adiar" (skip) ou "adicionar" (add) do aluno e o efeito dele: o que mudou de semestre e a formatura sem ele
	public record Adjustment(String kind, String code, int term, String label, boolean applied, List<String> moved,
			String graduationWithout) {
	}

	// o que já conta para o aluno; atividade com parte das horas também entra
	public record Completed(String code, String name, int workloadHours, int completedHours, String kind,
			String nature, boolean mandatory, Integer suggestedTerm, boolean byEquivalence) {
	}
}
