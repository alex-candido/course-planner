package br.ufc.courseplanner.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import br.ufc.courseplanner.model.Curriculum;
import br.ufc.courseplanner.support.Institutions;
import br.ufc.courseplanner.model.support.Transcript;

class CurriculumPageTest {
	@Test
	void shouldIncludeTheMinimumHoursWhenTheRangeIsNotAMultipleOf64() {
		var page = pageFor(new Curriculum.HourLimits(3788, 2624, 576, 588, 192, 480));

		assertThat(page.hourOptions()).containsExactly(480, 416, 352, 288, 224, 192);
	}

	@Test
	void shouldKeepASingleOptionWhenMinimumAndMaximumAreEqual() {
		var page = pageFor(new Curriculum.HourLimits(192, 128, 0, 64, 192, 192));

		assertThat(page.hourOptions()).containsExactly(192);
	}

	private static CurriculumPage pageFor(Curriculum.HourLimits limits) {
		var curriculum = Institutions.sample("exemplo", "EX", "Universidade Exemplo")
				.addCampus("sede", "Sede", "Cidade")
				.addCourse("curso", "Curso", "cpu", null)
				.addCurriculum("2024.1", limits);
		return CurriculumPage.of(curriculum, "/exemplo/sede/curso/2024.1", Transcript.empty(), null,
				limits.minHoursPerTerm());
	}
}
