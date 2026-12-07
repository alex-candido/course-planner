package br.ufc.courseplanner.dto;

import br.ufc.courseplanner.model.Institution;
import br.ufc.courseplanner.service.support.Text;

// Card da instituição na busca: category é o valor da URL (federal, state, municipal, private).
public record InstitutionSummary(String slug, String acronym, String name, String category, String categoryLabel,
		String categoryPlural, String organization, String city, String state, int courseCount) {
	public static InstitutionSummary of(Institution i) {
		int courses = (int) i.getCampuses().stream().flatMap(c -> c.getCourses().stream())
				.filter(c -> c.currentCurriculum().isPresent()).count();
		return new InstitutionSummary(i.getSlug(), i.getAcronym(), i.getName(), Text.value(i.getCategory()),
				i.getCategory().getLabel(), i.getCategory().getPluralLabel(), i.getOrganization().getLabel(),
				i.getCity(), i.getState(), courses);
	}
}
