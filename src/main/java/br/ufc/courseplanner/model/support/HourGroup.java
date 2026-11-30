package br.ufc.courseplanner.model.support;

/**
 * Em qual exigência de horas da estrutura curricular as horas de uma cadeira contam:
 * obrigatórias, optativas ou atividades. Não é salvo: vem da natureza do item e do tipo da cadeira.
 */
public enum HourGroup {
	MANDATORY("Obrigatórias"),
	ELECTIVE("Optativas"),
	ACTIVITY("Atividades");

	private final String label;

	HourGroup(String label) {
		this.label = label;
	}

	public String getLabel() { return label; }
}
