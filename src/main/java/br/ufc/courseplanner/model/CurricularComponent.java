package br.ufc.courseplanner.model;

import br.ufc.courseplanner.model.support.HourGroup;
import br.ufc.courseplanner.model.support.Transcript;
import br.ufc.courseplanner.model.support.requirement.Requirement;
import br.ufc.courseplanner.model.support.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

/**
 * O componente curricular: algo que se cursa e conta horas para a formatura. Nunca existe um
 * componente "genérico": ele é uma {@link Discipline} (concluída por aprovação) ou uma
 * {@link Activity} (concluída cumprindo horas). Cada tipo responde do seu jeito quantas horas o
 * aluno já cumpriu ({@link #completedHours(Transcript)}); o resto do sistema não precisa saber qual é.
 *
 * <p>As duas subclasses ficam na mesma tabela (SINGLE_TABLE), diferenciadas pela coluna "kind",
 * que guarda um número fixo: {@value #DISCIPLINE} para disciplina e {@value #ACTIVITY} para atividade.
 */
@Entity
@Table(name = "curricular_component")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "kind", discriminatorType = DiscriminatorType.INTEGER)
public abstract class CurricularComponent extends BaseEntity {

	/** Valor da coluna "kind" para {@link Discipline}. */
	public static final String DISCIPLINE = "0";
	/** Valor da coluna "kind" para {@link Activity}. */
	public static final String ACTIVITY = "1";

	/** Na UFC, 1 crédito equivale a 16 horas-aula. */
	public static final int HOURS_PER_CREDIT = 16;

	@Column(nullable = false, unique = true)
	protected String code;

	@Column(nullable = false)
	protected String name;

	@Column(name = "workload_hours", nullable = false)
	protected int workloadHours;

	/** Expressão de pré-requisitos, ex.: "( CK0211 E CK0181 )"; nula quando não há. */
	private String prerequisites;

	/** Expressão de equivalências, ex.: "( TI0142 OU SMD0017 )"; nula quando não há. */
	private String equivalences;

	protected CurricularComponent() {
		// exigido pelo JPA
	}

	protected CurricularComponent(String code, String name, int workloadHours) {
		this.code = code;
		this.name = name;
		this.workloadHours = workloadHours;
	}

	/** Quantas horas deste componente o aluno já cumpriu, no máximo a carga horária dele. */
	public abstract int completedHours(Transcript transcript);

	/** Como o componente aparece na tela: "Disciplina", "Estágio"... */
	public abstract String kindLabel();

	/**
	 * Entra na carga horária de um semestre do plano? Disciplina, TCC e estágio sim; complementares
	 * e extensão são cumpridas ao longo do curso, fora da grade.
	 */
	public abstract boolean isScheduledInTerms();

	/**
	 * Em qual exigência de horas esta cadeira conta, dada a natureza dela na matriz: uma disciplina
	 * conta como obrigatória ou optativa; uma atividade conta sempre como atividade.
	 */
	public abstract HourGroup hourGroup(Nature nature);

	/** Concluído quando as horas cumpridas chegam à carga horária. */
	public boolean isCompletedBy(Transcript transcript) {
		return completedHours(transcript) >= workloadHours;
	}

	/** Pode ser cursado agora: ainda não foi concluído e os pré-requisitos estão cumpridos. */
	public boolean canBeTakenBy(Transcript transcript) {
		return !isCompletedBy(transcript) && prerequisite().isSatisfiedBy(transcript);
	}

	public Requirement prerequisite() {
		return Requirement.parse(prerequisites);
	}

	public Requirement equivalence() {
		return Requirement.parse(equivalences);
	}

	public boolean hasEquivalences() {
		return equivalences != null && !equivalences.isBlank();
	}

	public void setRequirements(String prerequisites, String equivalences) {
		this.prerequisites = blankToNull(prerequisites);
		this.equivalences = blankToNull(equivalences);
	}

	public int credits() {
		return workloadHours / HOURS_PER_CREDIT;
	}

	public String getCode() { return code; }
	public String getName() { return name; }
	public int getWorkloadHours() { return workloadHours; }
	public String getPrerequisites() { return prerequisites; }
	public String getEquivalences() { return equivalences; }

	private static String blankToNull(String value) {
		return value == null || value.isBlank() ? null : value.trim();
	}
}
