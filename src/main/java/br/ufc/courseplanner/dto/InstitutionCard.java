package br.ufc.courseplanner.dto;

// Uma instituição na busca da página inicial: o card que leva à página dela.
public record InstitutionCard(String slug, String acronym, String name, String categoryLabel, String typeLabel,
		String city, String uf, String coursesLabel, String path) {
}
