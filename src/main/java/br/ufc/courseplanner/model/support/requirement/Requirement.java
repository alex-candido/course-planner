package br.ufc.courseplanner.model.support.requirement;

import java.util.List;

import br.ufc.courseplanner.model.support.Transcript;

/**
 * Um requisito para cursar um componente, montado a partir da expressão que a UFC publica
 * (padrão Composite). "( CK0211 E CK0181 ) OU CK0112" vira a árvore:
 *
 * <pre>
 * AnyOf (OU)
 * ├── AllOf (E)
 * │   ├── Component(CK0211)
 * │   └── Component(CK0181)
 * └── Component(CK0112)
 * </pre>
 *
 * Cada nó responde {@link #isSatisfiedBy(Transcript)} do seu jeito, e quem pergunta não precisa
 * saber se fala com uma folha ou com um grupo. A mesma árvore serve para as equivalências.
 */
public abstract class Requirement {

	/** O requisito está cumprido por este histórico? */
	public abstract boolean isSatisfiedBy(Transcript transcript);

	/** Os códigos que faltam para cumprir; vazio quando já está cumprido. */
	public abstract List<String> missingFor(Transcript transcript);

	/** A expressão de volta em texto, ex.: "(CK0211 E CK0181) OU CK0112". */
	public abstract String describe();

	/** Monta a árvore a partir da expressão; vazia ou nula vira "sem requisito". */
	public static Requirement parse(String expression) {
		if (expression == null || expression.isBlank()) {
			return none();
		}
		return new RequirementParser(expression).parse();
	}

	/** Sem requisito: um "todos de" sem ninguém está sempre cumprido. */
	public static Requirement none() {
		return new AllOfRequirement(List.of());
	}

	@Override
	public String toString() {
		return describe();
	}
}
