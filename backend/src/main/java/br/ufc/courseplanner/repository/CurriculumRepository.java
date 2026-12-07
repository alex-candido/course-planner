package br.ufc.courseplanner.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.ufc.courseplanner.model.Curriculum;

public interface CurriculumRepository extends JpaRepository<Curriculum, Long> {
	Optional<Curriculum> findByCourseCampusInstitutionSlugAndCourseCampusSlugAndCourseSlugAndCode(
			String institutionSlug, String campusSlug, String courseSlug, String code);

	// o endereço curto (Curriculum.getPublicSlug) montado na consulta, sem coluna a mais
	@Query("""
			select c from Curriculum c
			where concat(c.course.campus.institution.slug, '-', c.course.campus.slug, '-', c.course.slug, '-',
				replace(c.code, '.', '-')) = :slug""")
	Optional<Curriculum> findByPublicSlug(String slug);
}
