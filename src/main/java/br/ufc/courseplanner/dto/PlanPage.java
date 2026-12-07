package br.ufc.courseplanner.dto;

import java.util.List;

// A etapa 3 (o plano): resumo, opções, os semestres planejados, o que dá para cursar agora e o que está
// bloqueado. Os campos save* são o que "Salvar plano" guarda no navegador.
public record PlanPage(List<Crumb> breadcrumb, String courseName, String facts, String path, String editHref,
		String remainingLabel, int percent, String totalLabel, String graduationLabel, String dateLabel,
		String warning, List<FilterOption> tracks, List<FilterOption> hourOptions, List<FilterOption> courseOptions,
		List<HiddenField> hidden, List<PlanTerm> terms, List<PlanItem> ongoing, boolean hasOngoing,
		List<PlanItem> available, String availableLabel, List<BlockedItem> blocked, String blockedLabel,
		String saveCourse, String saveContext, String saveSummary) {
}
