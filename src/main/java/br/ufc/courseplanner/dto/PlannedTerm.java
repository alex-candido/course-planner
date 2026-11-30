package br.ufc.courseplanner.dto;

import java.util.List;

/** Um semestre do plano: as cadeiras sugeridas e a carga total. */
public record PlannedTerm(int number, List<ComponentView> components) {

	public int hours() {
		return components.stream().mapToInt(ComponentView::workloadHours).sum();
	}
}
