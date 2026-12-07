package br.ufc.courseplanner.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import br.ufc.courseplanner.dto.ComponentView;
import br.ufc.courseplanner.dto.PlanResult;
import br.ufc.courseplanner.dto.PlannedTerm;
import br.ufc.courseplanner.model.Curriculum;
import br.ufc.courseplanner.model.CurriculumComponent;
import br.ufc.courseplanner.model.Track;
import br.ufc.courseplanner.model.support.HourGroup;
import br.ufc.courseplanner.model.support.Transcript;
import br.ufc.courseplanner.service.support.PlanOptions;
import br.ufc.courseplanner.service.support.StudyPriority;
import br.ufc.courseplanner.service.support.TermPlanner;

// Plano semestre a semestre até a formatura.
@Service
public class StudyPlanService {
	static final int MAX_TERMS = 20;

	public PlanResult plan(Curriculum curriculum, Transcript transcript, Optional<Track> track, int maxHoursPerTerm) {
		return plan(curriculum, transcript, track, PlanOptions.hours(maxHoursPerTerm));
	}

	public PlanResult plan(Curriculum curriculum, Transcript transcript, Optional<Track> track, PlanOptions options) {
		var priority = new StudyPriority(track);
		var planner = new TermPlanner(scheduledInTerms(curriculum, transcript, priority), transcript,
				options, missingElectiveHours(curriculum, transcript));

		var terms = new ArrayList<PlannedTerm>();
		while (terms.size() < MAX_TERMS) {
			var chosen = planner.nextTerm();
			if (chosen.isEmpty()) {
				break;
			}
			terms.add(PlannedTerm.of(terms.size() + 1, views(chosen, priority)));
		}

		return new PlanResult(options.maxHoursPerTerm(), terms, alongTheWay(curriculum, transcript),
				unplanned(planner.remaining(), transcript), planner.missingElectiveHours());
	}

	// o que falta e entra em semestres (disciplinas, TCC, estágio), na ordem de prioridade
	private static List<CurriculumComponent> scheduledInTerms(Curriculum curriculum, Transcript transcript,
			StudyPriority priority) {
		return curriculum.pendingFor(transcript).stream()
				.filter(item -> item.getComponent().isScheduledInTerms())
				.sorted(priority)
				.toList();
	}

	// o que falta e se faz ao longo do curso (complementares, extensão)
	private static List<ComponentView> alongTheWay(Curriculum curriculum, Transcript transcript) {
		return curriculum.pendingFor(transcript).stream()
				.filter(item -> !item.getComponent().isScheduledInTerms())
				.map(item -> ComponentView.of(item, false, List.of()))
				.toList();
	}

	private static int missingElectiveHours(Curriculum curriculum, Transcript transcript) {
		int done = curriculum.getComponents().stream()
				.filter(item -> item.hourGroup() == HourGroup.ELECTIVE)
				.mapToInt(item -> item.getComponent().completedHours(transcript))
				.sum();
		return Math.max(0, curriculum.getLimits().electiveMinHours() - done);
	}

	// obrigatórias que não couberam no plano, com o que as bloqueia
	private static List<ComponentView> unplanned(List<CurriculumComponent> remaining, Transcript transcript) {
		return remaining.stream()
				.filter(CurriculumComponent::isMandatory)
				.map(item -> ComponentView.of(item, false, item.prerequisite().missingFor(transcript)))
				.toList();
	}

	private static List<ComponentView> views(List<CurriculumComponent> items, StudyPriority priority) {
		return items.stream().map(item -> ComponentView.of(item, priority.inTrack(item), List.of())).toList();
	}
}
