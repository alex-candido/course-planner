package br.ufc.courseplanner.model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

import br.ufc.courseplanner.model.support.BaseEntity;
import br.ufc.courseplanner.model.support.HourGroup;
import br.ufc.courseplanner.model.support.Requirement;
import br.ufc.courseplanner.model.support.Transcript;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

@Entity
@Table(name = "curriculum_component")
public class CurriculumComponent extends BaseEntity {
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "curriculum_id", nullable = false, updatable = false)
	private Curriculum curriculum;

	@ManyToOne(optional = false)
	@JoinColumn(name = "component_id", nullable = false, updatable = false)
	private CurricularComponent component;

	@Enumerated(EnumType.ORDINAL)
	@Column(nullable = false)
	private Nature nature;

	@Column(name = "suggested_term")
	private Integer suggestedTerm;

	@ManyToMany
	@JoinTable(name = "curriculum_component_prerequisite",
			joinColumns = @JoinColumn(name = "curriculum_component_id"),
			inverseJoinColumns = @JoinColumn(name = "prerequisite_id"))
	@OrderBy("code")
	private Set<CurricularComponent> prerequisites = new LinkedHashSet<>();

	protected CurriculumComponent() {
	}

	CurriculumComponent(Curriculum curriculum, CurricularComponent component, Nature nature, Integer suggestedTerm) {
		this.curriculum = curriculum;
		this.component = component;
		this.nature = nature;
		this.suggestedTerm = suggestedTerm;
	}

	public HourGroup hourGroup() {
		return component.hourGroup(nature);
	}

	public boolean isMandatory() {
		return nature == Nature.MANDATORY;
	}

	public Requirement prerequisite() {
		return prerequisites.isEmpty() ? Requirement.none()
				: Requirement.allOf(prerequisites.stream().map(CurricularComponent::getCode).sorted().toList());
	}

	public void addPrerequisite(CurricularComponent prerequisite) {
		prerequisites.add(prerequisite);
	}

	public boolean canBeTakenBy(Transcript transcript) {
		return !component.isCompletedBy(transcript) && prerequisite().isSatisfiedBy(transcript);
	}

	public Curriculum getCurriculum() { return curriculum; }
	public CurricularComponent getComponent() { return component; }
	public Nature getNature() { return nature; }
	public Integer getSuggestedTerm() { return suggestedTerm; }
	public Set<CurricularComponent> getPrerequisites() { return Collections.unmodifiableSet(prerequisites); }
}
