package br.ufc.courseplanner.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import br.ufc.courseplanner.dto.ComponentView;
import br.ufc.courseplanner.support.SampleCurriculum;

class AvailabilityServiceTest {

	final SampleCurriculum sample = new SampleCurriculum();
	final AvailabilityService service = new AvailabilityService();

	@Test
	void shouldListWhatCanBeTakenWithoutAnyHistory() {
		var report = service.check(sample.curriculum, sample.passed(), sample.noTrack());

		assertThat(report.available()).extracting(ComponentView::code)
				.containsExactly("A1", "A2", "C1", "E1", "E3");
	}

	/** O bloqueado mostra o que falta pelo nome da cadeira. */
	@Test
	void shouldExplainWhatIsMissing() {
		var report = service.check(sample.curriculum, sample.passed("A1"), sample.noTrack());

		assertThat(report.available()).extracting(ComponentView::code).contains("B1");
		var b2 = report.blocked().stream().filter(view -> view.code().equals("B2")).findFirst().orElseThrow();
		assertThat(b2.missing()).containsExactly("Disciplina A2");
	}

	@Test
	void shouldNotListCompletedComponents() {
		var report = service.check(sample.curriculum, sample.passed("A1", "A2"), sample.noTrack());

		assertThat(report.available()).extracting(ComponentView::code).doesNotContain("A1", "A2");
	}

	/** Com trilha, as optativas dela vêm antes das outras. */
	@Test
	void shouldPutTrackElectivesFirst() {
		var report = service.check(sample.curriculum, sample.passed("A1", "B1"), Optional.of(sample.hardware));

		assertThat(report.available()).filteredOn(view -> !view.isMandatory())
				.extracting(ComponentView::code).containsExactly("E1", "E2", "E3");
		assertThat(report.available()).filteredOn(ComponentView::inTrack)
				.extracting(ComponentView::code).containsExactly("E1", "E2");
	}
}
