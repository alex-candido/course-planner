package br.ufc.courseplanner.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ufc.courseplanner.dto.CourseOption;
import br.ufc.courseplanner.dto.Simulation;
import br.ufc.courseplanner.model.Curriculum;
import br.ufc.courseplanner.model.Track;
import br.ufc.courseplanner.model.support.Transcript;
import br.ufc.courseplanner.repository.CourseRepository;
import br.ufc.courseplanner.repository.CurriculumRepository;

/**
 * Porta de entrada da calculadora: carrega a estrutura curricular e junta progresso, cadeiras
 * disponíveis e plano numa {@link Simulation}. Tudo numa transação só de leitura, porque a matriz
 * é carregada sob demanda (lazy).
 */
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

	/** Os cursos com as suas estruturas curriculares, para a tela inicial. */
	public List<CourseOption> listCourses() {
		return courses.findAllByOrderByName().stream().map(CourseOption::of).toList();
	}

	public Optional<Curriculum> find(String courseSlug, String curriculumCode) {
		return curricula.findByCourseSlugAndCode(courseSlug, curriculumCode);
	}

	/**
	 * @param trackSlug       trilha escolhida (opcional)
	 * @param maxHoursPerTerm limite de horas por semestre do plano; nulo usa o máximo da estrutura
	 */
	public Optional<Simulation> simulate(String courseSlug, String curriculumCode, Transcript informed,
			String trackSlug, Integer maxHoursPerTerm) {
		return find(courseSlug, curriculumCode).map(curriculum -> {
			Optional<Track> track = trackSlug == null ? Optional.empty() : curriculum.findTrack(trackSlug);
			Transcript transcript = curriculum.resolve(informed);
			var limits = curriculum.getLimits();
			int maxHours = maxHoursPerTerm == null ? limits.maxHoursPerTerm()
					: Math.clamp(maxHoursPerTerm, limits.minHoursPerTerm(), limits.maxHoursPerTerm());
			var course = curriculum.getCourse();
			return new Simulation(course.getName(), course.getIcon(), course.getColor(), curriculum.getCode(),
					curriculum.getTracks().stream()
							.map(t -> new Simulation.TrackOption(t.getSlug(), t.getName(), t.getDescription()))
							.toList(),
					track.map(Track::getSlug).orElse(null),
					progress.calculate(curriculum, transcript, track),
					availability.check(curriculum, transcript, track),
					studyPlan.plan(curriculum, transcript, track, maxHours));
		});
	}
}
