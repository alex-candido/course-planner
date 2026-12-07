package br.ufc.courseplanner.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.ufc.courseplanner.model.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {
}
