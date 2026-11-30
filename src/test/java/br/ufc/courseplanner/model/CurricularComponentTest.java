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
		poo.setRequirements("( CK0211 )", "( TI0142 OU CK0112 OU CK0235 OU SMD0017 )");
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

	/** Quem passou em SMD0017 (POO do SMD) tem a POO de Eng. Comp. concluída. */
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

	/** Polimorfismo: a mesma chamada, cada tipo responde do seu jeito. */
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
