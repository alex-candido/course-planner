package br.ufc.courseplanner.dto;

import java.util.List;

// A página inicial: a busca de instituições, os filtros e os grupos de resultado.
public record HomePage(String q, List<FilterOption> categories, List<FilterOption> ufs,
		List<InstitutionSection> sections, boolean filtered, boolean nothingFound, String resultLabel,
		String emptyMessage) {
}
