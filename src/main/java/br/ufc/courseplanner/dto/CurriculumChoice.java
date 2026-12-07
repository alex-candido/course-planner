package br.ufc.courseplanner.dto;

// Uma estrutura curricular que o aluno pode escolher (ex.: 2015.1, para quem entrou antes da vigente).
public record CurriculumChoice(String code, String path) {
}
