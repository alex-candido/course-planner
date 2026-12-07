package br.ufc.courseplanner.dto;

import java.util.List;

// Etapa 3: o plano com os semestres no calendário (2027.1…) e as opções já ajustadas aos limites.
public record PlanView(ProgressReport progress, String track, int maxHoursPerTerm, Integer maxComponentsPerTerm,
		List<String> deferred, int minHoursPerTerm, int maxHoursAllowed, List<PlanTerm> terms,
		List<ComponentView> alongTheWay, List<ComponentView> unplanned, int missingElectiveHours,
		List<ComponentView> available, List<ComponentView> blocked, String graduation) {

	public record PlanTerm(int number, String label, int hours, List<ComponentView> components) {
	}
}
