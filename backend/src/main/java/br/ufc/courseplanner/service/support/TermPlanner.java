package br.ufc.courseplanner.service.support;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import br.ufc.courseplanner.model.CurriculumComponent;
import br.ufc.courseplanner.model.support.Transcript;

// Monta o plano um semestre por vez: na ordem de prioridade, entra cada cadeira que cabe nas horas
// do semestre e cujos pré-requisitos foram cumpridos em semestres anteriores. Optativas só até
// completar as horas que faltam. As opções limitam as cadeiras por semestre e tiram as adiadas.
public class TermPlanner {
	private final List<CurriculumComponent> pending;
	private final PlanOptions options;
	private int missingElectiveHours;
	private int term;
	private Transcript planned;

	public TermPlanner(List<CurriculumComponent> pending, Transcript transcript, PlanOptions options,
			int missingElectiveHours) {
		this.pending = new ArrayList<>(pending);
		this.planned = transcript;
		this.options = options;
		this.missingElectiveHours = missingElectiveHours;
	}

	// vazia quando nada mais pode ser cursado
	public List<CurriculumComponent> nextTerm() {
		var chosen = new ArrayList<CurriculumComponent>();
		int load = 0;
		term++;
		for (Iterator<CurriculumComponent> it = pending.iterator(); it.hasNext();) {
			var item = it.next();
			if (!fits(item, load, chosen.size())) {
				continue;
			}
			chosen.add(item);
			load += hours(item);
			if (!item.isMandatory()) {
				missingElectiveHours -= hours(item);
			}
			it.remove();
		}
		planned = planned.withPassed(chosen.stream().map(item -> item.getComponent().getCode()).toList());
		return chosen;
	}

	private boolean fits(CurriculumComponent item, int load, int count) {
		boolean electiveNotNeeded = !item.isMandatory() && missingElectiveHours <= 0;
		var limit = options.maxComponentsPerTerm();
		return !electiveNotNeeded
				&& load + hours(item) <= options.maxHoursPerTerm()
				&& (limit == null || count < limit)
				&& !options.isDeferred(item.getComponent().getCode(), term)
				&& item.prerequisite().isSatisfiedBy(planned);
	}

	private static int hours(CurriculumComponent item) {
		return item.getComponent().getWorkloadHours();
	}

	public List<CurriculumComponent> remaining() {
		return Collections.unmodifiableList(pending);
	}

	public int missingElectiveHours() {
		return Math.max(0, missingElectiveHours);
	}
}
