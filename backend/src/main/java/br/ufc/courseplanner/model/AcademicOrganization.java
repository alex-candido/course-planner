package br.ufc.courseplanner.model;

import jakarta.persistence.EnumeratedValue;

public enum AcademicOrganization {
	UNIVERSITY(0, "Universidade"),
	FEDERAL_INSTITUTE(1, "Instituto Federal"),
	UNIVERSITY_CENTER(2, "Centro Universitário"),
	COLLEGE(3, "Faculdade");

	@EnumeratedValue
	private final int value;
	private final String label;

	AcademicOrganization(int value, String label) {
		this.value = value;
		this.label = label;
	}

	public int getValue() { return value; }
	public String getLabel() { return label; }
}
