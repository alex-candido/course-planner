package br.ufc.courseplanner.config;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.ufc.courseplanner.config.support.CsvFile;
import br.ufc.courseplanner.model.Activity;
import br.ufc.courseplanner.model.ActivityType;
import br.ufc.courseplanner.model.Course;
import br.ufc.courseplanner.model.CurricularComponent;
import br.ufc.courseplanner.model.Curriculum;
import br.ufc.courseplanner.model.CurriculumComponent;
import br.ufc.courseplanner.model.Discipline;
import br.ufc.courseplanner.model.Institution;
import br.ufc.courseplanner.model.Nature;
import br.ufc.courseplanner.repository.CourseRepository;
import br.ufc.courseplanner.repository.CurricularComponentRepository;
import br.ufc.courseplanner.repository.InstitutionRepository;

@Component
public class CurriculumSeeder implements ApplicationRunner {
	private static final Logger log = LoggerFactory.getLogger(CurriculumSeeder.class);

	private final PlannerProperties properties;
	private final InstitutionRepository institutions;
	private final CourseRepository courses;
	private final CurricularComponentRepository components;

	public CurriculumSeeder(PlannerProperties properties, InstitutionRepository institutions,
			CourseRepository courses, CurricularComponentRepository components) {
		this.properties = properties;
		this.institutions = institutions;
		this.courses = courses;
		this.components = components;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		if (!properties.seed().enabled()) {
			return;
		}
		if (courses.count() > 0) {
			log.info("CurriculumSeeder: banco já tem cursos, nada a fazer");
			return;
		}
		Map<String, CurricularComponent> catalog = seedComponents();
		seedEquivalences(catalog);
		Map<String, Institution> institutionsBySlug = seedInstitutions();
		Map<String, Course> coursesByKey = seedCourses(institutionsBySlug);
		Map<String, Curriculum> curricula = seedCurricula(coursesByKey);
		Map<String, CurriculumComponent> items = seedCurriculumItems(curricula, catalog);
		seedPrerequisites(items, catalog);
		seedTracks(curricula, catalog);
		components.saveAll(catalog.values());
		institutions.saveAll(institutionsBySlug.values());
		log.info("CurriculumSeeder: {} cadeiras, {} instituições, {} cursos e {} estruturas curriculares carregados",
				catalog.size(), institutionsBySlug.size(), coursesByKey.size(), curricula.size());
	}

	private Map<String, CurricularComponent> seedComponents() {
		Map<String, CurricularComponent> catalog = new HashMap<>();
		for (var row : CsvFile.read("seed/components.csv")) {
			String code = row.get("code");
			int hours = Integer.parseInt(row.get("workload_hours"));
			CurricularComponent component = switch (row.get("kind")) {
				case "DISCIPLINE" -> new Discipline(code, row.get("name"), hours);
				case "ACTIVITY" -> new Activity(code, row.get("name"), hours, ActivityType.valueOf(row.get("activity_type")));
				default -> throw new IllegalStateException("components.csv: kind desconhecido em " + code);
			};
			catalog.put(code, component);
		}
		return catalog;
	}

	private void seedPrerequisites(Map<String, CurriculumComponent> items, Map<String, CurricularComponent> catalog) {
		for (var row : CsvFile.read("seed/prerequisites.csv")) {
			var item = required(items, key(row.get("institution_slug"), row.get("course_slug"), row.get("curriculum_code"),
					row.get("component_code")), "prerequisites.csv: cadeira da estrutura");
			item.addPrerequisite(required(catalog, row.get("prerequisite_code"), "prerequisites.csv: pré-requisito"));
		}
	}

	private void seedEquivalences(Map<String, CurricularComponent> catalog) {
		for (var row : CsvFile.read("seed/equivalences.csv")) {
			var component = required(catalog, row.get("component_code"), "equivalences.csv: cadeira");
			component.addEquivalence(Integer.parseInt(row.get("alternative")), row.get("code"));
		}
	}

	private Map<String, Institution> seedInstitutions() {
		Map<String, Institution> bySlug = new HashMap<>();
		for (var row : CsvFile.read("seed/institutions.csv")) {
			bySlug.put(row.get("slug"), new Institution(row.get("slug"), row.get("acronym"), row.get("name")));
		}
		return bySlug;
	}

	private Map<String, Course> seedCourses(Map<String, Institution> institutionsBySlug) {
		Map<String, Course> byKey = new HashMap<>();
		for (var row : CsvFile.read("seed/courses.csv")) {
			Institution institution = required(institutionsBySlug, row.get("institution_slug"), "courses.csv: instituição");
			String color = row.get("color");
			byKey.put(key(row.get("institution_slug"), row.get("slug")),
					institution.addCourse(row.get("slug"), row.get("name"), row.get("icon"), color.isEmpty() ? null : color));
		}
		return byKey;
	}

	private Map<String, Curriculum> seedCurricula(Map<String, Course> coursesByKey) {
		Map<String, Curriculum> curricula = new HashMap<>();
		for (var row : CsvFile.read("seed/curricula.csv")) {
			Course course = required(coursesByKey, key(row.get("institution_slug"), row.get("course_slug")),
					"curricula.csv: curso");
			var limits = new Curriculum.HourLimits(
					Integer.parseInt(row.get("total_min_hours")),
					Integer.parseInt(row.get("mandatory_hours")),
					Integer.parseInt(row.get("elective_min_hours")),
					Integer.parseInt(row.get("activity_hours")),
					Integer.parseInt(row.get("min_hours_per_term")),
					Integer.parseInt(row.get("max_hours_per_term")));
			Curriculum curriculum = course.addCurriculum(row.get("code"), limits);
			if (Boolean.parseBoolean(row.get("current"))) {
				curriculum.markAsCurrent();
			}
			curricula.put(key(row.get("institution_slug"), row.get("course_slug"), row.get("code")), curriculum);
		}
		return curricula;
	}

	private Map<String, CurriculumComponent> seedCurriculumItems(Map<String, Curriculum> curricula,
			Map<String, CurricularComponent> catalog) {
		Map<String, CurriculumComponent> items = new HashMap<>();
		for (var row : CsvFile.read("seed/curriculum-components.csv")) {
			String curriculumKey = key(row.get("institution_slug"), row.get("course_slug"), row.get("curriculum_code"));
			Curriculum curriculum = required(curricula, curriculumKey, "curriculum-components.csv: estrutura");
			CurricularComponent component = required(catalog, row.get("component_code"), "curriculum-components.csv: cadeira");
			String term = row.get("suggested_term");
			var item = curriculum.include(component, Nature.valueOf(row.get("nature")), term.isEmpty() ? null : Integer.valueOf(term));
			items.put(key(curriculumKey, component.getCode()), item);
		}
		return items;
	}

	private void seedTracks(Map<String, Curriculum> curricula, Map<String, CurricularComponent> catalog) {
		for (var row : CsvFile.read("seed/tracks.csv")) {
			Curriculum curriculum = required(curricula, key(row.get("institution_slug"), row.get("course_slug"), row.get("curriculum_code")),
					"tracks.csv: estrutura");
			var track = curriculum.addTrack(row.get("slug"), row.get("name"), row.get("description"));
			for (String code : row.get("components").split("\\s+")) {
				track.add(required(catalog, code, "tracks.csv: cadeira"));
			}
		}
	}

	private static String key(String... parts) {
		return String.join("/", parts);
	}

	private static <T> T required(Map<String, T> map, String key, String what) {
		T value = map.get(key);
		if (value == null) {
			throw new IllegalStateException(what + " \"" + key + "\" não encontrada no seed");
		}
		return value;
	}
}
