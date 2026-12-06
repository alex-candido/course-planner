package br.ufc.courseplanner.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ufc.courseplanner.dto.CampusGroup;
import br.ufc.courseplanner.dto.CourseInfo;
import br.ufc.courseplanner.dto.CourseOption;
import br.ufc.courseplanner.dto.CurriculumPage;
import br.ufc.courseplanner.dto.InstitutionGroup;
import br.ufc.courseplanner.dto.Simulation;
import br.ufc.courseplanner.model.Curriculum;
import br.ufc.courseplanner.model.Track;
import br.ufc.courseplanner.model.support.Transcript;
import br.ufc.courseplanner.repository.CourseRepository;
import br.ufc.courseplanner.repository.CurriculumRepository;

@Service
@Transactional(readOnly = true)
public class CurriculumService {
	private final CourseRepository courses;
	private final CurriculumRepository curricula;
	private final ProgressService progress;
	private final AvailabilityService availability;
	private final StudyPlanService studyPlan;

	public CurriculumService(CourseRepository courses, CurriculumRepository curricula, ProgressService progress,
			AvailabilityService availability, StudyPlanService studyPlan) {
		this.courses = courses;
		this.curricula = curricula;
		this.progress = progress;
		this.availability = availability;
		this.studyPlan = studyPlan;
	}

	public List<CourseOption> listCourses() {
		return courses.findAllByOrderByCampusInstitutionAcronymAscCampusNameAscNameAsc().stream()
				.map(CourseOption::of).toList();
	}

	// tela inicial: instituição → campus → cursos, na ordem da listagem
	public List<InstitutionGroup> groupedCourses() {
		var byInstitution = new LinkedHashMap<String, List<CourseOption>>();
		for (var course : listCourses()) {
			byInstitution.computeIfAbsent(course.institutionSlug(), key -> new ArrayList<>()).add(course);
		}
		return byInstitution.values().stream().map(courses -> {
			var first = courses.getFirst();
			var byCampus = new LinkedHashMap<String, List<CourseOption>>();
			for (var course : courses) {
				byCampus.computeIfAbsent(course.campusSlug(), key -> new ArrayList<>()).add(course);
			}
			var campuses = byCampus.values().stream().map(campusCourses -> {
				var campus = campusCourses.getFirst();
				return new CampusGroup(campus.campusSlug(), campus.campusName(), campus.campusCity(),
						campus.campusState(), List.copyOf(campusCourses));
			}).toList();
			return new InstitutionGroup(first.institutionSlug(), first.institutionAcronym(), first.institutionName(),
					campuses);
		}).toList();
	}

	public Optional<CurriculumPage> page(String institutionSlug, String campusSlug, String courseSlug,
			String curriculumCode, Transcript informed, String trackSlug, Integer maxHoursPerTerm) {
		return find(institutionSlug, campusSlug, courseSlug, curriculumCode).map(curriculum -> CurriculumPage.of(
				curriculum, "/" + institutionSlug + "/" + campusSlug + "/" + courseSlug + "/" + curriculumCode,
				informed, trackSlug, maxHoursFor(curriculum, maxHoursPerTerm)));
	}

	public Optional<Curriculum> find(String institutionSlug, String campusSlug, String courseSlug, String curriculumCode) {
		return curricula.findByCourseCampusInstitutionSlugAndCourseCampusSlugAndCourseSlugAndCode(institutionSlug,
				campusSlug, courseSlug, curriculumCode);
	}

	public Optional<Simulation> simulate(String institutionSlug, String campusSlug, String courseSlug,
			String curriculumCode, Transcript informed, String trackSlug, Integer maxHoursPerTerm) {
		return find(institutionSlug, campusSlug, courseSlug, curriculumCode).map(curriculum -> {
			Optional<Track> track = trackSlug == null ? Optional.empty() : curriculum.findTrack(trackSlug);
			Transcript transcript = curriculum.resolve(informed);
			return new Simulation(CourseInfo.of(curriculum), curriculum.getCode(), trackOptions(curriculum),
					track.map(Track::getSlug).orElse(null),
					progress.calculate(curriculum, transcript, track),
					availability.check(curriculum, transcript, track),
					studyPlan.plan(curriculum, transcript, track, maxHoursFor(curriculum, maxHoursPerTerm)));
		});
	}

	// o pedido do aluno, dentro dos limites da matriz; sem pedido, o máximo
	private static int maxHoursFor(Curriculum curriculum, Integer requested) {
		var limits = curriculum.getLimits();
		return requested == null ? limits.maxHoursPerTerm()
				: Math.clamp(requested, limits.minHoursPerTerm(), limits.maxHoursPerTerm());
	}

	private static List<Simulation.TrackOption> trackOptions(Curriculum curriculum) {
		return curriculum.getTracks().stream()
				.map(track -> new Simulation.TrackOption(track.getSlug(), track.getName(), track.getDescription()))
				.toList();
	}
}
