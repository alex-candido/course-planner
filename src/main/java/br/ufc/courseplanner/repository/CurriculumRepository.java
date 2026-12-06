package br.ufc.courseplanner.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.ufc.courseplanner.model.Curriculum;

public interface CurriculumRepository extends JpaRepository<Curriculum, Long> {
	Optional<Curriculum> findByCourseCampusInstitutionSlugAndCourseCampusSlugAndCourseSlugAndCode(
			String institutionSlug, String campusSlug, String courseSlug, String code);
}
