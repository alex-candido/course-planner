package br.ufc.courseplanner.dto;

import java.util.List;

import br.ufc.courseplanner.model.Course;
import br.ufc.courseplanner.model.Curriculum;

// Um curso na tela inicial, com a ficha resumida e o link de cada estrutura curricular (a vigente marcada).
public record CourseOption(String institutionSlug, String institutionAcronym, String institutionName,
		String campusSlug, String campusName, String campusCity, String campusState,
		String slug, String name, String icon, String color,
		String degree, String modality, String shift,
		int currentTotalHours, int currentMinSemesters, int currentMaxSemesters, int currentStandardSemesters,
		String currentCurriculum, String currentPath, List<CurriculumLink> curricula) {

	public record CurriculumLink(String code, String path, boolean current) {
	}

	public static CourseOption of(Course course) {
		var institution = course.getInstitution();
		var campus = course.getCampus();
		String base = "/" + institution.getSlug() + "/" + campus.getSlug() + "/" + course.getSlug() + "/";
		var current = course.currentCurriculum();
		String currentCode = current.map(Curriculum::getCode).orElse(null);
		return new CourseOption(institution.getSlug(), institution.getAcronym(), institution.getName(),
				campus.getSlug(), campus.getName(), campus.getCity(), campus.getState(), course.getSlug(),
				course.getName(), course.getIcon(), course.getColor(), course.getDegree().getLabel(),
				course.getModality().getLabel(), course.getShift().getLabel(),
				current.map(c -> c.getLimits().totalMinHours()).orElse(0),
				current.map(Curriculum::getMinSemesters).orElse(0),
				current.map(Curriculum::getMaxSemesters).orElse(0),
				current.map(Curriculum::getStandardSemesters).orElse(0),
				currentCode, currentCode == null ? null : base + currentCode,
				course.getCurricula().stream()
						.map(c -> new CurriculumLink(c.getCode(), base + c.getCode(), c.getCode().equals(currentCode)))
						.toList());
	}

	public String campusLocation() {
		return campusCity + "/" + campusState;
	}

	public String duration() {
		if (currentMinSemesters <= 0) {
			return "";
		}
		if (currentMinSemesters == currentMaxSemesters) {
			return currentMinSemesters + " semestres";
		}
		return currentStandardSemesters + " semestres (mín. " + currentMinSemesters + ", máx. "
				+ currentMaxSemesters + ")";
	}

	public String facts() {
		return degree + " · " + shift + " · " + currentTotalHours + " h";
	}
}
