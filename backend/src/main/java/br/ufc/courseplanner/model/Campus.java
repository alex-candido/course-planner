package br.ufc.courseplanner.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import br.ufc.courseplanner.model.support.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

@Entity
@Table(name = "campus")
public class Campus extends BaseEntity {
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "institution_id", nullable = false, updatable = false)
	private Institution institution;

	@Column(nullable = false)
	private String slug;

	@Column(nullable = false)
	private String name;

	@Column(nullable = false)
	private String city;

	@Column(nullable = false, length = 2)
	private String state;

	@Column(nullable = false, length = 2)
	private String country;

	@OneToMany(mappedBy = "campus", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("name")
	private List<Course> courses = new ArrayList<>();

	protected Campus() {
	}

	Campus(Institution institution, String slug, String name, String city, String state, String country) {
		this.institution = institution;
		this.slug = slug;
		this.name = name;
		this.city = city;
		this.state = state;
		this.country = country;
	}

	public Course addCourse(String slug, String name, String icon, String color) {
		return addCourse(slug, name, icon, color, Degree.BACHELOR, Modality.IN_PERSON, Shift.FULL_TIME);
	}

	public Course addCourse(String slug, String name, String icon, String color, Degree degree, Modality modality,
			Shift shift) {
		var course = new Course(this, slug, name, icon, color, degree, modality, shift);
		courses.add(course);
		return course;
	}

	public Institution getInstitution() { return institution; }
	public String getSlug() { return slug; }
	public String getName() { return name; }
	public String getCity() { return city; }
	public String getState() { return state; }
	public String getCountry() { return country; }
	public List<Course> getCourses() { return Collections.unmodifiableList(courses); }
}
