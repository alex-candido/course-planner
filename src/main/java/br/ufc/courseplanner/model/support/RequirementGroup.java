package br.ufc.courseplanner.model.support;

import java.util.List;

public abstract class RequirementGroup extends Requirement {
	private final List<Requirement> children;

	protected RequirementGroup(List<Requirement> children) {
		this.children = List.copyOf(children);
	}

	protected abstract String connector();

	@Override
	public String describe() {
		return String.join(" " + connector() + " ", children.stream().map(this::describeChild).toList());
	}

	private String describeChild(Requirement child) {
		boolean needsParentheses = child instanceof RequirementGroup group && !group.connector().equals(connector());
		return needsParentheses ? "(" + child.describe() + ")" : child.describe();
	}

	public List<Requirement> getChildren() {
		return children;
	}
}
