package br.ufc.courseplanner.dto;

import br.ufc.courseplanner.model.Curriculum;

public record CurriculumRef(String code, String slug, boolean current) {
	public static CurriculumRef of(Curriculum c) {
		return new CurriculumRef(c.getCode(), c.getPublicSlug(), c.isCurrent());
	}
}
