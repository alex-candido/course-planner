package br.ufc.courseplanner.model;

import br.ufc.courseplanner.model.support.HourGroup;
import br.ufc.courseplanner.model.support.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Um componente dentro de uma estrutura curricular. A natureza (obrigatória ou optativa) e o
 * semestre sugerido são desta estrutura, não do componente: a mesma disciplina pode ser
 * obrigatória num curso e optativa em outro.
 */
@Entity
@Table(name = "curriculum_component")
public class CurriculumComponent extends BaseEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "curriculum_id", nullable = false, updatable = false)
	private Curriculum curriculum;

	@ManyToOne(optional = false)
	@JoinColumn(name = "component_id", nullable = false, updatable = false)
	private CurricularComponent component;

	@Enumerated(EnumType.ORDINAL) // grava Nature.value (0, 1), não a posição
	@Column(nullable = false)
	private Nature nature;

	/** Semestre em que a matriz sugere cursar; nulo para optativas sem semestre. */
	@Column(name = "suggested_term")
	private Integer suggestedTerm;

	protected CurriculumComponent() {
		// exigido pelo JPA
	}

	CurriculumComponent(Curriculum curriculum, CurricularComponent component, Nature nature, Integer suggestedTerm) {
		this.curriculum = curriculum;
		this.component = component;
		this.nature = nature;
		this.suggestedTerm = suggestedTerm;
	}

	/** Em qual exigência de horas este item conta (obrigatórias, optativas ou atividades). */
	public HourGroup hourGroup() {
		return component.hourGroup(nature);
	}

	public boolean isMandatory() {
		return nature == Nature.MANDATORY;
	}

	public Curriculum getCurriculum() { return curriculum; }
	public CurricularComponent getComponent() { return component; }
	public Nature getNature() { return nature; }
	public Integer getSuggestedTerm() { return suggestedTerm; }
}
