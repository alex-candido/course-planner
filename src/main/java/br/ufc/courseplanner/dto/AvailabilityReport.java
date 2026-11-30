package br.ufc.courseplanner.dto;

import java.util.List;

/** O que o aluno pode cursar agora e o que ainda está bloqueado (com o que falta). */
public record AvailabilityReport(List<ComponentView> available, List<ComponentView> blocked) {
}
