package br.ufc.courseplanner.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.ufc.courseplanner.model.CurricularComponent;

public interface CurricularComponentRepository extends JpaRepository<CurricularComponent, Long> {

	Optional<CurricularComponent> findByCode(String code);
}
