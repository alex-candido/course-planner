package br.ufc.courseplanner.dto;

import java.util.List;

// Os cursos de um campus na página da instituição. moreHref é nulo quando o grupo já mostra todos.
public record CampusCourses(String name, String place, String countLabel, List<CourseRow> courses,
		String moreLabel, String moreHref) {
}
