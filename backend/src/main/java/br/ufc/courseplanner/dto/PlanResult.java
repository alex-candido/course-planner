package br.ufc.courseplanner.dto;

import java.util.List;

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
