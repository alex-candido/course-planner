package br.ufc.courseplanner.dto;

import java.util.List;

// Painel da etapa 2: progresso e avisos de coerência do que o aluno marcou.
public record TranscriptCheck(ProgressReport progress, List<CoherenceAlert> alerts) {
}
