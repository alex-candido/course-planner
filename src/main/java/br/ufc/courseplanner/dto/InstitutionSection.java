package br.ufc.courseplanner.dto;

import java.util.List;

// Um grupo de instituições por categoria administrativa (Federais, Estaduais...). moreHref é nulo quando
// o grupo já mostra todas.
public record InstitutionSection(String title, int total, List<InstitutionCard> items, String moreLabel,
		String moreHref) {
}
