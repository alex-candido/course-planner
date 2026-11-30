package br.ufc.courseplanner.model;

import br.ufc.courseplanner.model.support.Transcript;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import br.ufc.courseplanner.model.support.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * A estrutura curricular: uma versão da matriz do curso (ex.: Eng. Comp. 2024.1). As regras de
 * formatura mudam de uma versão para outra, por isso as cargas horárias ficam aqui.
 */
@Entity
@Table(name = "curriculum")
public class Curriculum extends BaseEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "course_id", nullable = false, updatable = false)
	private Course course;

	@Column(nullable = false)
	private String code;

	/** A estrutura vigente para quem entra hoje no curso. */
	@Column(nullable = false)
	private boolean current;

	@Embedded
	private HourLimits limits;

	@OneToMany(mappedBy = "curriculum", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<CurriculumComponent> components = new ArrayList<>();

	@OneToMany(mappedBy = "curriculum", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<Track> tracks = new ArrayList<>();

	protected Curriculum() {
		// exigido pelo JPA
	}

	Curriculum(Course course, String code, HourLimits limits) {
		this.course = course;
		this.code = code;
		this.limits = limits;
	}

	/** Coloca um componente na matriz, com a natureza e o semestre sugerido desta estrutura. */
	public CurriculumComponent include(CurricularComponent component, Nature nature, Integer suggestedTerm) {
		var entry = new CurriculumComponent(this, component, nature, suggestedTerm);
		components.add(entry);
		return entry;
	}

	public Track addTrack(String slug, String name, String description) {
		var track = new Track(this, slug, name, description);
		tracks.add(track);
		return track;
	}

	public Optional<Track> findTrack(String slug) {
		return tracks.stream().filter(track -> track.getSlug().equals(slug)).findFirst();
	}

	/**
	 * O histórico "completo" para esta matriz: além do que o aluno marcou, entram os códigos das
	 * cadeiras concluídas por equivalência ou por horas (ex.: quem fez SMD0017 passa a ter CK0282).
	 * Assim os pré-requisitos enxergam essas cadeiras.
	 */
	public Transcript resolve(Transcript transcript) {
		var completed = components.stream()
				.map(CurriculumComponent::getComponent)
				.filter(component -> component.isCompletedBy(transcript))
				.map(CurricularComponent::getCode)
				.toList();
		return transcript.withPassed(completed);
	}

	public void markAsCurrent() {
		this.current = true;
	}

	public Course getCourse() { return course; }
	public String getCode() { return code; }
	public boolean isCurrent() { return current; }
	public HourLimits getLimits() { return limits; }
	public List<CurriculumComponent> getComponents() { return Collections.unmodifiableList(components); }
	public List<Track> getTracks() { return Collections.unmodifiableList(tracks); }

	/**
	 * As cargas horárias exigidas para se formar e os limites por semestre letivo
	 * (ex.: 2024.1 de Eng. Comp.: 3600h no total, de 128h a 448h por semestre).
	 */
	@Embeddable
	public record HourLimits(
			@Column(name = "total_min_hours", nullable = false) int totalMinHours,
			@Column(name = "mandatory_hours", nullable = false) int mandatoryHours,
			@Column(name = "elective_min_hours", nullable = false) int electiveMinHours,
			@Column(name = "activity_hours", nullable = false) int activityHours,
			@Column(name = "min_hours_per_term", nullable = false) int minHoursPerTerm,
			@Column(name = "max_hours_per_term", nullable = false) int maxHoursPerTerm) {
	}
}
