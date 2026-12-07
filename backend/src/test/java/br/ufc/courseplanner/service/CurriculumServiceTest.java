package br.ufc.courseplanner.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import br.ufc.courseplanner.dto.CoherenceAlert;
import br.ufc.courseplanner.dto.CurriculumDetail;
import br.ufc.courseplanner.dto.PlanView;
import br.ufc.courseplanner.service.support.PlanOptions;
import br.ufc.courseplanner.support.SampleCurriculum;

// SampleCurriculum: A1 e A2 no 1º semestre; B1 (exige A1) e B2 (exige A1 e A2) no 2º; TCC e complementares
// (100 h) como atividades; optativas E1, E2 e E3. Total 548 h, até 192 h por semestre.
class CurriculumServiceTest {
	final SampleCurriculum sample = new SampleCurriculum();
	final Clock december2026 = Clock.fixed(Instant.parse("2026-12-06T12:00:00Z"), ZoneId.of("America/Fortaleza"));
	final CurriculumService service = new CurriculumService(null, new ProgressService(), new AvailabilityService(),
			new StudyPlanService(), december2026);

	@Test
	void shouldDescribeTheCurriculumWithPrerequisitesAndTracks() {
		var detail = service.detail(sample.curriculum);

		assertThat(detail.slug()).isEqualTo("exemplo-sede-curso-exemplo-2024-1");
		assertThat(detail.components()).filteredOn(c -> c.code().equals("B2")).singleElement().satisfies(b2 -> {
			assertThat(b2.prerequisites()).containsExactlyInAnyOrder("A1", "A2");
			assertThat(b2.suggestedTerm()).isEqualTo(2);
			assertThat(b2.mandatory()).isTrue();
			assertThat(b2.activity()).isFalse();
		});
		assertThat(detail.components()).filteredOn(CurriculumDetail.CurriculumItem::activity)
				.extracting(CurriculumDetail.CurriculumItem::code).containsExactly("T1", "C1");
		assertThat(detail.tracks()).singleElement().satisfies(track -> assertThat(track.components())
				.containsExactlyInAnyOrder("E1", "E2"));
	}

	@Test
	void shouldWarnAboutMissingPrerequisitesAndSkippedTerms() {
		var check = service.check(sample.curriculum, List.of("B1"), Map.of());

		assertThat(check.alerts()).extracting(CoherenceAlert::message).containsExactly(
				"Você marcou Disciplina B1 sem Disciplina A1, que é pré-requisito.",
				"Você marcou cadeiras do 2º semestre, mas nenhuma do 1º.");
		assertThat(check.alerts()).extracting(CoherenceAlert::target).containsExactly("B1", "term-1");
	}

	@Test
	void shouldWarnWhenActivityHoursGoPastTheRequirement() {
		var check = service.check(sample.curriculum, List.of("A1", "A2"), Map.of("C1", 150));

		assertThat(check.alerts()).extracting(CoherenceAlert::message)
				.containsExactly("Complementares: 150 h informadas, mas o curso exige 100 h.");
		assertThat(check.progress().total().countedHours()).isEqualTo(228);
	}

	@Test
	void shouldNameEachTermByTheCalendarStartingNextTerm() {
		var plan = service.plan(sample.curriculum, List.of(), Map.of(), null, new PlanOptions(192, null, Set.of()));

		assertThat(plan.terms()).extracting(PlanView.PlanTerm::label).containsExactly("2027.1", "2027.2", "2028.1");
		assertThat(plan.graduation()).isEqualTo("2028.1");
		assertThat(plan.blocked()).filteredOn(c -> c.code().equals("B1")).singleElement()
				.satisfies(b1 -> assertThat(b1.missing()).containsExactly("Disciplina A1"));
	}

	@Test
	void shouldKeepTheRequestedLoadWithinTheCurriculumLimits() {
		var plan = service.plan(sample.curriculum, List.of(), Map.of(), "hw", new PlanOptions(999, 3, Set.of("A1-1")));

		assertThat(plan.maxHoursPerTerm()).isEqualTo(192);
		assertThat(plan.maxComponentsPerTerm()).isEqualTo(3);
		assertThat(plan.track()).isEqualTo("hw");
		assertThat(plan.terms().get(0).components()).extracting(c -> c.code()).doesNotContain("A1");
	}

	@Test
	void shouldListWhatTheStudentHasCompletedIncludingByEquivalenceAndPartialActivities() {
		var plan = service.plan(sample.curriculum, List.of("A1", "OLD1"), Map.of("C1", 40), null,
				new PlanOptions(192, null, Set.of()));

		assertThat(plan.completed()).extracting(PlanView.Completed::code).containsExactly("A1", "B2", "C1");
		assertThat(plan.completed()).filteredOn(c -> c.code().equals("B2")).singleElement()
				.satisfies(b2 -> assertThat(b2.byEquivalence()).isTrue());
		assertThat(plan.completed()).filteredOn(c -> c.code().equals("C1")).singleElement().satisfies(c1 -> {
			assertThat(c1.completedHours()).isEqualTo(40);
			assertThat(c1.workloadHours()).isEqualTo(100);
			assertThat(c1.byEquivalence()).isFalse();
		});
	}

	@Test
	void shouldAddAChosenComponentOnTopOfTheLoadUpToTheCurriculumMaximum() {
		var plan = service.plan(sample.curriculum, List.of(), Map.of(), null,
				new PlanOptions(128, null, Set.of(), Set.of("E3-1")));

		assertThat(plan.terms().get(0).components()).extracting(c -> c.code()).containsExactly("E3", "A1", "A2");
		assertThat(plan.terms().get(0).hours()).isEqualTo(192);
		assertThat(plan.added()).containsExactly("E3-1");
	}

	@Test
	void shouldIgnoreAnAddedComponentWhosePrerequisitesComeLater() {
		var plan = service.plan(sample.curriculum, List.of(), Map.of(), null,
				new PlanOptions(128, null, Set.of(), Set.of("B1-1")));

		assertThat(plan.terms().get(0).components()).extracting(c -> c.code()).doesNotContain("B1");
		assertThat(plan.adjustments()).singleElement().satisfies(adjustment -> {
			assertThat(adjustment.kind()).isEqualTo("add");
			assertThat(adjustment.applied()).isFalse();
			assertThat(adjustment.label()).isEqualTo("2027.1");
		});
	}

	@Test
	void shouldOfferInEachTermOnlyWhatThePreviousTermsAllow() {
		var plan = service.plan(sample.curriculum, List.of(), Map.of(), null, new PlanOptions(128, null, Set.of()));

		assertThat(plan.terms().get(0).addable()).contains("E1", "E3").doesNotContain("A1", "B1", "E2", "T1");
		assertThat(plan.terms().get(1).addable()).contains("E1").doesNotContain("A1", "B1", "E2", "T1");
	}

	@Test
	void shouldTellWhatADeferralPushedAndTheGraduationWithoutIt() {
		var without = service.plan(sample.curriculum, List.of(), Map.of(), null, new PlanOptions(128, null, Set.of()));
		var plan = service.plan(sample.curriculum, List.of(), Map.of(), null,
				new PlanOptions(128, null, Set.of("A1-1")));

		assertThat(plan.adjustments()).singleElement().satisfies(adjustment -> {
			assertThat(adjustment.kind()).isEqualTo("skip");
			assertThat(adjustment.code()).isEqualTo("A1");
			assertThat(adjustment.applied()).isTrue();
			assertThat(adjustment.moved()).contains("B1", "B2").doesNotContain("A1");
			assertThat(adjustment.graduationWithout()).isEqualTo(without.graduation());
		});
	}
}
