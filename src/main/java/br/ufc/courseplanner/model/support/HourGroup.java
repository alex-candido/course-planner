package br.ufc.courseplanner.model.support;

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
