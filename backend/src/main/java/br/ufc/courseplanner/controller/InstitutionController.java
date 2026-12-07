package br.ufc.courseplanner.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import br.ufc.courseplanner.dto.InstitutionDetail;
import br.ufc.courseplanner.dto.InstitutionSummary;
import br.ufc.courseplanner.service.CatalogService;

@RestController
@RequestMapping("/api/institutions")
public class InstitutionController {
	private final CatalogService catalog;

	public InstitutionController(CatalogService catalog) {
		this.catalog = catalog;
	}

	// GET /api/institutions?q=ufc&category=federal&uf=CE
	@GetMapping
	public List<InstitutionSummary> index(@RequestParam(required = false) String q,
			@RequestParam(required = false) String category, @RequestParam(required = false) String uf) {
		return catalog.search(q, category, uf);
	}

	// GET /api/institutions/ufc
	@GetMapping("/{slug}")
	public InstitutionDetail show(@PathVariable String slug) {
		return catalog.find(slug).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
				"Instituição não encontrada"));
	}
}
