package br.ufc.courseplanner.dto;

public record TrackProgress(String slug, String name, int completed, int total) {
}
