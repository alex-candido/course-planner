package br.ufc.courseplanner.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.ufc.courseplanner.model.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {
	Optional<Course> findByCampusInstitutionSlugAndCampusSlugAndSlug(String institutionSlug, String campusSlug,
			String slug);

	// o endereço curto (Course.getPublicSlug) montado na consulta, sem coluna a mais
	@Query("""
			select c from Course c
			where concat(c.campus.institution.slug, '-', c.campus.slug, '-', c.slug) = :slug""")
	Optional<Course> findByPublicSlug(String slug);

	List<Course> findAllByOrderByCampusInstitutionAcronymAscCampusNameAscNameAsc();
}
