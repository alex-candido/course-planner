package br.ufc.courseplanner.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;

import br.ufc.courseplanner.dto.ComponentView;
import br.ufc.courseplanner.dto.PlannedTerm;
import br.ufc.courseplanner.service.support.PlanOptions;
import br.ufc.courseplanner.support.SampleCurriculum;

class StudyPlanServiceTest {
	final SampleCurriculum sample = new SampleCurriculum();
	final StudyPlanService service = new StudyPlanService();

	@Test
	void shouldPlanEveryTermRespectingPrerequisitesAndTheHourLimit() {
		var plan = service.plan(sample.curriculum, sample.passed(), sample.noTrack(), 192);

		assertThat(plan.terms()).extracting(term -> term.components().stream().map(ComponentView::code).toList())
				.containsExactly(
						List.of("A1", "A2", "E1"),
						List.of("B1", "B2", "E3"),
						List.of("T1"));
		assertThat(plan.terms()).allMatch(term -> term.hours() <= 192);
		assertThat(plan.isComplete()).isTrue();
	}

	@Test
	void shouldKeepComplementaryActivitiesOutOfTheTerms() {
		var plan = service.plan(sample.curriculum, sample.passed(), sample.noTrack(), 192);

		assertThat(plan.alongTheWay()).extracting(ComponentView::code).containsExactly("C1");
	}

	@Test
	void shouldUseFewerHoursPerTermWhenAskedAndTakeMoreTerms() {
		var plan = service.plan(sample.curriculum, sample.passed(), sample.noTrack(), 64);

		assertThat(plan.terms()).allMatch(term -> term.hours() <= 64);
		assertThat(plan.terms()).hasSizeGreaterThan(3);
		assertThat(plan.isComplete()).isTrue();
	}

	@Test
	void shouldStartFromWhatWasAlreadyDone() {
		var plan = service.plan(sample.curriculum, sample.passed("A1", "A2", "E1", "E3"), sample.noTrack(), 192);

		assertThat(plan.terms().getFirst().components()).extracting(ComponentView::code).containsExactly("B1", "B2");
		assertThat(plan.missingElectiveHours()).isZero();
	}

	@Test
	void shouldPreferTrackElectives() {
		var plan = service.plan(sample.curriculum, sample.passed("A1", "A2", "B1", "B2"),
				Optional.of(sample.hardware), 192);

		assertThat(plan.terms().getFirst().components()).extracting(ComponentView::code)
				.containsExactly("T1", "E1", "E2");
		assertThat(plan.terms()).extracting(PlannedTerm::number).containsExactly(1);
	}

	@Test
	void shouldLimitHowManyComponentsEachTermHas() {
		var plan = service.plan(sample.curriculum, sample.passed(), sample.noTrack(), new PlanOptions(192, 2, Set.of()));

		assertThat(plan.terms()).allMatch(term -> term.components().size() <= 2);
		assertThat(plan.isComplete()).isTrue();
	}

	@Test
	void shouldDeferAComponentOutOfTheTermTheStudentChose() {
		var plan = service.plan(sample.curriculum, sample.passed(), sample.noTrack(),
				new PlanOptions(192, null, Set.of("A1-1")));

		assertThat(plan.terms().get(0).components()).extracting(ComponentView::code).doesNotContain("A1");
		assertThat(plan.terms().get(1).components()).extracting(ComponentView::code).contains("A1");
	}
}
