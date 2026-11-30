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
import br.ufc.courseplanner.model.Discipline;
import br.ufc.courseplanner.model.Nature;
import br.ufc.courseplanner.model.support.requirement.Requirement;
import br.ufc.courseplanner.repository.CourseRepository;
import br.ufc.courseplanner.repository.CurricularComponentRepository;

/**
 * Carrega as matrizes curriculares de exemplo (src/main/resources/seed/*.csv) na subida, quando
 * SEED_ENABLED=true e o banco ainda não tem cursos. A ordem segue o modelo: primeiro as cadeiras
 * (catálogo independente), depois os cursos com as suas estruturas, itens da matriz e trilhas.
 */
@Component
public class CurriculumSeeder implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(CurriculumSeeder.class);

	private final PlannerProperties properties;
	private final CourseRepository courses;
	private final CurricularComponentRepository components;

	public CurriculumSeeder(PlannerProperties properties, CourseRepository courses,
			CurricularComponentRepository components) {
		this.properties = properties;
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
		Map<String, Course> coursesBySlug = seedCourses();
		Map<String, Curriculum> curricula = seedCurricula(coursesBySlug);
		seedCurriculumItems(curricula, catalog);
		seedTracks(curricula, catalog);
		courses.saveAll(coursesBySlug.values());
		log.info("CurriculumSeeder: {} cadeiras, {} cursos e {} estruturas curriculares carregados",
				catalog.size(), coursesBySlug.size(), curricula.size());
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
			// Falha cedo se a expressão estiver malformada
			Requirement.parse(row.get("prerequisites"));
			Requirement.parse(row.get("equivalences"));
			component.setRequirements(row.get("prerequisites"), row.get("equivalences"));
			catalog.put(code, components.save(component));
		}
		return catalog;
	}

	private Map<String, Course> seedCourses() {
		Map<String, Course> bySlug = new HashMap<>();
		for (var row : CsvFile.read("seed/courses.csv")) {
			String color = row.get("color");
			bySlug.put(row.get("slug"), new Course(row.get("slug"), row.get("name"), row.get("icon"),
					color.isEmpty() ? null : color));
		}
		return bySlug;
	}

	private Map<String, Curriculum> seedCurricula(Map<String, Course> coursesBySlug) {
		Map<String, Curriculum> curricula = new HashMap<>();
		for (var row : CsvFile.read("seed/curricula.csv")) {
			Course course = required(coursesBySlug, row.get("course_slug"), "curricula.csv: curso");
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
			curricula.put(key(row.get("course_slug"), row.get("code")), curriculum);
		}
		return curricula;
	}

	private void seedCurriculumItems(Map<String, Curriculum> curricula, Map<String, CurricularComponent> catalog) {
		for (var row : CsvFile.read("seed/curriculum-components.csv")) {
			Curriculum curriculum = required(curricula, key(row.get("course_slug"), row.get("curriculum_code")),
					"curriculum-components.csv: estrutura");
			CurricularComponent component = required(catalog, row.get("component_code"), "curriculum-components.csv: cadeira");
			String term = row.get("suggested_term");
			curriculum.include(component, Nature.valueOf(row.get("nature")), term.isEmpty() ? null : Integer.valueOf(term));
		}
	}

	private void seedTracks(Map<String, Curriculum> curricula, Map<String, CurricularComponent> catalog) {
		for (var row : CsvFile.read("seed/tracks.csv")) {
			Curriculum curriculum = required(curricula, key(row.get("course_slug"), row.get("curriculum_code")),
					"tracks.csv: estrutura");
			var track = curriculum.addTrack(row.get("slug"), row.get("name"), row.get("description"));
			for (String code : row.get("components").split("\\s+")) {
				track.add(required(catalog, code, "tracks.csv: cadeira"));
			}
		}
	}

	private static String key(String courseSlug, String curriculumCode) {
		return courseSlug + "/" + curriculumCode;
	}

	private static <T> T required(Map<String, T> map, String key, String what) {
		T value = map.get(key);
		if (value == null) {
			throw new IllegalStateException(what + " \"" + key + "\" não encontrada no seed");
		}
		return value;
	}
}
