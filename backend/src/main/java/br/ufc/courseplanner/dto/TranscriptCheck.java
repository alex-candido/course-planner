package br.ufc.courseplanner.dto;

import java.util.List;

public record TranscriptCheck(ProgressReport progress, List<CoherenceAlert> alerts) {
}
