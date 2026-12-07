package br.ufc.courseplanner.service;

import static br.ufc.courseplanner.service.support.Text.value;

import java.time.Clock;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ufc.courseplanner.dto.ComponentView;
import br.ufc.courseplanner.dto.CurriculumDetail;
import br.ufc.courseplanner.dto.PlanResult;
import br.ufc.courseplanner.dto.PlanView;
import br.ufc.courseplanner.dto.PlanView.Adjustment;
import br.ufc.courseplanner.dto.PlanView.Completed;
import br.ufc.courseplanner.dto.PlanView.PlanTerm;
import br.ufc.courseplanner.dto.PlannedTerm;
import br.ufc.courseplanner.dto.TranscriptCheck;
import br.ufc.courseplanner.model.Curriculum;
import br.ufc.courseplanner.model.CurriculumComponent;
import br.ufc.courseplanner.model.Track;
import br.ufc.courseplanner.model.support.Transcript;
import br.ufc.courseplanner.repository.CurriculumRepository;
import br.ufc.courseplanner.service.support.CoherenceAlerts;
import br.ufc.courseplanner.service.support.PlanChange;
import br.ufc.courseplanner.service.support.PlanChange.Kind;
import br.ufc.courseplanner.service.support.PlanOptions;
import br.ufc.courseplanner.service.support.Semester;
import br.ufc.courseplanner.service.support.StudyPriority;

@Service
@Transactional(readOnly = true)
public class CurriculumService {
	private final CurriculumRepository curricula;
	private final ProgressService progress;
	private final AvailabilityService availability;
	private final StudyPlanService studyPlan;
	private final Clock clock;

	public CurriculumService(CurriculumRepository curricula, ProgressService progress,
			AvailabilityService availability, StudyPlanService studyPlan, Clock clock) {
		this.curricula = curricula;
		this.progress = progress;
		this.availability = availability;
		this.studyPlan = studyPlan;
		this.clock = clock;
	}

	public Optional<CurriculumDetail> detail(String slug) {
		return curricula.findByPublicSlug(slug).map(CurriculumDetail::of);
	}

	public Optional<TranscriptCheck> check(String slug, List<String> done, Map<String, Integer> hours) {
		return curricula.findByPublicSlug(slug).map(c -> check(c, done, hours));
	}

	public Optional<PlanView> plan(String slug, List<String> done, Map<String, Integer> hours, String track,
			PlanOptions options) {
		return curricula.findByPublicSlug(slug).map(c -> plan(c, done, hours, track, options));
	}

	TranscriptCheck check(Curriculum curriculum, List<String> done, Map<String, Integer> hours) {
		var informed = Transcript.of(new HashSet<>(done), hours);
		var report = progress.calculate(curriculum, curriculum.resolve(informed), Optional.empty());
		return new TranscriptCheck(report, CoherenceAlerts.of(curriculum, informed));
	}

	PlanView plan(Curriculum curriculum, List<String> done, Map<String, Integer> hours, String trackSlug,
			PlanOptions requested) {
		var track = Optional.ofNullable(trackSlug).flatMap(curriculum::findTrack);
		var limits = curriculum.getLimits();
		var options = requested.within(limits);
		var transcript = curriculum.resolve(Transcript.of(new HashSet<>(done), hours));
		var start = Semester.after(LocalDate.now(clock));

		var plan = studyPlan.plan(curriculum, transcript, track, options);
		var report = availability.check(curriculum, transcript, track);
		var scheduled = StudyPlanService.scheduledInTerms(curriculum, transcript, new StudyPriority(track));
		var terms = plan.terms().stream()
				.map(t -> new PlanTerm(t.number(), start.labelOf(t.number()), t.hours(), t.components(),
						addable(scheduled, transcript, plan.terms(), t, options)))
				.toList();
		var adjustments = Stream.concat(
				PlanChange.parseAll(Kind.SKIP, options.deferred()),
				PlanChange.parseAll(Kind.ADD, options.added()))
				.map(change -> adjustment(change, plan,
						studyPlan.plan(curriculum, transcript, track, options.without(change.raw())), start))
				.toList();
		var completed = curriculum.getComponents().stream()
				.filter(item -> item.getComponent().completedHours(transcript) > 0)
				.map(item -> Completed.of(item, transcript, done))
				.toList();

		return new PlanView(progress.calculate(curriculum, transcript, track), track.map(Track::getSlug).orElse(null),
				options.maxHoursPerTerm(), options.maxComponentsPerTerm(),
				sorted(options.deferred()), sorted(options.added()),
				limits.minHoursPerTerm(), limits.maxHoursPerTerm(),
				terms, plan.alongTheWay(), plan.unplanned(), plan.missingElectiveHours(),
				report.available(), report.blocked(), completed, adjustments,
				graduation(start, plan));
	}

	private static List<String> addable(List<CurriculumComponent> scheduled, Transcript transcript,
			List<PlannedTerm> terms, PlannedTerm term, PlanOptions options) {
		var before = transcript.withPassed(codesUntil(terms, term.number() - 1));
		var upToHere = codesUntil(terms, term.number());
		return scheduled.stream()
				.filter(item -> item.prerequisite().isSatisfiedBy(before))
				.map(CurriculumComponent::getComponent)
				.filter(c -> !upToHere.contains(c.getCode()))
				.filter(c -> !options.isDeferred(c.getCode(), term.number()))
				.filter(c -> term.hours() + c.getWorkloadHours() <= options.maxHoursWithAdded())
				.map(c -> c.getCode())
				.toList();
	}

	private static Adjustment adjustment(PlanChange change, PlanResult plan, PlanResult without, Semester start) {
		var now = positions(plan);
		var before = positions(without);
		var applied = change.kind() == Kind.ADD ? now : before;
		var moved = Stream.concat(now.keySet().stream(), before.keySet().stream())
				.filter(code -> !code.equals(change.code()) && !Objects.equals(now.get(code), before.get(code)))
				.distinct().sorted().toList();
		return new Adjustment(value(change.kind()), change.code(), change.term(), start.labelOf(change.term()),
				Objects.equals(applied.get(change.code()), change.term()), moved, graduation(start, without));
	}

	private static String graduation(Semester start, PlanResult plan) {
		return plan.terms().isEmpty() ? null : start.labelOf(plan.terms().size());
	}

	private static Map<String, Integer> positions(PlanResult plan) {
		var positions = new HashMap<String, Integer>();
		plan.terms().forEach(t -> t.components().forEach(c -> positions.put(c.code(), t.number())));
		return positions;
	}

	private static List<String> codesUntil(List<PlannedTerm> terms, int last) {
		return terms.stream().filter(t -> t.number() <= last)
				.flatMap(t -> t.components().stream()).map(ComponentView::code).toList();
	}

	private static List<String> sorted(Set<String> values) {
		return values.stream().sorted().toList();
	}
}
