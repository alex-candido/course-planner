package br.ufc.courseplanner.model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

import br.ufc.courseplanner.model.support.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Trilha (ênfase): uma área de aprofundamento oferecida pela estrutura curricular, como "Hardware".
 * Agrupa componentes que existem por conta própria e podem estar em várias trilhas (agregação).
 */
@Entity
@Table(name = "track")
public class Track extends BaseEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "curriculum_id", nullable = false, updatable = false)
	private Curriculum curriculum;

	@Column(nullable = false)
	private String slug;

	@Column(nullable = false)
	private String name;

	private String description;

	@ManyToMany
	@JoinTable(name = "track_component",
			joinColumns = @JoinColumn(name = "track_id"),
			inverseJoinColumns = @JoinColumn(name = "component_id"))
	private Set<CurricularComponent> components = new LinkedHashSet<>();

	protected Track() {
		// exigido pelo JPA
	}

	Track(Curriculum curriculum, String slug, String name, String description) {
		this.curriculum = curriculum;
		this.slug = slug;
		this.name = name;
		this.description = description;
	}

	public void add(CurricularComponent component) {
		components.add(component);
	}

	public boolean contains(CurricularComponent component) {
		return components.contains(component);
	}

	public Curriculum getCurriculum() { return curriculum; }
	public String getSlug() { return slug; }
	public String getName() { return name; }
	public String getDescription() { return description; }
	public Set<CurricularComponent> getComponents() { return Collections.unmodifiableSet(components); }
}
