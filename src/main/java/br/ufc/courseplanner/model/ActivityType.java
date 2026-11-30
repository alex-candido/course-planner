package br.ufc.courseplanner.model;

import jakarta.persistence.EnumeratedValue;

/**
 * Os tipos de atividade acadêmica, como a UFC classifica.
 *
 * <p>No banco fica o número ({@link #value}), declarado aqui e fixo (como o {@code enum} do Rails).
 * Para acrescentar um tipo, use o próximo número livre.
 */
public enum ActivityType {
	FINAL_PROJECT(0, "Trabalho de Conclusão de Curso"),
	INTERNSHIP(1, "Estágio"),
	COMPLEMENTARY(2, "Atividades Complementares"),
	EXTENSION(3, "Extensão");

	@EnumeratedValue
	private final int value;
	private final String label;

	ActivityType(int value, String label) {
		this.value = value;
		this.label = label;
	}

	public int getValue() { return value; }
	public String getLabel() { return label; }
}
