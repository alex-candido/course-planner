package br.ufc.courseplanner.dto;

import java.util.List;

/**
 * O plano até a formatura: os semestres, o que se cumpre ao longo do curso (complementares,
 * extensão), o que não coube no plano e as horas de optativas que ainda faltariam.
 */
public record PlanResult(
		int maxHoursPerTerm,
		List<PlannedTerm> terms,
		List<ComponentView> alongTheWay,
		List<ComponentView> unplanned,
		int missingElectiveHours) {

	public boolean isComplete() {
		return unplanned.isEmpty() && missingElectiveHours == 0;
	}
}
