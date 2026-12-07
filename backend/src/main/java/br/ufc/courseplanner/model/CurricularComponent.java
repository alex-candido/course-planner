package br.ufc.courseplanner.model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

import br.ufc.courseplanner.model.support.BaseEntity;
import br.ufc.courseplanner.model.support.Equivalence;
import br.ufc.courseplanner.model.support.HourGroup;
import br.ufc.courseplanner.model.support.Requirement;
import br.ufc.courseplanner.model.support.Transcript;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

@Entity
@Table(name = "curricular_component")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "kind", discriminatorType = DiscriminatorType.INTEGER)
public abstract class CurricularComponent extends BaseEntity {
	public static final String DISCIPLINE = "0";
	public static final String ACTIVITY = "1";

	public static final int HOURS_PER_CREDIT = 16;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "institution_id", nullable = false, updatable = false)
	private Institution institution;

	@Column(nullable = false)
	protected String code;

	@Column(nullable = false)
	protected String name;

	@Column(name = "workload_hours", nullable = false)
	protected int workloadHours;

	@ElementCollection
	@CollectionTable(name = "component_equivalence", joinColumns = @JoinColumn(name = "component_id"))
	@OrderBy("alternative, code")
	private Set<Equivalence> equivalences = new LinkedHashSet<>();

	protected CurricularComponent() {
	}

	protected CurricularComponent(String code, String name, int workloadHours) {
		this.code = code;
		this.name = name;
		this.workloadHours = workloadHours;
	}

	public abstract int completedHours(Transcript transcript);

	public abstract String kindLabel();

	public abstract boolean isScheduledInTerms();

	public abstract HourGroup hourGroup(Nature nature);

	public boolean isCompletedBy(Transcript transcript) {
		return completedHours(transcript) >= workloadHours;
	}

	public Requirement equivalence() {
		Map<Integer, List<String>> alternatives = equivalences.stream().collect(Collectors.groupingBy(
				Equivalence::alternative, TreeMap::new, Collectors.mapping(Equivalence::code, Collectors.toList())));
		return Requirement.anyOf(alternatives.values().stream().map(Requirement::allOf).toList());
	}

	public boolean hasEquivalences() {
		return !equivalences.isEmpty();
	}

	public void addEquivalence(int alternative, String code) {
		equivalences.add(new Equivalence(alternative, code));
	}

	void belongTo(Institution institution) {
		this.institution = institution;
	}

	public int credits() {
		return workloadHours / HOURS_PER_CREDIT;
	}

	public Institution getInstitution() { return institution; }
	public String getCode() { return code; }
	public String getName() { return name; }
	public int getWorkloadHours() { return workloadHours; }
	public Set<Equivalence> getEquivalences() { return Collections.unmodifiableSet(equivalences); }
}
