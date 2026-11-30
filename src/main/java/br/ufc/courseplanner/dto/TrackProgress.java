package br.ufc.courseplanner.dto;

/** Quantas cadeiras da trilha escolhida já foram concluídas. */
public record TrackProgress(String slug, String name, int completed, int total) {
}
