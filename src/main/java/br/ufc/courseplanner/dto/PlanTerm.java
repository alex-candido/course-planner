package br.ufc.courseplanner.dto;

import java.util.List;

// Um semestre do plano: "3º semestre · 2027.2", a carga e as cadeiras.
public record PlanTerm(String title, String loadLabel, List<PlanItem> items) {
}
