package br.ufc.courseplanner.model;

import java.util.List;

import br.ufc.courseplanner.model.support.Transcript;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue(Requirement.ALL_OF)
public class AllOfRequirement extends RequirementGroup {
	protected AllOfRequirement() {
	}

	public AllOfRequirement(List<Requirement> children) {
		super(children);
	}

	@Override
	public boolean isSatisfiedBy(Transcript transcript) {
		return getChildren().stream().allMatch(child -> child.isSatisfiedBy(transcript));
	}

	@Override
	public List<String> missingFor(Transcript transcript) {
		return getChildren().stream().flatMap(child -> child.missingFor(transcript).stream()).distinct().toList();
	}

	@Override
	protected String connector() {
		return "E";
	}
}
