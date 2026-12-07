package br.ufc.courseplanner.service.support;

import static java.util.stream.Collectors.toCollection;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.TreeSet;

import br.ufc.courseplanner.dto.CoherenceAlert;
import br.ufc.courseplanner.model.Activity;
import br.ufc.courseplanner.model.Curriculum;
import br.ufc.courseplanner.model.CurriculumComponent;
import br.ufc.courseplanner.model.support.Transcript;

public final class CoherenceAlerts {
	private CoherenceAlerts() {
	}

	public static List<CoherenceAlert> of(Curriculum curriculum, Transcript informed) {
		var names = ComponentNames.of(curriculum);
		var alerts = new ArrayList<CoherenceAlert>();
		for (var item : curriculum.getComponents()) {
			alerts.addAll(missingPrerequisites(item, informed, names));
			tooManyHours(item, informed).ifPresent(alerts::add);
		}
		skippedTerms(curriculum, informed).ifPresent(alerts::add);
		return alerts;
	}

	private static List<CoherenceAlert> missingPrerequisites(CurriculumComponent item, Transcript informed,
			ComponentNames names) {
		var c = item.getComponent();
		if (!informed.hasPassed(c.getCode())) {
			return List.of();
		}
		return names.namesOf(item.prerequisite().missingFor(informed)).stream()
				.map(missing -> new CoherenceAlert("prerequisite", c.getCode(),
						"Você marcou " + c.getName() + " sem " + missing + ", que é pré-requisito."))
				.toList();
	}

	private static Optional<CoherenceAlert> tooManyHours(CurriculumComponent item, Transcript informed) {
		var c = item.getComponent();
		int informedHours = informed.hoursOf(c.getCode());
		if (!(c instanceof Activity) || informedHours <= c.getWorkloadHours()) {
			return Optional.empty();
		}
		return Optional.of(new CoherenceAlert("activity-hours", c.getCode(),
				c.getName() + ": " + informedHours + " h informadas, mas o curso exige " + c.getWorkloadHours() + " h."));
	}

	private static Optional<CoherenceAlert> skippedTerms(Curriculum curriculum, Transcript informed) {
		var regular = curriculum.getComponents().stream()
				.filter(item -> item.isMandatory() && !(item.getComponent() instanceof Activity))
				.filter(item -> item.getSuggestedTerm() != null)
				.toList();
		var terms = regular.stream().map(CurriculumComponent::getSuggestedTerm).collect(toCollection(TreeSet::new));
		var marked = regular.stream().filter(item -> informed.hasPassed(item.getComponent().getCode()))
				.map(CurriculumComponent::getSuggestedTerm).collect(toCollection(TreeSet::new));
		if (marked.isEmpty()) {
			return Optional.empty();
		}
		var skipped = terms.headSet(marked.last()).stream().filter(t -> !marked.contains(t)).toList();
		if (skipped.isEmpty()) {
			return Optional.empty();
		}
		return Optional.of(new CoherenceAlert("skipped-term", "term-" + skipped.getFirst(),
				"Você marcou cadeiras do " + marked.last() + "º semestre, mas nenhuma do " + ordinals(skipped) + "."));
	}

	private static String ordinals(List<Integer> terms) {
		var numbers = terms.stream().map(t -> t + "º").toList();
		if (numbers.size() == 1) {
			return numbers.getFirst();
		}
		return String.join(", ", numbers.subList(0, numbers.size() - 1)) + " e do " + numbers.getLast();
	}
}
