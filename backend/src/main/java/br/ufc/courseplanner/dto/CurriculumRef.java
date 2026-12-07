package br.ufc.courseplanner.dto;

import br.ufc.courseplanner.model.Curriculum;

// Uma estrutura curricular do curso (2024.1, 2015.1…) e o endereço dela.
public record CurriculumRef(String code, String slug, boolean current) {
	public static CurriculumRef of(Curriculum c) {
		return new CurriculumRef(c.getCode(), c.getPublicSlug(), c.isCurrent());
	}
}
