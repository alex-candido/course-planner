package br.ufc.courseplanner.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import br.ufc.courseplanner.model.support.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

@Entity
@Table(name = "institution")
public class Institution extends BaseEntity {
	@Column(nullable = false, unique = true)
	private String slug;

	@Column(nullable = false)
	private String acronym;

	@Column(nullable = false)
	private String name;

	@Enumerated(EnumType.ORDINAL)
	@Column(nullable = false)
	private AdministrativeCategory category;

	@Enumerated(EnumType.ORDINAL)
	@Column(nullable = false)
	private AcademicOrganization organization;

	@Column(nullable = false)
	private String city;

	@Column(nullable = false)
	private String state;

	@OneToMany(mappedBy = "institution", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("name")
	private List<Campus> campuses = new ArrayList<>();

	protected Institution() {
	}

	public Institution(String slug, String acronym, String name, AdministrativeCategory category,
			AcademicOrganization organization, String city, String state) {
		this.slug = slug;
		this.acronym = acronym;
		this.name = name;
		this.category = category;
		this.organization = organization;
		this.city = city;
		this.state = state;
	}

	public Campus addCampus(String slug, String name, String city) {
		return addCampus(slug, name, city, "CE", "BR");
	}

	public Campus addCampus(String slug, String name, String city, String state, String country) {
		var campus = new Campus(this, slug, name, city, state, country);
		campuses.add(campus);
		return campus;
	}

	public <T extends CurricularComponent> T addComponent(T component) {
		component.belongTo(this);
		return component;
	}

	public String getSlug() { return slug; }
	public String getAcronym() { return acronym; }
	public String getName() { return name; }
	public AdministrativeCategory getCategory() { return category; }
	public AcademicOrganization getOrganization() { return organization; }
	public String getCity() { return city; }
	public String getState() { return state; }
	public List<Campus> getCampuses() { return Collections.unmodifiableList(campuses); }
}
