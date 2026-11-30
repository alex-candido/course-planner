package br.ufc.courseplanner.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import br.ufc.courseplanner.dto.AvailabilityReport;
import br.ufc.courseplanner.dto.ComponentView;
import br.ufc.courseplanner.model.CurricularComponent;
import br.ufc.courseplanner.model.Curriculum;
import br.ufc.courseplanner.model.CurriculumComponent;
import br.ufc.courseplanner.model.Track;
import br.ufc.courseplanner.model.support.Transcript;

@Service
public class AvailabilityService {
	static Comparator<CurriculumComponent> priority(Optional<Track> track) {
		return Comparator
				.comparing((CurriculumComponent item) -> !item.isMandatory())
				.thenComparing(item -> item.getSuggestedTerm() == null ? Integer.MAX_VALUE : item.getSuggestedTerm())
				.thenComparing(item -> !inTrack(track, item))
				.thenComparing(item -> item.getComponent().getName());
	}

	static boolean inTrack(Optional<Track> track, CurriculumComponent item) {
		return track.map(t -> t.contains(item.getComponent())).orElse(false);
	}

	public AvailabilityReport check(Curriculum curriculum, Transcript transcript, Optional<Track> track) {
		Map<String, String> names = curriculum.getComponents().stream()
				.map(CurriculumComponent::getComponent)
				.collect(Collectors.toMap(CurricularComponent::getCode, CurricularComponent::getName));

		List<ComponentView> available = new ArrayList<>();
		List<ComponentView> blocked = new ArrayList<>();
		curriculum.getComponents().stream()
				.filter(item -> !item.getComponent().isCompletedBy(transcript))
				.sorted(priority(track))
				.forEach(item -> {
					List<String> missing = item.getComponent().prerequisite().missingFor(transcript).stream()
							.map(code -> names.getOrDefault(code, code))
							.toList();
					var view = ComponentView.of(item, inTrack(track, item), missing);
					(missing.isEmpty() ? available : blocked).add(view);
				});
		return new AvailabilityReport(available, blocked);
	}
}
