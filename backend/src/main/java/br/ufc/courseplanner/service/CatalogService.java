package br.ufc.courseplanner.service;

import static br.ufc.courseplanner.service.support.Text.blankToNull;
import static br.ufc.courseplanner.service.support.Text.plain;
import static br.ufc.courseplanner.service.support.Text.value;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ufc.courseplanner.dto.InstitutionDetail;
import br.ufc.courseplanner.dto.InstitutionSummary;
import br.ufc.courseplanner.model.Institution;
import br.ufc.courseplanner.repository.InstitutionRepository;

// Busca de instituições (por sigla, nome ou cidade, sem acento) e os cursos de cada uma.
@Service
@Transactional(readOnly = true)
public class CatalogService {
	private final InstitutionRepository institutions;

	public CatalogService(InstitutionRepository institutions) {
		this.institutions = institutions;
	}

	// category: federal, state, municipal ou private; uf: estado da sede
	public List<InstitutionSummary> search(String q, String category, String uf) {
		String query = blankToNull(q), cat = blankToNull(category), state = blankToNull(uf);
		return institutions.findAll().stream()
				.filter(i -> query == null || plain(i.getAcronym() + " " + i.getName() + " " + i.getCity())
						.contains(plain(query)))
				.filter(i -> cat == null || value(i.getCategory()).equals(cat))
				.filter(i -> state == null || i.getState().equalsIgnoreCase(state))
				.sorted(Comparator.comparing(Institution::getCategory)
						.thenComparing(Institution::getAcronym, String.CASE_INSENSITIVE_ORDER))
				.map(InstitutionSummary::of).toList();
	}

	public Optional<InstitutionDetail> find(String slug) {
		return institutions.findBySlug(slug).map(InstitutionDetail::of);
	}
}
