package br.ufc.courseplanner.model;

import jakarta.persistence.EnumeratedValue;

public enum Shift {
	MORNING(0, "Matutino"),
	AFTERNOON(1, "Vespertino"),
	EVENING(2, "Noturno"),
	FULL_TIME(3, "Integral");

	@EnumeratedValue // número gravado no banco: não reaproveite nem reordene
	private final int value;
	private final String label;

	Shift(int value, String label) {
		this.value = value;
		this.label = label;
	}

	public int getValue() { return value; }
	public String getLabel() { return label; }
}
