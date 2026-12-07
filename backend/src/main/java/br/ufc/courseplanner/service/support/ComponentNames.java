package br.ufc.courseplanner.service.support;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import br.ufc.courseplanner.model.CurricularComponent;
import br.ufc.courseplanner.model.Curriculum;
import br.ufc.courseplanner.model.CurriculumComponent;

// Troca códigos pelos nomes das cadeiras da matriz (o código fica quando a cadeira não está nela).
public record ComponentNames(Map<String, String> byCode) {
	public static ComponentNames of(Curriculum curriculum) {
		return new ComponentNames(curriculum.getComponents().stream()
				.map(CurriculumComponent::getComponent)
				.collect(Collectors.toMap(CurricularComponent::getCode, CurricularComponent::getName)));
	}

	public List<String> namesOf(List<String> codes) {
		return codes.stream().map(code -> byCode.getOrDefault(code, code)).toList();
	}
}
