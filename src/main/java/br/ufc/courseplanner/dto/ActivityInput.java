package br.ufc.courseplanner.dto;

// Uma atividade (TCC, estágio, complementares, extensão) com o campo de horas já cumpridas.
public record ActivityInput(String code, String name, String field, int hours, String hoursValue, int requiredHours,
		String requiredLabel, String anchor) {
}
