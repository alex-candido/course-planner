package br.ufc.courseplanner.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import br.ufc.courseplanner.dto.ProgressBar;
import br.ufc.courseplanner.support.SampleCurriculum;

class ProgressServiceTest {

	final SampleCurriculum sample = new SampleCurriculum();
	final ProgressService service = new ProgressService();

	@Test
	void shouldStartAtZero() {
		var report = service.calculate(sample.curriculum, sample.passed(), sample.noTrack());

		assertThat(report.groups()).extracting(ProgressBar::doneHours).containsExactly(0, 0, 0);
		assertThat(report.total().requiredHours()).isEqualTo(548);
		assertThat(report.isGraduated()).isFalse();
	}

	/** Disciplina conta inteira; atividade conta as horas informadas. */
	@Test
	void shouldSumEachComponentInItsGroup() {
		var transcript = sample.transcript(Set.of("A1", "A2", "E1"), Map.of("C1", 40));

		var report = service.calculate(sample.curriculum, transcript, sample.noTrack());

		assertThat(report.groups()).extracting(ProgressBar::label, ProgressBar::doneHours, ProgressBar::requiredHours)
				.containsExactly(
						org.assertj.core.groups.Tuple.tuple("Obrigatórias", 128, 256),
						org.assertj.core.groups.Tuple.tuple("Optativas", 64, 128),
						org.assertj.core.groups.Tuple.tuple("Atividades", 40, 164));
		assertThat(report.total().doneHours()).isEqualTo(128 + 64 + 40);
	}

	/** Optativa a mais não conta no total: o que passa da exigência é descartado. */
	@Test
	void shouldCapExtraElectiveHoursInTheTotal() {
		var report = service.calculate(sample.curriculum, sample.passed("E1", "E3", "E2"), sample.noTrack());

		assertThat(report.groups().get(1).doneHours()).isEqualTo(192);
		assertThat(report.total().doneHours()).isEqualTo(128);
	}

	@Test
	void shouldCountAComponentCompletedByEquivalence() {
		var report = service.calculate(sample.curriculum, sample.passed("OLD1"), sample.noTrack());

		assertThat(report.groups().getFirst().doneHours()).isEqualTo(64);
	}

	@Test
	void shouldShowTheTrackProgress() {
		var report = service.calculate(sample.curriculum, sample.passed("E1"), java.util.Optional.of(sample.hardware));

		assertThat(report.track().completed()).isEqualTo(1);
		assertThat(report.track().total()).isEqualTo(2);
	}
}
