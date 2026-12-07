package br.ufc.courseplanner.model;

import jakarta.persistence.EnumeratedValue;

public enum ActivityType {
	FINAL_PROJECT(0, "Trabalho de Conclusão de Curso", true),
	INTERNSHIP(1, "Estágio", true),
	COMPLEMENTARY(2, "Atividades Complementares", false),
	EXTENSION(3, "Extensão", false);

	@EnumeratedValue // número gravado no banco: não reaproveite nem reordene
	private final int value;
	private final String label;
	private final boolean scheduledInTerms;

	ActivityType(int value, String label, boolean scheduledInTerms) {
		this.value = value;
		this.label = label;
		this.scheduledInTerms = scheduledInTerms;
	}

	public boolean isScheduledInTerms() { return scheduledInTerms; }

	public int getValue() { return value; }
	public String getLabel() { return label; }
}
