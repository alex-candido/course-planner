package br.ufc.courseplanner.dto;

import java.util.List;

// A página de uma instituição: cabeçalho, filtros de curso e os cursos agrupados por campus.
public record InstitutionPage(List<Crumb> breadcrumb, InstitutionCard institution, String summary, String path,
		String q, List<FilterOption> campuses, List<FilterOption> shifts, List<FilterOption> degrees,
		List<CampusCourses> groups, boolean filtered, boolean nothingFound, String resultLabel,
		String emptyMessage) {
}
