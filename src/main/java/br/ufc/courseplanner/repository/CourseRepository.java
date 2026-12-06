package br.ufc.courseplanner.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.ufc.courseplanner.model.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {
	Optional<Course> findByCampusInstitutionSlugAndCampusSlugAndSlug(String institutionSlug, String campusSlug,
			String slug);

	List<Course> findAllByOrderByCampusInstitutionAcronymAscCampusNameAscNameAsc();
}
