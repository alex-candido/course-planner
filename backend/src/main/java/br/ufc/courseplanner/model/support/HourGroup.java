package br.ufc.courseplanner.model.support;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum HourGroup {
	MANDATORY("Obrigatórias"),
	ELECTIVE("Optativas"),
	ACTIVITY("Atividades");

	private final String label;

}
