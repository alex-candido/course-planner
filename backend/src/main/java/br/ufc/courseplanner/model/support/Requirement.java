package br.ufc.courseplanner.model.support;

import java.util.Collection;
import java.util.List;

// Regra de "o que o aluno precisa ter cursado" (padrão Composite): uma cadeira, todas de um grupo ou
// uma de várias alternativas. Montada em memória a partir das listas do banco.
public abstract class Requirement {
	public abstract boolean isSatisfiedBy(Transcript transcript);

	public abstract List<String> missingFor(Transcript transcript);

	public abstract String describe();

	public static Requirement none() {
		return new AllOfRequirement(List.of());
	}

	public static Requirement allOf(Collection<String> codes) {
		if (codes.size() == 1) {
			return new ComponentRequirement(codes.iterator().next());
		}
		return new AllOfRequirement(codes.stream().map(ComponentRequirement::new).map(Requirement.class::cast).toList());
	}

	public static Requirement anyOf(List<Requirement> alternatives) {
		if (alternatives.isEmpty()) {
			return none();
		}
		return alternatives.size() == 1 ? alternatives.getFirst() : new AnyOfRequirement(alternatives);
	}

	@Override
	public String toString() {
		return describe();
	}
}
