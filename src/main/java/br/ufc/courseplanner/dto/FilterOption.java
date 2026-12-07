package br.ufc.courseplanner.dto;

// Uma opção de filtro (botão ou item de lista) com o valor que vai na URL.
public record FilterOption(String value, String label, boolean selected) {
}
