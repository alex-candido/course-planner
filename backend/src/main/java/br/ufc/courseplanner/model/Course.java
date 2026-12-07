package br.ufc.courseplanner.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import br.ufc.courseplanner.model.support.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

@Entity
@Table(name = "course")
public class Course extends BaseEntity {
	public static final String DEFAULT_ICON = "graduation-cap";

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "campus_id", nullable = false, updatable = false)
	private Campus campus;

	@Column(nullable = false)
	private String slug;

	@Column(nullable = false)
	private String name;

	@Column(nullable = false)
	private String icon = DEFAULT_ICON;

	private String color;

	@Enumerated(EnumType.ORDINAL)
	@Column(nullable = false)
	private Degree degree;

	@Enumerated(EnumType.ORDINAL)
	@Column(nullable = false)
	private Modality modality;

	@Enumerated(EnumType.ORDINAL)
	@Column(nullable = false)
	private Shift shift;

	@OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("code DESC")
	private List<Curriculum> curricula = new ArrayList<>();

	protected Course() {
	}

	Course(Campus campus, String slug, String name, String icon, String color, Degree degree, Modality modality,
			Shift shift) {
		this.campus = campus;
		this.slug = slug;
		this.name = name;
		this.icon = icon == null || icon.isBlank() ? DEFAULT_ICON : icon;
		this.color = color;
		this.degree = degree == null ? Degree.BACHELOR : degree;
		this.modality = modality == null ? Modality.IN_PERSON : modality;
		this.shift = shift == null ? Shift.FULL_TIME : shift;
	}

	public Curriculum addCurriculum(String code, Curriculum.HourLimits limits) {
		return addCurriculum(code, limits, 10, 15, 10);
	}

	public Curriculum addCurriculum(String code, Curriculum.HourLimits limits, int minSemesters, int maxSemesters,
			int standardSemesters) {
		var curriculum = new Curriculum(this, code, limits, minSemesters, maxSemesters, standardSemesters);
		curricula.add(curriculum);
		return curriculum;
	}

	public Optional<Curriculum> currentCurriculum() {
		return curricula.stream().filter(Curriculum::isCurrent).findFirst();
	}

	public String getPublicSlug() {
		return getInstitution().getSlug() + "-" + campus.getSlug() + "-" + slug;
	}

	public Campus getCampus() { return campus; }
	public Institution getInstitution() { return campus.getInstitution(); }
	public String getSlug() { return slug; }
	public String getName() { return name; }
	public String getIcon() { return icon; }
	public String getColor() { return color; }
	public Degree getDegree() { return degree; }
	public Modality getModality() { return modality; }
	public Shift getShift() { return shift; }
	public List<Curriculum> getCurricula() { return Collections.unmodifiableList(curricula); }
}
