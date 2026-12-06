package br.ufc.courseplanner.controller.support;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class TranscriptQueryTest {
	@Test
	void shouldReadDoneComponentsAndActivityHoursFromTheUrl() {
		var transcript = TranscriptQuery.from(List.of("CB0704", "CK0211"),
				Map.of("h.ECP0002", "40", "h.EXT0042", "", "h.TI0134", "abc", "track", "hardware"));

		assertThat(transcript.getPassedCodes()).containsExactlyInAnyOrder("CB0704", "CK0211");
		assertThat(transcript.getActivityHours()).containsExactly(Map.entry("ECP0002", 40));
	}

	@Test
	void shouldStartEmptyWithoutParameters() {
		var transcript = TranscriptQuery.from(null, Map.of());

		assertThat(transcript.getPassedCodes()).isEmpty();
		assertThat(transcript.getActivityHours()).isEmpty();
	}
}
