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

/**
 * O que o aluno pode cursar agora: as cadeiras ainda não concluídas cujos pré-requisitos estão
 * cumpridos. As bloqueadas vêm com o que falta, pelo nome da cadeira.
 */
@Service
public class AvailabilityService {

	/** Obrigatórias pelo semestre sugerido, depois as optativas da trilha, depois as demais. */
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

	/** @param transcript o histórico já resolvido pela matriz ({@link Curriculum#resolve}) */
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
					// polimorfismo: a árvore de requisitos (folha, "E", "OU") responde o que falta
					List<String> missing = item.getComponent().prerequisite().missingFor(transcript).stream()
							.map(code -> names.getOrDefault(code, code))
							.toList();
					var view = ComponentView.of(item, inTrack(track, item), missing);
					(missing.isEmpty() ? available : blocked).add(view);
				});
		return new AvailabilityReport(available, blocked);
	}
}
