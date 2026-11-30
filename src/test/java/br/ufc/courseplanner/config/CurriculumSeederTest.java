package br.ufc.courseplanner.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import br.ufc.courseplanner.model.Activity;
import br.ufc.courseplanner.model.CurricularComponent;
import br.ufc.courseplanner.model.Curriculum;
import br.ufc.courseplanner.model.CurriculumComponent;
import br.ufc.courseplanner.model.Discipline;
import br.ufc.courseplanner.model.Track;
import br.ufc.courseplanner.repository.CourseRepository;
import br.ufc.courseplanner.support.CleanDatabaseConfig;

/** O seed carrega a matriz de Eng. Comp. 2024.1 e ela fecha com os números publicados pela UFC. */
@SpringBootTest
@Import(CleanDatabaseConfig.class)
@Transactional
class CurriculumSeederTest {

	private static final Pattern CODE = Pattern.compile("[A-Z]+[0-9]+");

	@Autowired
	CourseRepository courses;

	Curriculum engComp() {
		var course = courses.findBySlug("engenharia-de-computacao").orElseThrow();
		assertThat(course.getIcon()).isEqualTo("cpu");
		return course.currentCurriculum().orElseThrow();
	}

	@Test
	void shouldLoadTheCurrentCurriculumWithAllItsComponents() {
		var curriculum = engComp();

		assertThat(curriculum.getCode()).isEqualTo("2024.1");
		assertThat(curriculum.getComponents()).hasSize(115);
		assertThat(curriculum.getComponents().stream().filter(CurriculumComponent::isMandatory)).hasSize(44);
	}

	/** 2400h de obrigatórias + 688h de atividades + 512h de optativas = 3600h. */
	@Test
	void shouldMatchThePublishedWorkload() {
		var curriculum = engComp();
		var limits = curriculum.getLimits();

		assertThat(mandatoryHours(curriculum, Discipline.class)).isEqualTo(limits.mandatoryHours()).isEqualTo(2400);
		assertThat(mandatoryHours(curriculum, Activity.class)).isEqualTo(limits.activityHours()).isEqualTo(688);
		assertThat(limits.mandatoryHours() + limits.activityHours() + limits.electiveMinHours())
				.isEqualTo(limits.totalMinHours());
	}

	/** Todo pré-requisito aponta para uma cadeira da própria matriz (equivalências podem ser de fora). */
	@Test
	void shouldOnlyHavePrerequisitesInsideTheCurriculum() {
		var curriculum = engComp();
		Set<String> codes = curriculum.getComponents().stream()
				.map(item -> item.getComponent().getCode()).collect(Collectors.toSet());

		for (var item : curriculum.getComponents()) {
			String prerequisites = item.getComponent().getPrerequisites();
			if (prerequisites == null) continue;
			CODE.matcher(prerequisites).results().map(match -> match.group())
					.forEach(code -> assertThat(codes).as("pré-requisito de " + item.getComponent().getCode()).contains(code));
		}
	}

	@Test
	void shouldLoadTheSuggestedTracks() {
		var curriculum = engComp();

		assertThat(curriculum.getTracks()).extracting(Track::getSlug)
				.containsExactlyInAnyOrder("hardware", "software", "redes", "ia-dados");
		assertThat(curriculum.findTrack("hardware").orElseThrow().getComponents())
				.extracting(CurricularComponent::getCode).contains("TI0148");
	}

	private static int mandatoryHours(Curriculum curriculum, Class<? extends CurricularComponent> kind) {
		return curriculum.getComponents().stream()
				.filter(CurriculumComponent::isMandatory)
				.map(CurriculumComponent::getComponent)
				.filter(kind::isInstance)
				.mapToInt(CurricularComponent::getWorkloadHours)
				.sum();
	}
}
