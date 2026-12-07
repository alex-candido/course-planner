package br.ufc.courseplanner.dto;

// Uma cadeira que ainda não pode ser cursada, com o nome do que falta ("Falta: Cálculo II").
public record BlockedItem(String code, String name, String missingLabel) {
}
