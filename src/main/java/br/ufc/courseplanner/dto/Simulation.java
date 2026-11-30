package br.ufc.courseplanner.dto;

import java.util.List;

/** O resultado completo da calculadora para uma estrutura curricular e um histórico. */
public record Simulation(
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
