package br.ufc.courseplanner.dto;

import br.ufc.courseplanner.model.Curriculum;

// Ficha do curso/matriz usada no cabeçalho das telas internas.
public record CourseInfo(
		String institutionSlug,
		String institutionAcronym,
		String institutionName,
		String campusSlug,
		String campusName,
		String campusCity,
		String campusState,
		String courseSlug,
		String courseName,
		String courseIcon,
		String courseColor,
		String degree,
		String modality,
		String shift,
		int totalHours,
		int minSemesters,
		int maxSemesters,
		int standardSemesters) {

	public static CourseInfo of(Curriculum curriculum) {
		var course = curriculum.getCourse();
		var campus = course.getCampus();
		var institution = course.getInstitution();
		return new CourseInfo(institution.getSlug(), institution.getAcronym(), institution.getName(),
				campus.getSlug(), campus.getName(), campus.getCity(), campus.getState(), course.getSlug(),
				course.getName(), course.getIcon(), course.getColor(), course.getDegree().getLabel(),
				course.getModality().getLabel(), course.getShift().getLabel(),
				curriculum.getLimits().totalMinHours(), curriculum.getMinSemesters(), curriculum.getMaxSemesters(),
				curriculum.getStandardSemesters());
	}

	public String campusLocation() {
		return campusCity + "/" + campusState;
	}

	public String duration() {
		if (minSemesters == maxSemesters) {
			return minSemesters + " semestres";
		}
		return standardSemesters + " semestres (mín. " + minSemesters + ", máx. " + maxSemesters + ")";
	}

	public String facts() {
		return degree + " · " + modality + " · " + shift;
	}
}
