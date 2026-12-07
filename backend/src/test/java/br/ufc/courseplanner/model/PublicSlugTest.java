package br.ufc.courseplanner.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import br.ufc.courseplanner.support.Institutions;

class PublicSlugTest {
	@Test
	void shouldJoinInstitutionCampusAndCourseIntoTheCourseSlug() {
		var ufc = Institutions.sample("ufc", "UFC", "Universidade Federal do Ceará");
		var course = Institutions.course(ufc, "pici", "engenharia-de-computacao", null);
		var curriculum = Institutions.curriculum(course, new Curriculum.HourLimits(3600, 2400, 512, 688, 128, 448));

		assertThat(course.getPublicSlug()).isEqualTo("ufc-pici-engenharia-de-computacao");
		assertThat(curriculum.getPublicSlug()).isEqualTo("ufc-pici-engenharia-de-computacao-2024-1");
	}
}
