package br.ufc.courseplanner.model;

import jakarta.persistence.EnumeratedValue;

public enum Modality {
	IN_PERSON(0, "Presencial"),
	DISTANCE(1, "A distância"),
	BLENDED(2, "Semi-presencial");

	@EnumeratedValue // número gravado no banco: não reaproveite nem reordene
	private final int value;
	private final String label;

	Modality(int value, String label) {
		this.value = value;
		this.label = label;
	}

	public int getValue() { return value; }
	public String getLabel() { return label; }
}
