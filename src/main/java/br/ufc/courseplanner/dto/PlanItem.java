package br.ufc.courseplanner.dto;

// Uma cadeira no plano (ou em "pode cursar agora"). deferHref é o link "adiar" (nulo fora do plano).
public record PlanItem(String code, String name, String hoursLabel, String kindLabel, boolean track,
		String deferHref) {
}
