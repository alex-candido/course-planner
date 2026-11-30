package br.ufc.courseplanner.model.support;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * O histórico informado pelo aluno na calculadora: as disciplinas em que passou e as horas de cada
 * atividade. É um conceito do domínio, mas não é salvo: existe só durante o cálculo.
 */
public final class Transcript {

	private final Set<String> passedCodes;
	private final Map<String, Integer> activityHours;

	private Transcript(Set<String> passedCodes, Map<String, Integer> activityHours) {
		this.passedCodes = Set.copyOf(passedCodes);
		this.activityHours = Map.copyOf(activityHours);
	}

	public static Transcript of(Set<String> passedCodes, Map<String, Integer> activityHours) {
		return new Transcript(passedCodes, activityHours);
	}

	public static Transcript empty() {
		return new Transcript(Set.of(), Map.of());
	}

	/** Um novo histórico com mais códigos concluídos (o original não muda). */
	public Transcript withPassed(Collection<String> codes) {
		var passed = new HashSet<>(passedCodes);
		passed.addAll(codes);
		return new Transcript(passed, activityHours);
	}

	public boolean hasPassed(String code) {
		return passedCodes.contains(code);
	}

	/** Horas informadas para uma atividade; 0 se não informou. */
	public int hoursOf(String code) {
		return activityHours.getOrDefault(code, 0);
	}

	public Set<String> getPassedCodes() { return passedCodes; }
	public Map<String, Integer> getActivityHours() { return activityHours; }
}
