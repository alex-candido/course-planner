package br.ufc.courseplanner.dto;

// Um item da trilha (Início › UFC › ...). O último não tem link (href nulo): é a página atual.
public record Crumb(String label, String href) {
}
