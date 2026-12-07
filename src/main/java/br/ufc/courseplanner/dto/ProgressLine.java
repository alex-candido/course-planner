package br.ufc.courseplanner.dto;

// Uma barra de progresso já calculada: rótulo, "1.024 de 3.600 h" e o percentual (0 a 100).
public record ProgressLine(String label, String hoursLabel, int percent) {
}
