package br.ufc.courseplanner.dto;

import java.util.List;

public record Simulation(
		String institutionAcronym,
		String campusName,
		String courseName,
		String courseIcon,
		String courseColor,
		String curriculumCode,
		List<TrackOption> tracks,
		String selectedTrack,
		ProgressReport progress,
		AvailabilityReport availability,
		PlanResult plan) {
	public record TrackOption(String slug, String name, String description) {
	}
}
