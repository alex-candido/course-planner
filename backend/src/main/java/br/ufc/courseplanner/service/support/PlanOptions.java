package br.ufc.courseplanner.service.support;

import java.util.OptionalInt;
import java.util.Set;

// Opções do plano: horas e cadeiras por semestre (nulo = sem limite) e os ajustes do aluno, no formato
// "CODIGO-N": adiadas (fora do semestre N) e adicionadas (no semestre N, por cima da carga, até maxHoursWithAdded).
public record PlanOptions(int maxHoursPerTerm, Integer maxComponentsPerTerm, Set<String> deferred, Set<String> added,
		int maxHoursWithAdded) {
	public PlanOptions {
		deferred = deferred == null ? Set.of() : Set.copyOf(deferred);
		added = added == null ? Set.of() : Set.copyOf(added);
		maxHoursWithAdded = Math.max(maxHoursWithAdded, maxHoursPerTerm);
	}

	public PlanOptions(int maxHoursPerTerm, Integer maxComponentsPerTerm, Set<String> deferred) {
		this(maxHoursPerTerm, maxComponentsPerTerm, deferred, Set.of(), maxHoursPerTerm);
	}

	public PlanOptions(int maxHoursPerTerm, Integer maxComponentsPerTerm, Set<String> deferred, Set<String> added) {
		this(maxHoursPerTerm, maxComponentsPerTerm, deferred, added, maxHoursPerTerm);
	}

	public static PlanOptions hours(int maxHoursPerTerm) {
		return new PlanOptions(maxHoursPerTerm, null, Set.of());
	}

	public boolean isDeferred(String code, int term) {
		return deferred.contains(code + "-" + term);
	}

	// o semestre em que o aluno pediu a cadeira (o menor, se pediu mais de um)
	public OptionalInt addedTerm(String code) {
		return added.stream().filter(a -> a.startsWith(code + "-")).map(a -> a.substring(code.length() + 1))
				.filter(n -> n.matches("\\d{1,2}")).mapToInt(Integer::parseInt).min();
	}

	public PlanOptions withLimit(int maxHoursWithAdded) {
		return new PlanOptions(maxHoursPerTerm, maxComponentsPerTerm, deferred, added, maxHoursWithAdded);
	}

	public PlanOptions without(String adjustment) {
		return new PlanOptions(maxHoursPerTerm, maxComponentsPerTerm, minus(deferred, adjustment),
				minus(added, adjustment), maxHoursWithAdded);
	}

	private static Set<String> minus(Set<String> set, String value) {
		return Set.copyOf(set.stream().filter(v -> !v.equals(value)).toList());
	}
}
