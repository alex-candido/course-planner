package br.ufc.courseplanner.dto;

public record ProgressBar(String label, int doneHours, int requiredHours) {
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
