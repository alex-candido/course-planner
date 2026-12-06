package br.ufc.courseplanner.dto;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import br.ufc.courseplanner.model.Activity;
import br.ufc.courseplanner.model.Curriculum;
import br.ufc.courseplanner.model.CurriculumComponent;
import br.ufc.courseplanner.model.support.Transcript;

// A tela "marcar o que cursei": a matriz por semestre, as optativas e as atividades, com o que o aluno já
// marcou (vindo da URL) para a tela abrir preenchida.
public record CurriculumPage(
		CourseInfo course,
		String curriculumCode,
		String path,
		List<Term> terms,
		List<Item> electives,
		List<Item> activities,
		List<Simulation.TrackOption> tracks,
		String selectedTrack,
		List<Integer> hourOptions,
		int selectedMaxHours) {

	public record Term(int number, List<Item> items) {
	}

	public record Item(String code, String name, int workloadHours, String kind, boolean done, int informedHours) {
	}

	public static CurriculumPage of(Curriculum curriculum, String path, Transcript informed, String track, int maxHours) {
		var disciplines = curriculum.getComponents().stream()
				.filter(item -> !(item.getComponent() instanceof Activity))
				.sorted(Comparator.comparing(item -> item.getComponent().getName()))
				.toList();
		Map<Integer, List<Item>> byTerm = disciplines.stream()
				.filter(item -> item.isMandatory() && item.getSuggestedTerm() != null)
				.collect(Collectors.groupingBy(CurriculumComponent::getSuggestedTerm, TreeMap::new,
						Collectors.mapping(item -> item(item, informed), Collectors.toList())));
		var limits = curriculum.getLimits();
		return new CurriculumPage(CourseInfo.of(curriculum), curriculum.getCode(), path,
				byTerm.entrySet().stream().map(e -> new Term(e.getKey(), e.getValue())).toList(),
				disciplines.stream().filter(item -> !item.isMandatory()).map(item -> item(item, informed)).toList(),
				curriculum.getComponents().stream().filter(item -> item.getComponent() instanceof Activity)
						.map(item -> item(item, informed)).toList(),
				curriculum.getTracks().stream()
						.map(t -> new Simulation.TrackOption(t.getSlug(), t.getName(), t.getDescription())).toList(),
				track,
				hourOptions(limits.minHoursPerTerm(), limits.maxHoursPerTerm()),
				maxHours);
	}

	private static Item item(CurriculumComponent item, Transcript informed) {
		var component = item.getComponent();
		return new Item(component.getCode(), component.getName(), component.getWorkloadHours(), component.kindLabel(),
				informed.hasPassed(component.getCode()), informed.hoursOf(component.getCode()));
	}

	// de 64 em 64 horas, entre o mínimo e o máximo da matriz; o mínimo sempre entra, mesmo fora do passo
	private static List<Integer> hourOptions(int min, int max) {
		var options = new ArrayList<Integer>();
		for (int hours = max; hours > min; hours -= 64) {
			options.add(hours);
		}
		options.add(min);
		return options;
	}
}
