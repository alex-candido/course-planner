package br.ufc.courseplanner.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;

@Entity
public abstract class RequirementGroup extends Requirement {
	@OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("id")
	private List<Requirement> children = new ArrayList<>();

	protected RequirementGroup() {
	}

	protected RequirementGroup(List<Requirement> children) {
		children.forEach(this::add);
	}

	private void add(Requirement child) {
		child.attachTo(this);
		children.add(child);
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
		return Collections.unmodifiableList(children);
	}
}
