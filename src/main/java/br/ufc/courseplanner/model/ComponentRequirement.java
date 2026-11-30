package br.ufc.courseplanner.model;

import java.util.List;

import br.ufc.courseplanner.model.support.Transcript;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue(Requirement.COMPONENT)
public class ComponentRequirement extends Requirement {
	@Column(name = "code")
	private String code;

	protected ComponentRequirement() {
	}

	public ComponentRequirement(String code) {
		this.code = code;
	}

	@Override
	public boolean isSatisfiedBy(Transcript transcript) {
		return transcript.hasPassed(code);
	}

	@Override
	public List<String> missingFor(Transcript transcript) {
		return isSatisfiedBy(transcript) ? List.of() : List.of(code);
	}

	@Override
	public String describe() {
		return code;
	}

	public String getCode() { return code; }
}
