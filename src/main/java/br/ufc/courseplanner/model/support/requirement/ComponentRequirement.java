package br.ufc.courseplanner.model.support.requirement;

import java.util.List;

import br.ufc.courseplanner.model.support.Transcript;

/** Folha da árvore: "ter sido aprovado no componente X". */
public class ComponentRequirement extends Requirement {

	private final String code;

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
