package br.ufc.courseplanner.dto;

import java.util.List;

import br.ufc.courseplanner.model.CurriculumComponent;

/**
 * Uma cadeira como aparece na tela: dados da cadeira, como ela entra na matriz, se é da trilha
 * escolhida e o que falta para poder cursá-la.
 */
public record ComponentView(
		String code,
		String name,
		int workloadHours,
		String kind,
		String nature,
		Integer suggestedTerm,
		boolean inTrack,
		List<String> missing) {

	public static ComponentView of(CurriculumComponent item, boolean inTrack, List<String> missing) {
		var component = item.getComponent();
		return new ComponentView(component.getCode(), component.getName(), component.getWorkloadHours(),
				component.kindLabel(), item.getNature().getLabel(), item.getSuggestedTerm(), inTrack, List.copyOf(missing));
	}

	public boolean isMandatory() {
		return "Obrigatória".equals(nature);
	}
}
