package br.ufc.courseplanner.dto;

import java.util.List;

public record PlannedTerm(int number, List<ComponentView> components) {
	public int hours() {
		return components.stream().mapToInt(ComponentView::workloadHours).sum();
	}
}
