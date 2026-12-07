package br.ufc.courseplanner.dto;

// Aviso da etapa 2. target: código da cadeira ou "term-N" (a tela leva até ela). Avisa, não bloqueia.
public record CoherenceAlert(String kind, String target, String message) {
}
