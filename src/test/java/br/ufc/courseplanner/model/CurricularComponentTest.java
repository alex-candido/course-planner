package br.ufc.courseplanner.model;

import br.ufc.courseplanner.model.support.Transcript;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

class CurricularComponentTest {
	static Discipline poo() {
		var poo = new Discipline("CK0282", "Programação Orientada a Objetos", 64);
		poo.addPrerequisite(new Discipline("CK0211", "Fundamentos de Programação", 64));
		int alternative = 1;
		for (String code : List.of("TI0142", "CK0112", "CK0235", "SMD0017")) {
			poo.addEquivalence(alternative++, code);
		}
		return poo;
	}

	static Activity complementary() {
		return new Activity("ECP0002", "Atividades Complementares", 136, ActivityType.COMPLEMENTARY);
	}

	@Test
	void disciplineShouldCountAllOrNothing() {
		assertThat(poo().completedHours(Transcript.of(Set.of("CK0282"), Map.of()))).isEqualTo(64);
		assertThat(poo().completedHours(Transcript.empty())).isZero();
	}

	@Test
	void disciplineShouldBeCompletedByAnEquivalent() {
		assertThat(poo().isCompletedBy(Transcript.of(Set.of("SMD0017"), Map.of()))).isTrue();
	}

	@Test
	void activityShouldCountPartialHoursUpToItsWorkload() {
		assertThat(complementary().completedHours(Transcript.of(Set.of(), Map.of("ECP0002", 40)))).isEqualTo(40);
		assertThat(complementary().completedHours(Transcript.of(Set.of(), Map.of("ECP0002", 500)))).isEqualTo(136);
		assertThat(complementary().isCompletedBy(Transcript.of(Set.of(), Map.of("ECP0002", 40)))).isFalse();
		assertThat(complementary().isCompletedBy(Transcript.of(Set.of(), Map.of("ECP0002", 136)))).isTrue();
	}

	@Test
	void shouldSumHoursOfMixedComponentsThroughTheSameCall() {
		List<CurricularComponent> components = List.of(poo(), complementary());
		var transcript = Transcript.of(Set.of("CK0282"), Map.of("ECP0002", 40));

		int total = components.stream().mapToInt(component -> component.completedHours(transcript)).sum();

		assertThat(total).isEqualTo(64 + 40);
		assertThat(components).extracting(CurricularComponent::kindLabel)
				.containsExactly("Disciplina", "Atividades Complementares");
	}

	@Test
	void shouldBeTakenOnlyWhenNotCompletedAndPrerequisitesAreMet() {
		assertThat(poo().canBeTakenBy(Transcript.empty())).isFalse();
		assertThat(poo().canBeTakenBy(Transcript.of(Set.of("CK0211"), Map.of()))).isTrue();
		assertThat(poo().canBeTakenBy(Transcript.of(Set.of("CK0211", "CK0282"), Map.of()))).isFalse();
	}

	@Test
	void shouldConvertWorkloadToCredits() {
		assertThat(poo().credits()).isEqualTo(64 / CurricularComponent.HOURS_PER_CREDIT).isEqualTo(4);
	}
}
