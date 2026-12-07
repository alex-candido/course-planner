package br.ufc.courseplanner.dto;

import java.util.Comparator;
import java.util.List;

import br.ufc.courseplanner.model.Curriculum;
import br.ufc.courseplanner.model.Institution;
import br.ufc.courseplanner.service.support.Text;

// Página da instituição: os cursos com estrutura vigente, por campus.
public record InstitutionDetail(InstitutionSummary institution, List<CampusCourses> campuses) {
	public record CampusCourses(String slug, String name, String city, String state, List<CourseCard> courses) {
	}

	// degree e shift: valores da URL (bachelor, full-time); os rótulos vêm junto
	public record CourseCard(String slug, String name, String degree, String degreeLabel, String shift,
			String shiftLabel, int standardSemesters, int totalHours, CurriculumRef current,
			List<CurriculumRef> curricula) {
	}

	public static InstitutionDetail of(Institution institution) {
		var campuses = institution.getCampuses().stream().map(campus -> new CampusCourses(campus.getSlug(), campus.getName(),
				campus.getCity(), campus.getState(), campus.getCourses().stream()
						.filter(c -> c.currentCurriculum().isPresent()).map(InstitutionDetail::course).toList()))
				.toList();
		return new InstitutionDetail(InstitutionSummary.of(institution), campuses);
	}

	private static CourseCard course(br.ufc.courseplanner.model.Course course) {
		Curriculum current = course.currentCurriculum().orElseThrow();
		return new CourseCard(course.getPublicSlug(), course.getName(), Text.value(course.getDegree()),
				course.getDegree().getLabel(), Text.value(course.getShift()), course.getShift().getLabel(),
				current.getStandardSemesters(), current.getLimits().totalMinHours(), CurriculumRef.of(current),
				course.getCurricula().stream().sorted(Comparator.comparing(Curriculum::getCode).reversed())
						.map(CurriculumRef::of).toList());
	}
}
