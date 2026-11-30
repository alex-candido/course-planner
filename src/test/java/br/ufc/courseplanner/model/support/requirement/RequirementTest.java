package br.ufc.courseplanner.model.support.requirement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import br.ufc.courseplanner.model.support.Transcript;

class RequirementTest {

	static Transcript passed(String... codes) {
		return Transcript.of(Set.of(codes), Map.of());
	}

	@Test
	void shouldBeSatisfiedWhenThereIsNoRequirement() {
		assertThat(Requirement.parse(null).isSatisfiedBy(Transcript.empty())).isTrue();
		assertThat(Requirement.parse("  ").isSatisfiedBy(Transcript.empty())).isTrue();
	}

	@Test
	void shouldParseASingleCodeAsALeaf() {
		var requirement = Requirement.parse("( CK0211 )");

		assertThat(requirement).isInstanceOf(ComponentRequirement.class);
		assertThat(requirement.isSatisfiedBy(passed("CK0211"))).isTrue();
		assertThat(requirement.isSatisfiedBy(passed("CK0181"))).isFalse();
	}

	/** Estruturas de Dados (CK0180): "( CK0211 E CK0181 )". */
	@Test
	void shouldRequireAllCodesInAnAndGroup() {
		var requirement = Requirement.parse("( CK0211 E CK0181 )");

		assertThat(requirement).isInstanceOf(AllOfRequirement.class);
		assertThat(requirement.isSatisfiedBy(passed("CK0211", "CK0181"))).isTrue();
		assertThat(requirement.isSatisfiedBy(passed("CK0211"))).isFalse();
		assertThat(requirement.missingFor(passed("CK0211"))).containsExactly("CK0181");
	}

	/** Equivalências de POO (CK0282): "( TI0142 OU CK0112 OU CK0235 OU SMD0017 )". */
	@Test
	void shouldAcceptAnyCodeInAnOrGroup() {
		var requirement = Requirement.parse("( TI0142 OU CK0112 OU CK0235 OU SMD0017 )");

		assertThat(requirement).isInstanceOf(AnyOfRequirement.class);
		assertThat(requirement.isSatisfiedBy(passed("SMD0017"))).isTrue();
		assertThat(requirement.isSatisfiedBy(passed("CK0211"))).isFalse();
	}

	@Test
	void shouldGiveAndPrecedenceOverOr() {
		var requirement = Requirement.parse("A1 E B1 OU C1");

		assertThat(requirement.describe()).isEqualTo("A1 E B1 OU C1");
		assertThat(requirement.isSatisfiedBy(passed("C1"))).isTrue();
		assertThat(requirement.isSatisfiedBy(passed("A1"))).isFalse();
		assertThat(requirement.isSatisfiedBy(passed("A1", "B1"))).isTrue();
	}

	@Test
	void shouldRespectParentheses() {
		var requirement = Requirement.parse("A1 E ( B1 OU C1 )");

		assertThat(requirement.describe()).isEqualTo("A1 E (B1 OU C1)");
		assertThat(requirement.isSatisfiedBy(passed("A1", "C1"))).isTrue();
		assertThat(requirement.isSatisfiedBy(passed("C1"))).isFalse();
	}

	/** No "OU", o que falta é o caminho mais curto. */
	@Test
	void shouldPointTheShortestMissingPathInAnOrGroup() {
		var requirement = Requirement.parse("( A1 E B1 E C1 ) OU D1");

		assertThat(requirement.missingFor(passed("A1"))).containsExactly("D1");
	}

	@Test
	void shouldRejectMalformedExpressions() {
		assertThatThrownBy(() -> Requirement.parse("( A1 E B1")).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> Requirement.parse("A1 OU")).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> Requirement.parse("A1 B1")).isInstanceOf(IllegalArgumentException.class);
	}
}
