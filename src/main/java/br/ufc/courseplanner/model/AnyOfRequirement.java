package br.ufc.courseplanner.model;

import java.util.Comparator;
import java.util.List;

import br.ufc.courseplanner.model.support.Transcript;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue(Requirement.ANY_OF)
public class AnyOfRequirement extends RequirementGroup {
	protected AnyOfRequirement() {
	}

	public AnyOfRequirement(List<Requirement> children) {
		super(children);
	}

	@Override
	public boolean isSatisfiedBy(Transcript transcript) {
		return getChildren().stream().anyMatch(child -> child.isSatisfiedBy(transcript));
	}

	@Override
	public List<String> missingFor(Transcript transcript) {
		if (isSatisfiedBy(transcript)) {
			return List.of();
		}
		return getChildren().stream()
				.map(child -> child.missingFor(transcript))
				.min(Comparator.comparingInt(List::size))
				.orElse(List.of());
	}

	@Override
	protected String connector() {
		return "OU";
	}
}
