package br.ufc.courseplanner.model;

import jakarta.persistence.EnumeratedValue;

public enum Degree {
	BACHELOR(0, "Bacharelado"),
	LICENTIATE(1, "Licenciatura"),
	TECHNOLOGIST(2, "Tecnólogo");

	@EnumeratedValue // número gravado no banco: não reaproveite nem reordene
	private final int value;
	private final String label;

	Degree(int value, String label) {
		this.value = value;
		this.label = label;
	}

	public int getValue() { return value; }
	public String getLabel() { return label; }
}
