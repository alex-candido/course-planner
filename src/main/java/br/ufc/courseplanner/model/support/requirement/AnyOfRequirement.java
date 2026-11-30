package br.ufc.courseplanner.model.support.requirement;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import br.ufc.courseplanner.model.support.Transcript;

/** Grupo "OU": cumprido quando pelo menos um dos filhos está cumprido. */
public class AnyOfRequirement extends Requirement {

	private final List<Requirement> children;

	public AnyOfRequirement(List<Requirement> children) {
		this.children = List.copyOf(children);
	}

	@Override
	public boolean isSatisfiedBy(Transcript transcript) {
		return children.stream().anyMatch(child -> child.isSatisfiedBy(transcript));
	}

	/** Basta um caminho: mostra o que falta no caminho mais curto. */
	@Override
	public List<String> missingFor(Transcript transcript) {
		if (isSatisfiedBy(transcript)) {
			return List.of();
		}
		return children.stream()
				.map(child -> child.missingFor(transcript))
				.min(Comparator.comparingInt(List::size))
				.orElse(List.of());
	}

	@Override
	public String describe() {
		return children.stream().map(Requirement::describe).collect(Collectors.joining(" OU "));
	}

	public List<Requirement> getChildren() { return children; }
}
