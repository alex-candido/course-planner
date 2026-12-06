package br.ufc.courseplanner.dto;

import java.util.List;

public record Simulation(
		CourseInfo course,
		String curriculumCode,
		List<TrackOption> tracks,
		String selectedTrack,
		ProgressReport progress,
		AvailabilityReport availability,
		PlanResult plan) {
	public record TrackOption(String slug, String name, String description) {
	}
}
