package br.ufc.courseplanner.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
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
import br.ufc.courseplanner.model.AcademicOrganization;
import br.ufc.courseplanner.model.AdministrativeCategory;
import br.ufc.courseplanner.model.Institution;
import br.ufc.courseplanner.repository.CourseRepository;
import br.ufc.courseplanner.repository.InstitutionRepository;
import br.ufc.courseplanner.support.CleanDatabaseConfig;

@SpringBootTest
@Import(CleanDatabaseConfig.class)
@Transactional
class CurriculumSeederTest {
	private static final Pattern CODE = Pattern.compile("[A-Z]+[0-9]+");

	@Autowired
	CourseRepository courses;

	Curriculum current(String courseSlug) {
		return courses.findByCampusInstitutionSlugAndCampusSlugAndSlug("ufc", "pici", courseSlug).orElseThrow().currentCurriculum().orElseThrow();
	}

	Curriculum engComp() {
		var curriculum = current("engenharia-de-computacao");
		assertThat(curriculum.getCourse().getIcon()).isEqualTo("cpu");
		return curriculum;
	}

	static CurriculumComponent item(Curriculum curriculum, String code) {
		return curriculum.getComponents().stream()
				.filter(item -> item.getComponent().getCode().equals(code)).findFirst().orElseThrow();
	}

	@Autowired
	InstitutionRepository institutions;

	@Test
	void shouldLoadInstitutionsWithCategoryOrganizationAndSeat() {
		var ufc = institutions.findBySlug("ufc").orElseThrow();
		assertThat(ufc.getCategory()).isEqualTo(AdministrativeCategory.FEDERAL);
		assertThat(ufc.getOrganization()).isEqualTo(AcademicOrganization.UNIVERSITY);
		assertThat(ufc.getCity()).isEqualTo("Fortaleza");
		assertThat(ufc.getState()).isEqualTo("CE");

		assertThat(institutions.findBySlug("ifce").orElseThrow().getOrganization())
				.isEqualTo(AcademicOrganization.FEDERAL_INSTITUTE);
		assertThat(institutions.findBySlug("unifor").orElseThrow().getCategory())
				.isEqualTo(AdministrativeCategory.PRIVATE);
		assertThat(institutions.findAll()).hasSize(18)
				.extracting(Institution::getCategory).contains(AdministrativeCategory.values());
	}

	@Autowired
	CurriculumSeeder seeder;

	// banco que já tinha cursos (de uma versão anterior do seed) ganha as instituições novas da lista
	@Test
	void shouldAddMissingInstitutionsEvenWhenTheDatabaseAlreadyHasCourses() {
		institutions.delete(institutions.findBySlug("usp").orElseThrow());
		institutions.flush();

		seeder.run(null);

		assertThat(institutions.findBySlug("usp")).get().extracting(Institution::getCity).isEqualTo("São Paulo");
		assertThat(institutions.findAll()).hasSize(18);
	}

	@Test
	void shouldLoadTheCurrentCurriculumWithAllItsComponents() {
		var curriculum = engComp();

		assertThat(curriculum.getCode()).isEqualTo("2024.1");
		assertThat(curriculum.getComponents()).hasSize(115);
		assertThat(curriculum.getComponents().stream().filter(CurriculumComponent::isMandatory)).hasSize(44);
	}

	@ParameterizedTest
	@CsvSource({
			"engenharia-de-computacao, 115, 3600",
			"engenharia-eletrica, 94, 3788",
			"engenharia-de-telecomunicacoes, 86, 3600" })
	void shouldMatchThePublishedWorkloadOfEachEngineering(String courseSlug, int components, int totalHours) {
		var curriculum = current(courseSlug);
		var limits = curriculum.getLimits();
		assertThat(curriculum.getComponents()).hasSize(components);
		assertThat(mandatoryHours(curriculum, Discipline.class)).isEqualTo(limits.mandatoryHours());
		assertThat(mandatoryHours(curriculum, Activity.class)).isEqualTo(limits.activityHours());
		assertThat(limits.mandatoryHours() + limits.activityHours() + limits.electiveMinHours())
				.isEqualTo(limits.totalMinHours()).isEqualTo(totalHours);
	}

	@Test
	void shouldKeepPrerequisitesOfEachCurriculum() {
		assertThat(item(current("engenharia-de-computacao"), "CB0707").prerequisite().describe()).isEqualTo("CB0705");
		assertThat(item(current("engenharia-eletrica"), "CB0707").prerequisite().describe()).isEqualTo("TL0018");
	}

	@Test
	void shouldOnlyHavePrerequisitesInsideTheCurriculum() {
		var curriculum = engComp();
		Set<String> codes = curriculum.getComponents().stream()
				.map(item -> item.getComponent().getCode()).collect(Collectors.toSet());

		for (var item : curriculum.getComponents()) {
			String prerequisites = item.prerequisite().describe();
			CODE.matcher(prerequisites).results().map(match -> match.group())
					.forEach(code -> assertThat(codes).as("pré-requisito de " + item.getComponent().getCode()).contains(code));
		}
	}

	@Test
	void shouldLoadPrerequisitesAndEquivalencesFromTheLists() {
		var items = engComp().getComponents().stream()
				.collect(Collectors.toMap(item -> item.getComponent().getCode(), item -> item));
		assertThat(items.get("CB0705").prerequisite().describe()).isEqualTo("CB0704");
		assertThat(items.get("TK0294").getComponent().equivalence().describe())
				.isEqualTo("(TK0134 E TK0143) OU (TK0133 E TK0134)");
		assertThat(items.get("CB0704").getComponent().equivalence().describe()).contains(" OU ");
	}

	@Test
	void shouldLoadTheSuggestedTracks() {
		var curriculum = engComp();

		assertThat(curriculum.getTracks()).extracting(Track::getSlug)
				.containsExactlyInAnyOrder("hardware", "software", "redes", "ia-dados");
		assertThat(curriculum.findTrack("hardware").orElseThrow().getComponents())
				.extracting(CurricularComponent::getCode).contains("TI0148");
	}

	@Test
	void shouldGiveEveryCourseAtLeastOneTrack() {
		for (var course : courses.findAll()) {
			for (var curriculum : course.getCurricula()) {
				assertThat(curriculum.getTracks())
						.as("trilhas de " + course.getSlug() + " " + curriculum.getCode())
						.isNotEmpty();
			}
		}
	}

	@ParameterizedTest
	@CsvSource({
			"engenharia-de-computacao, hardware software redes ia-dados",
			"engenharia-eletrica, sistemas-de-energia energias-renovaveis controle-e-automacao eletronica-e-sinais",
			"engenharia-de-telecomunicacoes, redes comunicacoes fotonica sinais-e-ia gestao-e-inovacao" })
	void shouldLoadTheSuggestedTracksOfEachCourse(String courseSlug, String trackSlugs) {
		var curriculum = current(courseSlug);
		var expected = Set.of(trackSlugs.split(" "));

		assertThat(curriculum.getTracks()).extracting(Track::getSlug).containsExactlyInAnyOrderElementsOf(expected);
		var codes = curriculum.getComponents().stream()
				.map(item -> item.getComponent().getCode()).collect(Collectors.toSet());
		for (var track : curriculum.getTracks()) {
			assertThat(track.getComponents()).as("trilha " + track.getSlug()).isNotEmpty();
			assertThat(track.getComponents()).as("cadeiras da trilha " + track.getSlug())
					.extracting(CurricularComponent::getCode).isSubsetOf(codes);
		}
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
