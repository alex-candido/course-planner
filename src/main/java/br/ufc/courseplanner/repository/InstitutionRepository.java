package br.ufc.courseplanner.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.ufc.courseplanner.model.Institution;

public interface InstitutionRepository extends JpaRepository<Institution, Long> {
	Optional<Institution> findBySlug(String slug);
}
