package br.ufc.courseplanner.model.support;

import org.hibernate.Hibernate;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

/**
 * Base de toda entidade: chave primária gerada pelo banco e igualdade pelo id.
 * Duas instâncias são iguais se forem da mesma classe e tiverem o mesmo id; entidades novas
 * (ainda sem id) só são iguais a si mesmas.
 */
@MappedSuperclass
public abstract class BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	public Long getId() {
		return id;
	}

	@Override
	public final boolean equals(Object other) {
		if (this == other) return true;
		if (other == null || Hibernate.getClass(this) != Hibernate.getClass(other)) return false;
		return id != null && id.equals(((BaseEntity) other).getId());
	}

	@Override
	public final int hashCode() {
		return Hibernate.getClass(this).hashCode();
	}
}
