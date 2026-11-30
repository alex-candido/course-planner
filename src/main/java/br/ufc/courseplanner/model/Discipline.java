package br.ufc.courseplanner.model;

import br.ufc.courseplanner.model.support.HourGroup;
import br.ufc.courseplanner.model.support.Transcript;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Disciplina: tem aulas e nota, e se conclui sendo aprovado, nela ou numa disciplina equivalente
 * (ex.: quem passou em SMD0017 tem POO, CK0282, concluída). É tudo ou nada.
 */
@Entity
@DiscriminatorValue(CurricularComponent.DISCIPLINE)
public class Discipline extends CurricularComponent {

	protected Discipline() {
		// exigido pelo JPA
	}

	public Discipline(String code, String name, int workloadHours) {
		super(code, name, workloadHours);
	}

	@Override
	public int completedHours(Transcript transcript) {
		boolean passed = transcript.hasPassed(code)
				|| (hasEquivalences() && equivalence().isSatisfiedBy(transcript));
		return passed ? workloadHours : 0;
	}

	@Override
	public HourGroup hourGroup(Nature nature) {
		return nature == Nature.MANDATORY ? HourGroup.MANDATORY : HourGroup.ELECTIVE;
	}

	@Override
	public boolean isScheduledInTerms() {
		return true;
	}

	@Override
	public String kindLabel() {
		return "Disciplina";
	}
}
