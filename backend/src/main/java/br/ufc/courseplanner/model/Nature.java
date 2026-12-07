package br.ufc.courseplanner.model;

import jakarta.persistence.EnumeratedValue;

public enum Nature {
	MANDATORY(0, "Obrigatória"),
	ELECTIVE(1, "Optativa");

	@EnumeratedValue // número gravado no banco: não reaproveite nem reordene
	private final int value;
	private final String label;

	Nature(int value, String label) {
		this.value = value;
		this.label = label;
	}

	public int getValue() { return value; }
	public String getLabel() { return label; }
}
