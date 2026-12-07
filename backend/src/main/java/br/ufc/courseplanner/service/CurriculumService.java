package br.ufc.courseplanner.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeSet;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ufc.courseplanner.dto.CoherenceAlert;
import br.ufc.courseplanner.dto.ComponentView;
import br.ufc.courseplanner.dto.CurriculumDetail;
import br.ufc.courseplanner.dto.PlanResult;
import br.ufc.courseplanner.dto.PlanView;
import br.ufc.courseplanner.dto.PlannedTerm;
import br.ufc.courseplanner.dto.TranscriptCheck;
import br.ufc.courseplanner.model.Activity;
import br.ufc.courseplanner.model.Curriculum;
import br.ufc.courseplanner.model.CurriculumComponent;
import br.ufc.courseplanner.model.Track;
import br.ufc.courseplanner.model.support.Transcript;
import br.ufc.courseplanner.repository.CurriculumRepository;
import br.ufc.courseplanner.service.support.ComponentNames;
import br.ufc.courseplanner.service.support.PlanOptions;
import br.ufc.courseplanner.service.support.StudyPriority;

// Uma estrutura curricular: a matriz (etapa 2), a conferência do que o aluno marcou e o plano (etapa 3).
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
		return curricula.findByPublicSlug(slug).map(this::detail);
	}

	public Optional<TranscriptCheck> check(String slug, List<String> done, Map<String, Integer> hours) {
		return curricula.findByPublicSlug(slug).map(c -> check(c, done, hours));
	}

	public Optional<PlanView> plan(String slug, List<String> done, Map<String, Integer> hours, String track,
			PlanOptions options) {
		return curricula.findByPublicSlug(slug).map(c -> plan(c, done, hours, track, options));
	}

	CurriculumDetail detail(Curriculum curriculum) {
		return CurriculumDetail.of(curriculum);
	}

	TranscriptCheck check(Curriculum curriculum, List<String> done, Map<String, Integer> hours) {
		var informed = Transcript.of(new HashSet<>(done), hours);
		return new TranscriptCheck(progress.calculate(curriculum, curriculum.resolve(informed), Optional.empty()),
				alerts(curriculum, informed));
	}

	PlanView plan(Curriculum curriculum, List<String> done, Map<String, Integer> hours, String trackSlug,
			PlanOptions requested) {
		Optional<Track> track = trackSlug == null ? Optional.empty() : curriculum.findTrack(trackSlug);
		var limits = curriculum.getLimits();
		int maxHours = requested.maxHoursPerTerm() <= 0 ? limits.maxHoursPerTerm()
				: Math.clamp(requested.maxHoursPerTerm(), limits.minHoursPerTerm(), limits.maxHoursPerTerm());
		Integer maxComponents = requested.maxComponentsPerTerm() == null || requested.maxComponentsPerTerm() < 1
				? null : requested.maxComponentsPerTerm();
		var options = new PlanOptions(maxHours, maxComponents, requested.deferred(), requested.added(),
				limits.maxHoursPerTerm());
		var transcript = curriculum.resolve(Transcript.of(new HashSet<>(done), hours));

		var plan = studyPlan.plan(curriculum, transcript, track, options);
		var report = availability.check(curriculum, transcript, track);
		int[] start = startTerm();
		var scheduled = curriculum.pendingFor(transcript).stream()
				.filter(item -> item.getComponent().isScheduledInTerms()).sorted(new StudyPriority(track)).toList();
		var terms = plan.terms().stream().map(t -> new PlanView.PlanTerm(t.number(), termLabel(start, t.number() - 1),
				t.hours(), t.components(), addable(scheduled, transcript, plan.terms(), t, options, limits.maxHoursPerTerm())))
				.toList();
		var adjustments = new ArrayList<PlanView.Adjustment>();
		new TreeSet<>(options.deferred()).forEach(skip -> adjustment(curriculum, transcript, track, options, plan, "skip",
				skip, start).ifPresent(adjustments::add));
		new TreeSet<>(options.added()).forEach(add -> adjustment(curriculum, transcript, track, options, plan, "add",
				add, start).ifPresent(adjustments::add));
		return new PlanView(progress.calculate(curriculum, transcript, track), track.map(Track::getSlug).orElse(null),
				maxHours, maxComponents, new TreeSet<>(options.deferred()).stream().toList(),
				new TreeSet<>(options.added()).stream().toList(),
				limits.minHoursPerTerm(), limits.maxHoursPerTerm(), terms, plan.alongTheWay(), plan.unplanned(),
				plan.missingElectiveHours(), report.available(), report.blocked(), completed(curriculum, done, transcript),
				adjustments, terms.isEmpty() ? null : terms.getLast().label());
	}

	// o que pode entrar no semestre: ainda não está nele nem antes, pré-requisitos cumpridos antes dele, cabe no máximo
	private static List<String> addable(List<CurriculumComponent> scheduled, Transcript transcript,
			List<PlannedTerm> terms, PlannedTerm term, PlanOptions options, int maxHours) {
		var before = transcript.withPassed(codes(terms.stream().filter(t -> t.number() < term.number())));
		var upToHere = codes(terms.stream().filter(t -> t.number() <= term.number()));
		return scheduled.stream()
				.filter(item -> !upToHere.contains(item.getComponent().getCode()))
				.filter(item -> !options.isDeferred(item.getComponent().getCode(), term.number()))
				.filter(item -> term.hours() + item.getComponent().getWorkloadHours() <= maxHours)
				.filter(item -> item.prerequisite().isSatisfiedBy(before))
				.map(item -> item.getComponent().getCode())
				.toList();
	}

	// o efeito de um ajuste: o plano refeito sem ele, comparado com o atual
	private Optional<PlanView.Adjustment> adjustment(Curriculum curriculum, Transcript transcript, Optional<Track> track,
			PlanOptions options, PlanResult plan, String kind, String value, int[] start) {
		int at = value.lastIndexOf('-');
		if (at < 1 || !value.substring(at + 1).matches("\\d{1,2}")) {
			return Optional.empty();
		}
		String code = value.substring(0, at);
		int term = Integer.parseInt(value.substring(at + 1));
		var without = studyPlan.plan(curriculum, transcript, track, options.without(value));
		var now = positions(plan);
		var before = positions(without);
		boolean applied = kind.equals("add") ? Integer.valueOf(term).equals(now.get(code))
				: Integer.valueOf(term).equals(before.get(code));
		var moved = new TreeSet<>(now.keySet());
		moved.addAll(before.keySet());
		moved.remove(code);
		moved.removeIf(c -> Objects.equals(now.get(c), before.get(c)));
		return Optional.of(new PlanView.Adjustment(kind, code, term, termLabel(start, term - 1), applied,
				List.copyOf(moved), without.terms().isEmpty() ? null : termLabel(start, without.terms().size() - 1)));
	}

	private static Map<String, Integer> positions(PlanResult plan) {
		var positions = new HashMap<String, Integer>();
		plan.terms().forEach(t -> t.components().forEach(c -> positions.put(c.code(), t.number())));
		return positions;
	}

	private static List<String> codes(Stream<PlannedTerm> terms) {
		return terms.flatMap(t -> t.components().stream()).map(ComponentView::code).toList();
	}

	private static List<PlanView.Completed> completed(Curriculum curriculum, List<String> done, Transcript transcript) {
		return curriculum.getComponents().stream()
				.filter(item -> item.getComponent().completedHours(transcript) > 0)
				.map(item -> {
					var component = item.getComponent();
					boolean byEquivalence = !(component instanceof Activity) && !done.contains(component.getCode());
					return new PlanView.Completed(component.getCode(), component.getName(), component.getWorkloadHours(),
							component.completedHours(transcript), component.kindLabel(), item.getNature().getLabel(),
							item.isMandatory(), item.getSuggestedTerm(), byEquivalence);
				}).toList();
	}

	// avisam, não bloqueiam: pode haver equivalência ou dispensa
	private static List<CoherenceAlert> alerts(Curriculum curriculum, Transcript informed) {
		var names = ComponentNames.of(curriculum);
		List<CoherenceAlert> alerts = new ArrayList<>();
		for (var item : curriculum.getComponents()) {
			var c = item.getComponent();
			if (informed.hasPassed(c.getCode())) {
				for (String missing : names.namesOf(item.prerequisite().missingFor(informed))) {
					alerts.add(new CoherenceAlert("prerequisite", c.getCode(),
							"Você marcou " + c.getName() + " sem " + missing + ", que é pré-requisito."));
				}
			}
			int informedHours = informed.hoursOf(c.getCode());
			if (c instanceof Activity && informedHours > c.getWorkloadHours()) {
				alerts.add(new CoherenceAlert("activity-hours", c.getCode(), c.getName() + ": " + informedHours
						+ " h informadas, mas o curso exige " + c.getWorkloadHours() + " h."));
			}
		}
		skippedTerms(curriculum, informed).ifPresent(alerts::add);
		return alerts;
	}

	// marcou cadeiras de um semestre e nenhuma de um anterior (aviso leve)
	private static Optional<CoherenceAlert> skippedTerms(Curriculum curriculum, Transcript informed) {
		var byTerm = new TreeSet<Integer>();
		var marked = new TreeSet<Integer>();
		for (var item : curriculum.getComponents()) {
			if (!item.isMandatory() || item.getComponent() instanceof Activity || item.getSuggestedTerm() == null) {
				continue;
			}
			byTerm.add(item.getSuggestedTerm());
			if (informed.hasPassed(item.getComponent().getCode())) {
				marked.add(item.getSuggestedTerm());
			}
		}
		if (marked.isEmpty()) {
			return Optional.empty();
		}
		var skipped = byTerm.headSet(marked.last()).stream().filter(t -> !marked.contains(t)).toList();
		if (skipped.isEmpty()) {
			return Optional.empty();
		}
		List<String> numbers = skipped.stream().map(t -> t + "º").toList();
		String list = numbers.size() == 1 ? numbers.getFirst()
				: String.join(", ", numbers.subList(0, numbers.size() - 1)) + " e do " + numbers.getLast();
		return Optional.of(new CoherenceAlert("skipped-term", "term-" + skipped.getFirst(),
				"Você marcou cadeiras do " + marked.last() + "º semestre, mas nenhuma do " + list + "."));
	}

	// primeiro semestre do plano: o próximo semestre letivo (dezembro de 2026 → 2027.1)
	private int[] startTerm() {
		LocalDate today = LocalDate.now(clock);
		return today.getMonthValue() <= 6 ? new int[] { today.getYear(), 2 } : new int[] { today.getYear() + 1, 1 };
	}

	private static String termLabel(int[] start, int offset) {
		int index = (start[1] - 1) + offset;
		return (start[0] + index / 2) + "." + (index % 2 + 1);
	}

}
