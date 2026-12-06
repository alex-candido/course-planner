package br.ufc.courseplanner.controller.support;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import br.ufc.courseplanner.model.support.Transcript;

// O histórico do aluno vem da URL: done=CB0704&done=CB0705 (cadeiras cursadas) e h.ECP0002=40 (horas de
// atividade). Nada é salvo: o link guarda tudo.
public final class TranscriptQuery {
	public static final String HOURS_PREFIX = "h.";

	private TranscriptQuery() {
	}

	public static Transcript from(List<String> done, Map<String, String> params) {
		Map<String, Integer> hours = new HashMap<>();
		params.forEach((name, value) -> {
			if (name.startsWith(HOURS_PREFIX) && value.matches("\\d{1,4}") && Integer.parseInt(value) > 0) {
				hours.put(name.substring(HOURS_PREFIX.length()), Integer.parseInt(value));
			}
		});
		return Transcript.of(done == null ? new HashSet<>() : new HashSet<>(done), hours);
	}

	public static String blankToNull(String value) {
		return value == null || value.isBlank() ? null : value;
	}
}
