package br.ufc.courseplanner.dto;

import java.util.List;

// Um semestre do plano; as horas ficam guardadas para a tela só ler o campo.
public record PlannedTerm(int number, List<ComponentView> components, int hours) {
	public static PlannedTerm of(int number, List<ComponentView> components) {
		return new PlannedTerm(number, components, components.stream().mapToInt(ComponentView::workloadHours).sum());
	}
}
