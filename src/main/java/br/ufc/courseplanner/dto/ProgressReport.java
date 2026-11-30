package br.ufc.courseplanner.dto;

import java.util.List;

/** O progresso até a formatura: uma barra por exigência, o total e a trilha (se escolhida). */
public record ProgressReport(ProgressBar total, List<ProgressBar> groups, TrackProgress track) {

	public boolean isGraduated() {
		return groups.stream().allMatch(ProgressBar::isComplete);
	}
}
