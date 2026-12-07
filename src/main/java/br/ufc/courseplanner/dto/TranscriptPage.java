package br.ufc.courseplanner.dto;

import java.util.List;

// liveSelectors: o que o htmx troca além do painel quando uma cadeira é marcada.
// A etapa 2 ("o que já cursei"): ficha do curso, a matriz para marcar e o painel de progresso.
public record TranscriptPage(List<Crumb> breadcrumb, String courseName, String facts, String currentCurriculum,
		List<CurriculumChoice> otherCurricula, String path, String planPath, List<TermSection> terms,
		List<TermSection> doneTerms, String doneSummary,
		TermSection electives, List<ActivityInput> activities, String activitiesCountLabel, boolean activitiesOpen,
		int percent, String totalLabel, List<ProgressLine> groups, List<CoherenceAlert> alerts,
		String alertsTitle, boolean hasAlerts, String liveSelectors) {
}
