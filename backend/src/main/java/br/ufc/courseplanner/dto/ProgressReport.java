package br.ufc.courseplanner.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

public record ProgressReport(
		ProgressBar total,
		List<ProgressBar> groups,
		@Schema(nullable = true) TrackProgress track) {

	public boolean isGraduated() {
		return groups.stream().allMatch(ProgressBar::isComplete);
	}
}
