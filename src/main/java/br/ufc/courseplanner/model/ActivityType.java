package br.ufc.courseplanner.model;

import jakarta.persistence.EnumeratedValue;

/**
 * Os tipos de atividade acadêmica, como a UFC classifica.
 *
 * <p>No banco fica o número ({@link #value}), declarado aqui e fixo (como o {@code enum} do Rails).
 * Para acrescentar um tipo, use o próximo número livre.
 */
public enum ActivityType {
	FINAL_PROJECT(0, "Trabalho de Conclusão de Curso", true),
	INTERNSHIP(1, "Estágio", true),
	COMPLEMENTARY(2, "Atividades Complementares", false),
	EXTENSION(3, "Extensão", false);

	@EnumeratedValue
	private final int value;
	private final String label;
	/** Ocupa um semestre (matrícula no período) ou é cumprida ao longo do curso, fora da grade. */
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
