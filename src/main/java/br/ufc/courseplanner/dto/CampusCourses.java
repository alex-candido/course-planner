package br.ufc.courseplanner.dto;

import java.util.List;

// Os cursos de um campus na página da instituição.
public record CampusCourses(String name, String place, String countLabel, List<CourseRow> courses) {
}
