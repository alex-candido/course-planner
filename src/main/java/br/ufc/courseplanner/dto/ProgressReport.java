package br.ufc.courseplanner.dto;

import java.util.List;

public record ProgressReport(ProgressBar total, List<ProgressBar> groups, TrackProgress track) {
	public boolean isGraduated() {
		return groups.stream().allMatch(ProgressBar::isComplete);
	}
}
