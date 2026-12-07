package br.ufc.courseplanner.model.support;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

// Uma linha da equivalência: códigos com a mesma alternative são exigidos juntos.
@Embeddable
public record Equivalence(
		@Column(name = "alternative", nullable = false) int alternative,
		@Column(name = "code", nullable = false) String code) {
}
