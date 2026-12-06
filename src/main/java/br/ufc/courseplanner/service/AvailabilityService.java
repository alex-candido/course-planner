package br.ufc.courseplanner.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import br.ufc.courseplanner.dto.AvailabilityReport;
import br.ufc.courseplanner.dto.ComponentView;
import br.ufc.courseplanner.model.Curriculum;
import br.ufc.courseplanner.model.Track;
import br.ufc.courseplanner.model.support.Transcript;
import br.ufc.courseplanner.service.support.ComponentNames;
import br.ufc.courseplanner.service.support.StudyPriority;

// O que o aluno pode cursar agora e, para o resto, o que falta cursar antes.
@Service
public class AvailabilityService {
	public AvailabilityReport check(Curriculum curriculum, Transcript transcript, Optional<Track> track) {
		var priority = new StudyPriority(track);
		var names = ComponentNames.of(curriculum);
		List<ComponentView> available = new ArrayList<>();
		List<ComponentView> blocked = new ArrayList<>();

		for (var item : curriculum.pendingFor(transcript).stream().sorted(priority).toList()) {
			var missing = names.namesOf(item.getComponent().prerequisite().missingFor(transcript));
			var view = ComponentView.of(item, priority.inTrack(item), missing);
			(missing.isEmpty() ? available : blocked).add(view);
		}
		return new AvailabilityReport(available, blocked);
	}
}
