package br.ufc.courseplanner.support;

import br.ufc.courseplanner.model.AcademicOrganization;
import br.ufc.courseplanner.model.AdministrativeCategory;
import br.ufc.courseplanner.model.Institution;

// Instituição de teste: federal, universidade, sede em Fortaleza (CE).
public final class Institutions {
	private Institutions() {
	}

	public static Institution sample(String slug, String acronym, String name) {
		return new Institution(slug, acronym, name, AdministrativeCategory.FEDERAL, AcademicOrganization.UNIVERSITY,
				"Fortaleza", "CE");
	}
}
