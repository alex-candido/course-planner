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

	@Test
	void shouldPersistTheWholeCurriculumThroughTheCourse() {
		var poo = components.save(new Discipline("XX0282", "Programação Orientada a Objetos", 64));
		var embedded = components.save(new Discipline("XX0148", "Sistemas Embarcados", 64));
		var internship = components.save(new Activity("XX0134", "Estágio Supervisionado", 160, ActivityType.INTERNSHIP));

		var institution = new Institution("inst-teste", "IT", "Instituição de Teste");
		var course = institution.addCourse("curso-de-teste", "Curso de Teste", "cpu", "#1f5fbf");
		var curriculum = course.addCurriculum("2024.1", LIMITS);
		curriculum.markAsCurrent();
		curriculum.include(poo, Nature.MANDATORY, 2);
		curriculum.include(embedded, Nature.ELECTIVE, null);
		curriculum.include(internship, Nature.MANDATORY, 10);
		curriculum.addTrack("hardware", "Hardware", "Sistemas embarcados e eletrônica").add(embedded);
		institutions.saveAndFlush(institution);
		em.clear();

		var found = curricula.findByCourseInstitutionSlugAndCourseSlugAndCode("inst-teste", "curso-de-teste", "2024.1")
				.orElseThrow();
		assertThat(found.getCourse().getInstitution().getAcronym()).isEqualTo("IT");
		assertThat(found.isCurrent()).isTrue();
		assertThat(found.getLimits().maxHoursPerTerm()).isEqualTo(448);
		assertThat(found.getCourse().getIcon()).isEqualTo("cpu");
		assertThat(found.getComponents()).extracting(CurriculumComponent::getNature)
				.containsExactlyInAnyOrder(Nature.MANDATORY, Nature.ELECTIVE, Nature.MANDATORY);
		assertThat(found.findTrack("hardware").orElseThrow().getComponents())
				.extracting(CurricularComponent::getCode).containsExactly("XX0148");
	}

	@Test
	void shouldLoadEachComponentAsItsOwnSubclass() {
		components.save(new Discipline("XX0211", "Fundamentos de Programação", 64));
		components.save(new Activity("XX0002", "Atividades Complementares", 136, ActivityType.COMPLEMENTARY));
		components.flush();
		em.clear();

		assertThat(components.findByCode("XX0211").orElseThrow()).isInstanceOf(Discipline.class);
		assertThat(components.findByCode("XX0002").orElseThrow()).isInstanceOf(Activity.class)
				.extracting(c -> ((Activity) c).getType()).isEqualTo(ActivityType.COMPLEMENTARY);
	}

	@Test
	void shouldPersistPrerequisitesPerCurriculumAndEquivalencesAsLists() {
		var programming = components.save(new Discipline("XX0211", "Programação", 64));
		var calculus = components.save(new Discipline("XX0181", "Cálculo", 64));
		var component = new Discipline("XX0300", "Com requisitos", 64);
		component.addEquivalence(1, "OLD01");
		component.addEquivalence(1, "OLD02");
		component.addEquivalence(2, "OLD03");
		components.save(component);
		var curriculum = new Institution("inst-req", "IR", "Instituição").addCourse("curso-req", "Curso", null, null)
				.addCurriculum("2024.1", LIMITS);
		var item = curriculum.include(component, Nature.MANDATORY, 2);
		item.addPrerequisite(programming);
		item.addPrerequisite(calculus);
		institutions.saveAndFlush(curriculum.getCourse().getInstitution());
		em.clear();

		var found = curricula.findByCourseInstitutionSlugAndCourseSlugAndCode("inst-req", "curso-req", "2024.1")
				.orElseThrow().getComponents().getFirst();
		assertThat(found.prerequisite().describe()).isEqualTo("XX0181 E XX0211");
		assertThat(found.getComponent().equivalence().describe()).isEqualTo("(OLD01 E OLD02) OU OLD03");
		assertThat(em.getEntityManager()
				.createNativeQuery("select count(*) from curriculum_component_prerequisite where curriculum_component_id = :id")
				.setParameter("id", found.getId())
				.getSingleResult()).isEqualTo(2L);
	}

	@Test
	void shouldUseTheDefaultIconWhenNoneIsGiven() {
		var course = new Institution("inst-icone", "II", "Outra").addCourse("outro-curso", "Direito", null, null);

		assertThat(course.getIcon()).isEqualTo(Course.DEFAULT_ICON);
	}

	@Test
	void shouldAllowTheSameCourseSlugOnlyOncePerInstitution() {
		var first = new Institution("inst-a", "A", "Instituição A");
		first.addCourse("direito", "Direito", null, null);
		var second = new Institution("inst-b", "B", "Instituição B");
		second.addCourse("direito", "Direito", null, null);
		institutions.saveAllAndFlush(List.of(first, second));

		assertThat(courses.findByInstitutionSlugAndSlug("inst-b", "direito")).isPresent();

		first.addCourse("direito", "Direito de novo", null, null);
		assertThatThrownBy(() -> institutions.saveAndFlush(first)).isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void shouldNotAllowTheSameComponentCodeTwice() {
		components.saveAndFlush(new Discipline("XX0180", "Estruturas de Dados", 64));

		assertThatThrownBy(() -> components.saveAndFlush(new Discipline("XX0180", "Outra", 64)))
				.isInstanceOf(DataIntegrityViolationException.class);
	}
}
