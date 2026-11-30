package br.ufc.courseplanner.model;

import br.ufc.courseplanner.model.support.HourGroup;
import br.ufc.courseplanner.model.support.Transcript;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

/**
 * Atividade acadêmica (TCC, estágio, complementares, extensão): não tem nota, se conclui
 * cumprindo horas. Conta parcialmente: 40h de 136h de complementares já são 40h no progresso.
 */
@Entity
@DiscriminatorValue(CurricularComponent.ACTIVITY)
public class Activity extends CurricularComponent {

	@Enumerated(EnumType.ORDINAL) // grava ActivityType.value (0..3), não a posição
	@Column(name = "activity_type")
	private ActivityType type;

	protected Activity() {
		// exigido pelo JPA
	}

	public Activity(String code, String name, int workloadHours, ActivityType type) {
		super(code, name, workloadHours);
		this.type = type;
	}

	@Override
	public int completedHours(Transcript transcript) {
		return Math.min(transcript.hoursOf(code), workloadHours);
	}

	@Override
	public HourGroup hourGroup(Nature nature) {
		return HourGroup.ACTIVITY;
	}

	@Override
	public boolean isScheduledInTerms() {
		return type.isScheduledInTerms();
	}

	@Override
	public String kindLabel() {
		return type.getLabel();
	}

	public ActivityType getType() { return type; }
}
