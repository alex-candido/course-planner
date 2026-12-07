package br.ufc.courseplanner.service.support;

import java.util.Set;

// Opções do plano: horas por semestre, cadeiras por semestre (nulo = sem limite) e as cadeiras adiadas,
// no formato "CODIGO-N" (fora do semestre N do plano).
public record PlanOptions(int maxHoursPerTerm, Integer maxComponentsPerTerm, Set<String> deferred) {
	public PlanOptions {
		deferred = deferred == null ? Set.of() : Set.copyOf(deferred);
	}

	public static PlanOptions hours(int maxHoursPerTerm) {
		return new PlanOptions(maxHoursPerTerm, null, Set.of());
	}

	public boolean isDeferred(String code, int term) {
		return deferred.contains(code + "-" + term);
	}
}
