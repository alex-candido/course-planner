package br.ufc.courseplanner.dto;

import java.util.List;

// Um curso na página da instituição: o perfil numa linha e o link para a estrutura vigente.
public record CourseRow(String name, String profile, String currentCode, String path,
		List<CurriculumChoice> otherCurricula, boolean hasOtherCurricula) {
}
