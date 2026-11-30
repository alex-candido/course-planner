package br.ufc.courseplanner.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import br.ufc.courseplanner.model.support.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

/**
 * O curso de graduação (ex.: Engenharia de Computação). Tem uma ou mais estruturas curriculares
 * (composição: a estrutura não existe sem o curso).
 */
@Entity
@Table(name = "course")
public class Course extends BaseEntity {

	public static final String DEFAULT_ICON = "graduation-cap";

	@Column(nullable = false, unique = true)
	private String slug;

	@Column(nullable = false)
	private String name;

	/** Nome de um ícone do Lucide (https://lucide.dev), ex.: "cpu". */
	@Column(nullable = false)
	private String icon = DEFAULT_ICON;

	/** Cor do curso em hex (ex.: "#1f5fbf"); opcional. */
	private String color;

	@OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("code DESC")
	private List<Curriculum> curricula = new ArrayList<>();

	protected Course() {
		// exigido pelo JPA
	}

	public Course(String slug, String name, String icon, String color) {
		this.slug = slug;
		this.name = name;
		this.icon = icon == null || icon.isBlank() ? DEFAULT_ICON : icon;
		this.color = color;
	}

	/** Cria uma estrutura curricular deste curso (o curso é dono dela). */
	public Curriculum addCurriculum(String code, Curriculum.HourLimits limits) {
		var curriculum = new Curriculum(this, code, limits);
		curricula.add(curriculum);
		return curriculum;
	}

	/** A estrutura vigente, se houver uma marcada. */
	public Optional<Curriculum> currentCurriculum() {
		return curricula.stream().filter(Curriculum::isCurrent).findFirst();
	}

	public String getSlug() { return slug; }
	public String getName() { return name; }
	public String getIcon() { return icon; }
	public String getColor() { return color; }
	public List<Curriculum> getCurricula() { return Collections.unmodifiableList(curricula); }
}
