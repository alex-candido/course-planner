package br.ufc.courseplanner.model;

import jakarta.persistence.EnumeratedValue;

/**
 * A natureza de um componente dentro de uma estrutura curricular.
 *
 * <p>No banco fica o número ({@link #value}), como o {@code enum} do Rails: o valor é declarado aqui e
 * nunca muda. Para acrescentar uma natureza, use o próximo número livre; não reaproveite nem
 * reordene, senão os dados já gravados mudam de sentido.
 */
public enum Nature {
	MANDATORY(0, "Obrigatória"),
	ELECTIVE(1, "Optativa");

	@EnumeratedValue
	private final int value;
	private final String label;

	Nature(int value, String label) {
		this.value = value;
		this.label = label;
	}

	public int getValue() { return value; }
	public String getLabel() { return label; }
}
