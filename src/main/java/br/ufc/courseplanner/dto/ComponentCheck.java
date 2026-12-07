package br.ufc.courseplanner.dto;

// Uma cadeira da matriz na etapa 2: o check de "já cursei". anchor é o id na página (para os alertas).
public record ComponentCheck(String code, String name, String hoursLabel, String searchText, String anchor,
		boolean checked) {
}
