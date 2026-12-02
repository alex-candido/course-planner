package br.ufc.courseplanner.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.ufc.courseplanner.model.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {
	Optional<Course> findByInstitutionSlugAndSlug(String institutionSlug, String slug);

	List<Course> findAllByOrderByInstitutionAcronymAscNameAsc();
}
