package br.ufc.courseplanner.model.support;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

class RequirementTest {
	static Transcript passed(String... codes) {
		return Transcript.of(Set.of(codes), Map.of());
	}

	@Test
	void shouldBeSatisfiedWhenThereIsNoRequirement() {
		assertThat(Requirement.none().isSatisfiedBy(Transcript.empty())).isTrue();
		assertThat(Requirement.anyOf(List.of()).isSatisfiedBy(Transcript.empty())).isTrue();
	}

	@Test
	void shouldTurnASingleCodeIntoALeaf() {
		var requirement = Requirement.allOf(List.of("CK0211"));
		assertThat(requirement).isInstanceOf(ComponentRequirement.class);
		assertThat(requirement.isSatisfiedBy(passed("CK0211"))).isTrue();
		assertThat(requirement.isSatisfiedBy(passed("CK0181"))).isFalse();
	}

	@Test
	void shouldRequireAllCodesOfAList() {
		var requirement = Requirement.allOf(List.of("CK0211", "CK0181"));
		assertThat(requirement).isInstanceOf(AllOfRequirement.class);
		assertThat(requirement.isSatisfiedBy(passed("CK0211", "CK0181"))).isTrue();
		assertThat(requirement.isSatisfiedBy(passed("CK0211"))).isFalse();
		assertThat(requirement.missingFor(passed("CK0211"))).containsExactly("CK0181");
		assertThat(requirement.describe()).isEqualTo("CK0211 E CK0181");
	}

	@Test
	void shouldAcceptAnyAlternative() {
		var requirement = Requirement.anyOf(List.of(
				Requirement.allOf(List.of("TI0142")), Requirement.allOf(List.of("SMD0017"))));
		assertThat(requirement).isInstanceOf(AnyOfRequirement.class);
		assertThat(requirement.isSatisfiedBy(passed("SMD0017"))).isTrue();
		assertThat(requirement.isSatisfiedBy(passed("CK0211"))).isFalse();
	}

	@Test
	void shouldDescribeAnAlternativeThatNeedsSeveralCodes() {
		var requirement = Requirement.anyOf(List.of(
				Requirement.allOf(List.of("TK0134", "TK0143")), Requirement.allOf(List.of("TK0300"))));
		assertThat(requirement.describe()).isEqualTo("(TK0134 E TK0143) OU TK0300");
		assertThat(requirement.isSatisfiedBy(passed("TK0134"))).isFalse();
		assertThat(requirement.isSatisfiedBy(passed("TK0134", "TK0143"))).isTrue();
	}

	@Test
	void shouldPointTheShortestMissingAlternative() {
		var requirement = Requirement.anyOf(List.of(
				Requirement.allOf(List.of("A1", "B1", "C1")), Requirement.allOf(List.of("D1"))));
		assertThat(requirement.missingFor(passed("A1"))).containsExactly("D1");
	}
}
