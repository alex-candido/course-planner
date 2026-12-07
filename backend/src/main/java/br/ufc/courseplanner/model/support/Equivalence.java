package br.ufc.courseplanner.model.support;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public record Equivalence(
		@Column(name = "alternative", nullable = false) int alternative,
		@Column(name = "code", nullable = false) String code) {
}
