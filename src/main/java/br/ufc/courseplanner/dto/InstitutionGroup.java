package br.ufc.courseplanner.dto;

import java.util.List;

// Uma instituição na tela inicial, com os seus campi e cursos.
public record InstitutionGroup(String slug, String acronym, String name, List<CampusGroup> campuses) {
}
