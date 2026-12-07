package br.ufc.courseplanner.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import br.ufc.courseplanner.support.Institutions;

class PublicSlugTest {
	@Test
	void shouldJoinInstitutionCampusAndCourseIntoTheCourseSlug() {
		var course = Institutions.sample("ufc", "UFC", "Universidade Federal do Ceará")
				.addCampus("pici", "Campus do Pici", "Fortaleza")
				.addCourse("engenharia-de-computacao", "Engenharia de Computação", null, null);
		var curriculum = course.addCurriculum("2024.1", new Curriculum.HourLimits(3600, 2400, 512, 688, 128, 448));

		assertThat(course.getPublicSlug()).isEqualTo("ufc-pici-engenharia-de-computacao");
		assertThat(curriculum.getPublicSlug()).isEqualTo("ufc-pici-engenharia-de-computacao-2024-1");
	}
}
