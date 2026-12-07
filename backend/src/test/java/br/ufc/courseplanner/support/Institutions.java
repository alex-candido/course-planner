package br.ufc.courseplanner.support;

import br.ufc.courseplanner.model.AcademicOrganization;
import br.ufc.courseplanner.model.AdministrativeCategory;
import br.ufc.courseplanner.model.Course;
import br.ufc.courseplanner.model.Curriculum;
import br.ufc.courseplanner.model.Degree;
import br.ufc.courseplanner.model.Institution;
import br.ufc.courseplanner.model.Modality;
import br.ufc.courseplanner.model.Shift;

public final class Institutions {
	private Institutions() {
	}

	public static Institution sample(String slug, String acronym, String name) {
		return new Institution(slug, acronym, name, AdministrativeCategory.FEDERAL, AcademicOrganization.UNIVERSITY,
				"Fortaleza", "CE");
	}

	public static Course course(Institution institution, String campusSlug, String courseSlug, String icon) {
		return institution.addCampus(campusSlug, campusSlug, "Fortaleza", "CE", "BR")
				.addCourse(courseSlug, courseSlug, icon, null, Degree.BACHELOR, Modality.IN_PERSON, Shift.FULL_TIME);
	}

	public static Curriculum curriculum(Course course, Curriculum.HourLimits limits) {
		return course.addCurriculum("2024.1", limits, 10, 15, 10);
	}
}
