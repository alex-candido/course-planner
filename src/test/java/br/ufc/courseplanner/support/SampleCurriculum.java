package br.ufc.courseplanner.support;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import br.ufc.courseplanner.model.Activity;
import br.ufc.courseplanner.model.ActivityType;
import br.ufc.courseplanner.model.CurricularComponent;
import br.ufc.courseplanner.model.Curriculum;
import br.ufc.courseplanner.model.Discipline;
import br.ufc.courseplanner.model.Institution;
import br.ufc.courseplanner.model.Nature;
import br.ufc.courseplanner.model.Track;
import br.ufc.courseplanner.model.support.Transcript;

public final class SampleCurriculum {
	public final Curriculum curriculum;
	public final Track hardware;

	public SampleCurriculum() {
		var course = new Institution("exemplo", "EX", "Universidade Exemplo").addCourse("curso-exemplo", "Curso Exemplo", "cpu", null);
		curriculum = course.addCurriculum("2024.1",
				new Curriculum.HourLimits(548, 256, 128, 164, 64, 192));
		var a1 = discipline("A1");
		var a2 = discipline("A2");
		mandatory(a1, 1);
		mandatory(a2, 1);
		var b1 = discipline("B1", a1);
		mandatory(b1, 2);
		var b2 = discipline("B2", a1, a2);
		b2.addEquivalence(1, "OLD1");
		mandatory(b2, 2);
		var tcc = new Activity("T1", "TCC", 64, ActivityType.FINAL_PROJECT);
		tcc.addPrerequisite(b1);
		tcc.addPrerequisite(b2);
		mandatory(tcc, 3);
		mandatory(new Activity("C1", "Complementares", 100, ActivityType.COMPLEMENTARY), 3);
		var e1 = discipline("E1");
		var e2 = discipline("E2", b1);
		curriculum.include(e1, Nature.ELECTIVE, null);
		curriculum.include(e2, Nature.ELECTIVE, null);
		curriculum.include(discipline("E3"), Nature.ELECTIVE, null);
		hardware = curriculum.addTrack("hw", "Hardware", null);
		hardware.add(e1);
		hardware.add(e2);
	}

	public Optional<Track> noTrack() {
		return Optional.empty();
	}

	public Transcript transcript(Set<String> passed, Map<String, Integer> hours) {
		return curriculum.resolve(Transcript.of(passed, hours));
	}

	public Transcript passed(String... codes) {
		return transcript(Set.of(codes), Map.of());
	}

	private static Discipline discipline(String code, CurricularComponent... prerequisites) {
		var discipline = new Discipline(code, "Disciplina " + code, 64);
		for (var prerequisite : prerequisites) {
			discipline.addPrerequisite(prerequisite);
		}
		return discipline;
	}

	private void mandatory(CurricularComponent component, int term) {
		curriculum.include(component, Nature.MANDATORY, term);
	}
}
