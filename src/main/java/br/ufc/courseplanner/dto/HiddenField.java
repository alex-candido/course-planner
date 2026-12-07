package br.ufc.courseplanner.dto;

// Um campo escondido de formulário, para levar o estado da URL adiante.
public record HiddenField(String name, String value) {
}
