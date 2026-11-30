package br.ufc.courseplanner.service;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import br.ufc.courseplanner.dto.ComponentView;
import br.ufc.courseplanner.dto.PlanResult;
import br.ufc.courseplanner.dto.PlannedTerm;
import br.ufc.courseplanner.model.Curriculum;
import br.ufc.courseplanner.model.CurriculumComponent;
import br.ufc.courseplanner.model.support.HourGroup;
import br.ufc.courseplanner.model.Track;
import br.ufc.courseplanner.model.support.Transcript;

/**
 * Monta um plano semestre a semestre até a formatura (algoritmo guloso):
 * a cada semestre, entram as cadeiras com pré-requisitos cumpridos nos semestres anteriores, na
 * ordem de prioridade (obrigatórias pelo semestre sugerido, depois optativas da trilha), até o
 * limite de horas do semestre. As optativas param quando as horas exigidas são alcançadas.
 */
@Service
public class StudyPlanService {

	/** Trava de segurança: nenhum curso passa disso (o prazo máximo costuma ser 15 semestres). */
	static final int MAX_TERMS = 20;

	/** @param transcript o histórico já resolvido pela matriz ({@link Curriculum#resolve}) */
	public PlanResult plan(Curriculum curriculum, Transcript transcript, Optional<Track> track, int maxHoursPerTerm) {
		var pending = new ArrayList<CurriculumComponent>();
		var alongTheWay = new ArrayList<ComponentView>();
		int electiveDone = 0;
		for (var item : curriculum.getComponents()) {
			var component = item.getComponent();
			if (item.hourGroup() == HourGroup.ELECTIVE) {
				electiveDone += component.completedHours(transcript);
			}
			if (component.isCompletedBy(transcript)) {
				continue;
			}
			if (!component.isScheduledInTerms()) {
				alongTheWay.add(ComponentView.of(item, false, List.of()));
			} else {
				pending.add(item);
			}
		}
		pending.sort(AvailabilityService.priority(track));
		int missingElective = Math.max(0, curriculum.getLimits().electiveMinHours() - electiveDone);

		var terms = new ArrayList<PlannedTerm>();
		Transcript planned = transcript;
		while (terms.size() < MAX_TERMS) {
			var chosen = new ArrayList<CurriculumComponent>();
			int load = 0;
			for (Iterator<CurriculumComponent> it = pending.iterator(); it.hasNext();) {
				var item = it.next();
				int hours = item.getComponent().getWorkloadHours();
				boolean elective = !item.isMandatory();
				if (elective && missingElective <= 0) continue;
				if (load + hours > maxHoursPerTerm) continue;
				// os pré-requisitos têm de estar cumpridos em semestres ANTERIORES
				if (!item.getComponent().prerequisite().isSatisfiedBy(planned)) continue;
				chosen.add(item);
				load += hours;
				if (elective) missingElective -= hours;
				it.remove();
			}
			if (chosen.isEmpty()) {
				break;
			}
			terms.add(new PlannedTerm(terms.size() + 1, chosen.stream()
					.map(item -> ComponentView.of(item, AvailabilityService.inTrack(track, item), List.of()))
					.toList()));
			planned = planned.withPassed(chosen.stream().map(item -> item.getComponent().getCode()).toList());
		}

		var unplanned = pending.stream()
				.filter(CurriculumComponent::isMandatory)
				.map(item -> ComponentView.of(item, false,
						item.getComponent().prerequisite().missingFor(transcript)))
				.toList();
		return new PlanResult(maxHoursPerTerm, terms, alongTheWay, unplanned, Math.max(0, missingElective));
	}
}
