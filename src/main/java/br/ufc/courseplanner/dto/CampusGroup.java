package br.ufc.courseplanner.dto;

import java.util.List;

// Cursos de um campus de uma instituição (ex.: UFC · Campus do Pici · Fortaleza/CE).
public record CampusGroup(String slug, String name, String city, String state, List<CourseOption> courses) {

	public String location() {
		return city + "/" + state;
	}
}
