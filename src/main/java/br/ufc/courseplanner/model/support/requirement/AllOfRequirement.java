package br.ufc.courseplanner.model.support.requirement;

import java.util.List;
import java.util.stream.Collectors;

import br.ufc.courseplanner.model.support.Transcript;

/** Grupo "E": cumprido quando todos os filhos estão cumpridos. */
public class AllOfRequirement extends Requirement {

	private final List<Requirement> children;

	public AllOfRequirement(List<Requirement> children) {
		this.children = List.copyOf(children);
	}

	@Override
	public boolean isSatisfiedBy(Transcript transcript) {
		return children.stream().allMatch(child -> child.isSatisfiedBy(transcript));
	}

	/** Falta tudo o que falta em cada filho. */
	@Override
	public List<String> missingFor(Transcript transcript) {
		return children.stream().flatMap(child -> child.missingFor(transcript).stream()).distinct().toList();
	}

	@Override
	public String describe() {
		return children.stream().map(AllOfRequirement::wrap).collect(Collectors.joining(" E "));
	}

	public List<Requirement> getChildren() { return children; }

	/** Um "OU" dentro de um "E" precisa de parênteses para não mudar o sentido. */
	private static String wrap(Requirement child) {
		return child instanceof AnyOfRequirement ? "(" + child.describe() + ")" : child.describe();
	}
}
