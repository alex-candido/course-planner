package br.ufc.courseplanner.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import br.ufc.courseplanner.model.Activity;
import br.ufc.courseplanner.model.ActivityType;
import br.ufc.courseplanner.model.Course;
import br.ufc.courseplanner.model.CurricularComponent;
import br.ufc.courseplanner.model.Curriculum;
import br.ufc.courseplanner.model.CurriculumComponent;
import br.ufc.courseplanner.model.Discipline;
import br.ufc.courseplanner.model.Institution;
import br.ufc.courseplanner.support.Institutions;
import br.ufc.courseplanner.model.Nature;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CurriculumRepositoryTest {
	static final Curriculum.HourLimits LIMITS = new Curriculum.HourLimits(3600, 2728, 512, 688, 128, 448);

	@Autowired InstitutionRepository institutions;
	@Autowired CourseRepository courses;
	@Autowired CurriculumRepository curricula;
	@Autowired CurricularComponentRepository components;
	@Autowired TestEntityManager em;

	// a instituição é salva antes: o catálogo de cadeiras é dela
	Institution institution(String slug) {
		return institutions.save(Institutions.sample(slug, slug.toUpperCase(), "Instituição " + slug));
	}

	<T extends CurricularComponent> T component(Institution institution, T component) {
		return components.save(institution.addComponent(component));
	}

	@Test
	void shouldPersistTheWholeCurriculumThroughTheCampus() {
		var institution = institution("inst-teste");
		var poo = component(institution, new Discipline("XX0282", "Programação Orientada a Objetos", 64));
		var embedded = component(institution, new Discipline("XX0148", "Sistemas Embarcados", 64));
		var internship = component(institution, new Activity("XX0134", "Estágio Supervisionado", 160, ActivityType.INTERNSHIP));

		var course = institution.addCampus("sobral", "Sobral", "Sobral")
				.addCourse("curso-de-teste", "Curso de Teste", "cpu", "#1f5fbf");
		var curriculum = course.addCurriculum("2024.1", LIMITS);
		curriculum.markAsCurrent();
		curriculum.include(poo, Nature.MANDATORY, 2);
		curriculum.include(embedded, Nature.ELECTIVE, null);
		curriculum.include(internship, Nature.MANDATORY, 10);
		curriculum.addTrack("hardware", "Hardware", "Sistemas embarcados e eletrônica").add(embedded);
		institutions.saveAndFlush(institution);
		em.clear();

		var found = curricula.findByCourseCampusInstitutionSlugAndCourseCampusSlugAndCourseSlugAndCode(
				"inst-teste", "sobral", "curso-de-teste", "2024.1").orElseThrow();
		assertThat(found.getCourse().getInstitution().getAcronym()).isEqualTo("INST-TESTE");
		assertThat(found.isCurrent()).isTrue();
		assertThat(found.getLimits().maxHoursPerTerm()).isEqualTo(448);
		assertThat(found.getComponents()).extracting(CurriculumComponent::getNature)
				.containsExactlyInAnyOrder(Nature.MANDATORY, Nature.ELECTIVE, Nature.MANDATORY);
		assertThat(found.findTrack("hardware").orElseThrow().getComponents())
				.extracting(CurricularComponent::getCode).containsExactly("XX0148");
	}

	@Test
	void shouldLoadEachComponentAsItsOwnSubclass() {
		var institution = institution("inst-tipos");
		component(institution, new Discipline("XX0211", "Fundamentos de Programação", 64));
		component(institution, new Activity("XX0002", "Atividades Complementares", 136, ActivityType.COMPLEMENTARY));
		components.flush();
		em.clear();

		assertThat(components.findByInstitutionSlugAndCode("inst-tipos", "XX0211").orElseThrow()).isInstanceOf(Discipline.class);
		assertThat(components.findByInstitutionSlugAndCode("inst-tipos", "XX0002").orElseThrow()).isInstanceOf(Activity.class)
				.extracting(c -> ((Activity) c).getType()).isEqualTo(ActivityType.COMPLEMENTARY);
	}

	@Test
	void shouldPersistPrerequisitesPerCurriculumAndEquivalencesAsLists() {
		var institution = institution("inst-req");
		var programming = component(institution, new Discipline("XX0211", "Programação", 64));
		var calculus = component(institution, new Discipline("XX0181", "Cálculo", 64));
		var with = institution.addComponent(new Discipline("XX0300", "Com requisitos", 64));
		with.addEquivalence(1, "OLD01");
		with.addEquivalence(1, "OLD02");
		with.addEquivalence(2, "OLD03");
		components.save(with);
		var item = institution.addCampus("sede", "Sede", "Cidade")
				.addCourse("curso-req", "Curso", null, null).addCurriculum("2024.1", LIMITS)
				.include(with, Nature.MANDATORY, 2);
		item.addPrerequisite(programming);
		item.addPrerequisite(calculus);
		institutions.saveAndFlush(institution);
		em.clear();

		var found = curricula.findByCourseCampusInstitutionSlugAndCourseCampusSlugAndCourseSlugAndCode(
				"inst-req", "sede", "curso-req", "2024.1").orElseThrow().getComponents().getFirst();
		assertThat(found.prerequisite().describe()).isEqualTo("XX0181 E XX0211");
		assertThat(found.getComponent().equivalence().describe()).isEqualTo("(OLD01 E OLD02) OU OLD03");
		assertThat(em.getEntityManager()
				.createNativeQuery("select count(*) from curriculum_component_prerequisite where curriculum_component_id = :id")
				.setParameter("id", found.getId())
				.getSingleResult()).isEqualTo(2L);
	}

	@Test
	void shouldFindCourseAndCurriculumByTheirPublicSlug() {
		var institution = institution("inst-slug");
		var course = institution.addCampus("pici", "Campus do Pici", "Fortaleza")
				.addCourse("engenharia-de-computacao", "Engenharia de Computação", null, null);
		course.addCurriculum("2024.1", LIMITS).markAsCurrent();
		institutions.saveAndFlush(institution);

		assertThat(courses.findByPublicSlug("inst-slug-pici-engenharia-de-computacao")).get()
				.extracting(Course::getName).isEqualTo("Engenharia de Computação");
		assertThat(curricula.findByPublicSlug("inst-slug-pici-engenharia-de-computacao-2024-1")).get()
				.extracting(Curriculum::getCode).isEqualTo("2024.1");
		assertThat(courses.findByPublicSlug("inst-slug-pici-engenharia")).isEmpty();
		assertThat(curricula.findByPublicSlug("inst-slug-pici-engenharia-de-computacao-2024-2")).isEmpty();
	}

	@Test
	void shouldUseTheDefaultIconWhenNoneIsGiven() {
		var course = Institutions.sample("inst-icone", "II", "Outra").addCampus("sede", "Sede", "Cidade")
				.addCourse("outro-curso", "Direito", null, null);

		assertThat(course.getIcon()).isEqualTo(Course.DEFAULT_ICON);
	}

	@Test
	void shouldAllowTheSameCourseSlugInEachCampusButNotTwiceInOne() {
		var ufc = Institutions.sample("inst-a", "A", "Instituição A");
		var fortaleza = ufc.addCampus("fortaleza", "Fortaleza", "Fortaleza");
		fortaleza.addCourse("medicina", "Medicina", null, null);
		ufc.addCampus("sobral", "Sobral", "Sobral").addCourse("medicina", "Medicina", null, null);
		institutions.saveAndFlush(ufc);

		assertThat(courses.findByCampusInstitutionSlugAndCampusSlugAndSlug("inst-a", "sobral", "medicina")).isPresent();

		fortaleza.addCourse("medicina", "Medicina de novo", null, null);
		assertThatThrownBy(() -> institutions.saveAndFlush(ufc)).isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void shouldAllowTheSameComponentCodeOnlyOncePerInstitution() {
		var ufc = institution("inst-ufc");
		var ufrj = institution("inst-ufrj");
		components.saveAndFlush(ufc.addComponent(new Discipline("XX0180", "Estruturas de Dados", 64)));
		components.saveAndFlush(ufrj.addComponent(new Discipline("XX0180", "Outra na UFRJ", 64)));

		assertThatThrownBy(() -> components.saveAndFlush(ufc.addComponent(new Discipline("XX0180", "Repetida", 64))))
				.isInstanceOf(DataIntegrityViolationException.class);
	}
}
