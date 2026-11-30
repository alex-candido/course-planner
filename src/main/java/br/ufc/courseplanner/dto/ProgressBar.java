package br.ufc.courseplanner.dto;

/** Uma barra de progresso: horas cumpridas de uma exigência (ex.: 1.920 de 2.400h obrigatórias). */
public record ProgressBar(String label, int doneHours, int requiredHours) {

	/** As horas que contam: o que passa da exigência não adianta (ex.: optativas a mais). */
	public int countedHours() {
		return Math.min(doneHours, requiredHours);
	}

	public int missingHours() {
		return requiredHours - countedHours();
	}

	public int percent() {
		return requiredHours == 0 ? 100 : countedHours() * 100 / requiredHours;
	}

	public boolean isComplete() {
		return missingHours() == 0;
	}
}
