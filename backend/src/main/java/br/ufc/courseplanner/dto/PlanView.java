package br.ufc.courseplanner.dto;

import java.util.List;

// Etapa 3: o plano com os semestres no calendário (2027.1…) e as opções já ajustadas aos limites.
public record PlanView(ProgressReport progress, String track, int maxHoursPerTerm, Integer maxComponentsPerTerm,
		List<String> deferred, int minHoursPerTerm, int maxHoursAllowed, List<PlanTerm> terms,
		List<ComponentView> alongTheWay, List<ComponentView> unplanned, int missingElectiveHours,
		List<ComponentView> available, List<ComponentView> blocked, List<Completed> completed, String graduation) {

	public record PlanTerm(int number, String label, int hours, List<ComponentView> components) {
	}

	// o que já conta para o aluno; atividade com parte das horas também entra
	public record Completed(String code, String name, int workloadHours, int completedHours, String kind,
			String nature, boolean mandatory, Integer suggestedTerm, boolean byEquivalence) {
	}
}
