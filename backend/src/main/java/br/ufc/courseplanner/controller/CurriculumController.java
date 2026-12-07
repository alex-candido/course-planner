package br.ufc.courseplanner.controller;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import br.ufc.courseplanner.controller.support.StudentParams;
import br.ufc.courseplanner.dto.CurriculumDetail;
import br.ufc.courseplanner.dto.PlanView;
import br.ufc.courseplanner.dto.TranscriptCheck;
import br.ufc.courseplanner.service.CurriculumService;
import br.ufc.courseplanner.service.support.PlanOptions;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/curricula/{slug}")
@RequiredArgsConstructor
public class CurriculumController {
	private final CurriculumService curricula;

	// GET /api/curricula/ufc-pici-engenharia-de-computacao-2024-1
	@GetMapping
	public CurriculumDetail show(@PathVariable String slug) {
		return curricula.detail(slug).orElseThrow(CurriculumController::notFound);
	}

	// GET /api/curricula/{slug}/check?done=CB0704&h.ECP0002=40
	@GetMapping("/check")
	public TranscriptCheck check(
			@PathVariable String slug,
			@RequestParam(required = false) List<String> done,
			@RequestParam Map<String, String> params) {
		return curricula.check(slug, StudentParams.done(done), StudentParams.hours(params))
				.orElseThrow(CurriculumController::notFound);
	}

	// GET /api/curricula/{slug}/plan?done=…&track=ia&hours=320&courses=5&skip=CK0211-1&add=CK0212-2
	@GetMapping("/plan")
	public PlanView plan(
			@PathVariable String slug,
			@RequestParam(required = false) List<String> done,
			@RequestParam(required = false) String track,
			@RequestParam(required = false) Integer hours,
			@RequestParam(required = false) Integer courses,
			@RequestParam(required = false) List<String> skip,
			@RequestParam(required = false) List<String> add,
			@RequestParam Map<String, String> params) {
		var options = new PlanOptions(
				hours == null ? 0 : hours,
				courses,
				skip == null ? Set.of() : Set.copyOf(skip),
				add == null ? Set.of() : Set.copyOf(add));
		var trackSlug = track == null || track.isBlank() ? null : track;

		return curricula.plan(slug, StudentParams.done(done), StudentParams.hours(params), trackSlug, options)
				.orElseThrow(CurriculumController::notFound);
	}

	private static ResponseStatusException notFound() {
		return new ResponseStatusException(HttpStatus.NOT_FOUND, "Estrutura curricular não encontrada");
	}
}
