package br.ufc.courseplanner.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import br.ufc.courseplanner.model.support.Transcript;
import br.ufc.courseplanner.support.Institutions;

class CurriculumComponentTest {
	static final Curriculum.HourLimits LIMITS = new Curriculum.HourLimits(3600, 2400, 512, 688, 128, 448);

	static Curriculum curriculum(String courseSlug) {
		return Institutions.sample("ufc", "UFC", "Universidade Federal do Ceará")
				.addCampus("fortaleza", "Fortaleza", "Fortaleza")
				.addCourse(courseSlug, courseSlug, null, null)
				.addCurriculum("2024.1", LIMITS);
	}

	static Transcript passed(String... codes) {
		return Transcript.of(Set.of(codes), Map.of());
	}

	@Test
	void shouldBeTakenOnlyWhenNotCompletedAndPrerequisitesAreMet() {
		var poo = curriculum("comp").include(new Discipline("CK0282", "POO", 64), Nature.MANDATORY, 3);
		poo.addPrerequisite(new Discipline("CK0211", "Fundamentos de Programação", 64));

		assertThat(poo.canBeTakenBy(Transcript.empty())).isFalse();
		assertThat(poo.canBeTakenBy(passed("CK0211"))).isTrue();
		assertThat(poo.canBeTakenBy(passed("CK0211", "CK0282"))).isFalse();
	}

	@Test
	void shouldKeepPrerequisitesPerCurriculum() {
		var calculus3 = new Discipline("CB0707", "Cálculo Fundamental III", 64);
		var inComputing = curriculum("comp").include(calculus3, Nature.MANDATORY, 3);
		var inElectrical = curriculum("eletrica").include(calculus3, Nature.MANDATORY, 3);
		inComputing.addPrerequisite(new Discipline("CB0705", "Cálculo Fundamental II", 64));
		inElectrical.addPrerequisite(new Discipline("TL0018", "Cálculo II", 64));

		assertThat(inComputing.prerequisite().describe()).isEqualTo("CB0705");
		assertThat(inElectrical.prerequisite().describe()).isEqualTo("TL0018");
	}
}
