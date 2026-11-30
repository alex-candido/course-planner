package br.ufc.courseplanner.support;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import br.ufc.courseplanner.model.Activity;
import br.ufc.courseplanner.model.ActivityType;
import br.ufc.courseplanner.model.Course;
import br.ufc.courseplanner.model.CurricularComponent;
import br.ufc.courseplanner.model.Curriculum;
import br.ufc.courseplanner.model.Discipline;
import br.ufc.courseplanner.model.Nature;
import br.ufc.courseplanner.model.Track;
import br.ufc.courseplanner.model.support.Transcript;

/**
 * Uma estrutura curricular pequena, só em memória, para testar os services sem banco:
 *
 * <pre>
 * 1º sem.: A1, A2 (obrigatórias)
 * 2º sem.: B1 (pré: A1), B2 (pré: A1 E A2; equivale a OLD1) (obrigatórias)
 * 3º sem.: T1 TCC (pré: B1 E B2), C1 complementares 100h (atividades)
 * optativas: E1, E3 (sem pré), E2 (pré: B1); trilha "hw" = E1, E2
 * exigências: 256h obrigatórias, 128h optativas, 164h atividades; 64h a 192h por semestre
 * </pre>
 */
public final class SampleCurriculum {

	public final Curriculum curriculum;
	public final Track hardware;

	public SampleCurriculum() {
		var course = new Course("curso-exemplo", "Curso Exemplo", "cpu", null);
		curriculum = course.addCurriculum("2024.1",
				new Curriculum.HourLimits(548, 256, 128, 164, 64, 192));
		mandatory(discipline("A1", null, null), 1);
		mandatory(discipline("A2", null, null), 1);
		var b1 = discipline("B1", "( A1 )", null);
		mandatory(b1, 2);
		mandatory(discipline("B2", "( A1 E A2 )", "( OLD1 )"), 2);
		var tcc = new Activity("T1", "TCC", 64, ActivityType.FINAL_PROJECT);
		tcc.setRequirements("( B1 E B2 )", null);
		mandatory(tcc, 3);
		mandatory(new Activity("C1", "Complementares", 100, ActivityType.COMPLEMENTARY), 3);
		var e1 = discipline("E1", null, null);
		var e2 = discipline("E2", "( B1 )", null);
		curriculum.include(e1, Nature.ELECTIVE, null);
		curriculum.include(e2, Nature.ELECTIVE, null);
		curriculum.include(discipline("E3", null, null), Nature.ELECTIVE, null);
		hardware = curriculum.addTrack("hw", "Hardware", null);
		hardware.add(e1);
		hardware.add(e2);
	}

	public Optional<Track> noTrack() {
		return Optional.empty();
	}

	/** O histórico informado, já resolvido pela matriz (como o CurriculumService faz). */
	public Transcript transcript(Set<String> passed, Map<String, Integer> hours) {
		return curriculum.resolve(Transcript.of(passed, hours));
	}

	public Transcript passed(String... codes) {
		return transcript(Set.of(codes), Map.of());
	}

	private static Discipline discipline(String code, String prerequisites, String equivalences) {
		var discipline = new Discipline(code, "Disciplina " + code, 64);
		discipline.setRequirements(prerequisites, equivalences);
		return discipline;
	}

	private void mandatory(CurricularComponent component, int term) {
		curriculum.include(component, Nature.MANDATORY, term);
	}
}
