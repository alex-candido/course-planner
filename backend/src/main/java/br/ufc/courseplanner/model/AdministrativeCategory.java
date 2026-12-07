package br.ufc.courseplanner.model;

import jakarta.persistence.EnumeratedValue;

public enum AdministrativeCategory {
	FEDERAL(0, "Federal", "Federais"),
	STATE(1, "Estadual", "Estaduais"),
	MUNICIPAL(2, "Municipal", "Municipais"),
	PRIVATE(3, "Particular", "Particulares");

	@EnumeratedValue
	private final int value;
	private final String label;
	private final String pluralLabel;

	AdministrativeCategory(int value, String label, String pluralLabel) {
		this.value = value;
		this.label = label;
		this.pluralLabel = pluralLabel;
	}

	public int getValue() { return value; }
	public String getLabel() { return label; }
	public String getPluralLabel() { return pluralLabel; }
}
