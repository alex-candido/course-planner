package br.ufc.courseplanner.dto;

import java.util.List;

// Um card de curso na página da instituição: grau e turno, duração e horas, e o link para a estrutura vigente.
public record CourseRow(String name, String kind, String profile, String currentCode, String path,
		List<CurriculumChoice> otherCurricula, boolean hasOtherCurricula) {
}
