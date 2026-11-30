package br.ufc.courseplanner.dto;

import java.util.List;

public record AvailabilityReport(List<ComponentView> available, List<ComponentView> blocked) {
}
