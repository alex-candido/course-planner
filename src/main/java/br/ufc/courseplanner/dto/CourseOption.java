package br.ufc.courseplanner.dto;

import java.util.List;

import br.ufc.courseplanner.model.Course;
import br.ufc.courseplanner.model.Curriculum;

public record CourseOption(String slug, String name, String icon, String color, List<String> curricula,
		String currentCurriculum) {
	public static CourseOption of(Course course) {
		return new CourseOption(course.getSlug(), course.getName(), course.getIcon(), course.getColor(),
				course.getCurricula().stream().map(Curriculum::getCode).toList(),
				course.currentCurriculum().map(Curriculum::getCode).orElse(null));
	}
}
