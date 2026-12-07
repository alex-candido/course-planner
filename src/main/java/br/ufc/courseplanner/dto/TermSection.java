package br.ufc.courseplanner.dto;

import java.util.List;

// Uma seção recolhível da matriz (um semestre ou as optativas), com "x de y" no título.
public record TermSection(String anchor, String title, String countLabel, boolean open, boolean complete,
		List<ComponentCheck> components) {
}
