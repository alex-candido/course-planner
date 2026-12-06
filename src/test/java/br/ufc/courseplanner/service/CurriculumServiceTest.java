package br.ufc.courseplanner.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import br.ufc.courseplanner.dto.CourseOption;
import br.ufc.courseplanner.dto.ComponentView;
import br.ufc.courseplanner.model.support.Transcript;
import br.ufc.courseplanner.support.CleanDatabaseConfig;

@SpringBootTest
@Import(CleanDatabaseConfig.class)
@Transactional
class CurriculumServiceTest {
	static final String INSTITUTION = "ufc";
	static final String LOCATION = "pici";
	static final String COURSE = "engenharia-de-computacao";

	@Autowired
	CurriculumService service;

	@Test
	void shouldListTheSeededEngineerings() {
		assertThat(service.listCourses())
				.extracting(CourseOption::campusName, CourseOption::slug, CourseOption::currentCurriculum)
				.containsExactly(
						tuple("Campus do Pici", "engenharia-de-computacao", "2024.1"),
						tuple("Campus do Pici", "engenharia-de-telecomunicacoes", "2024.1"),
						tuple("Campus do Pici", "engenharia-eletrica", "2023.1"));
	}

	@Test
	void shouldPlanTheWholeCourseFromScratch() {
		var simulation = service.simulate(INSTITUTION, LOCATION, COURSE, "2024.1", Transcript.empty(), null, null).orElseThrow();
		var plan = simulation.plan();

		assertThat(plan.isComplete()).isTrue();
		assertThat(plan.terms()).allMatch(term -> term.hours() <= 448);
		assertThat(plan.alongTheWay()).extracting(ComponentView::code).containsExactlyInAnyOrder("ECP0002", "EXT0042");

		var curriculum = service.find(INSTITUTION, LOCATION, COURSE, "2024.1").orElseThrow();
		Set<String> done = new HashSet<>();
		for (var term : plan.terms()) {
			for (var view : term.components()) {
				var item = curriculum.getComponents().stream()
						.filter(i -> i.getComponent().getCode().equals(view.code())).findFirst().orElseThrow();
				assertThat(item.prerequisite().isSatisfiedBy(Transcript.of(done, Map.of())))
						.as("pré-requisitos de %s antes do semestre %d", view.code(), term.number()).isTrue();
			}
			term.components().forEach(view -> done.add(view.code()));
		}
		long mandatoryPlanned = plan.terms().stream().flatMap(t -> t.components().stream())
				.filter(ComponentView::mandatory).count();
		assertThat(mandatoryPlanned).isEqualTo(44 - 2);
	}

	@Test
	void shouldUnlockByEquivalence() {
		var simulation = service.simulate(INSTITUTION, LOCATION, COURSE, "2024.1", Transcript.of(Set.of("SMD0017"), Map.of()), null, null)
				.orElseThrow();

		assertThat(simulation.availability().available()).extracting(ComponentView::code)
				.contains("TI0150").doesNotContain("CK0282");
	}

	@Test
	void shouldKeepTheHourLimitInsideTheCurriculumRange() {
		var simulation = service.simulate(INSTITUTION, LOCATION, COURSE, "2024.1", Transcript.empty(), "hardware", 10_000).orElseThrow();

		assertThat(simulation.plan().maxHoursPerTerm()).isEqualTo(448);
		assertThat(simulation.selectedTrack()).isEqualTo("hardware");
		assertThat(simulation.progress().track().total()).isEqualTo(6);
	}

	@Test
	void shouldReturnEmptyForAnUnknownCurriculum() {
		assertThat(service.simulate(INSTITUTION, LOCATION, COURSE, "1999.1", Transcript.empty(), null, null)).isEmpty();
	}
}
