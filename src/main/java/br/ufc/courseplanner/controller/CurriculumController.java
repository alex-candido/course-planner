package br.ufc.courseplanner.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import br.ufc.courseplanner.controller.support.TranscriptQuery;
import br.ufc.courseplanner.service.CurriculumService;
import jakarta.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("/{institution}/{campus}/{course}/{curriculum}")
public class CurriculumController {
	private final CurriculumService curricula;

	public CurriculumController(CurriculumService curricula) {
		this.curricula = curricula;
	}

	// GET /{institution}/{campus}/{course}/{curriculum}
	@GetMapping
	public String show(@PathVariable String institution, @PathVariable String campus, @PathVariable String course,
			@PathVariable String curriculum, @RequestParam(required = false) List<String> done,
			@RequestParam(required = false) String track, @RequestParam(required = false) Integer maxHours,
			@RequestParam Map<String, String> params, Model model) {
		var page = curricula.page(institution, campus, course, curriculum, TranscriptQuery.from(done, params),
				TranscriptQuery.blankToNull(track), maxHours).orElseThrow(CurriculumController::notFound);
		model.addAttribute("page", page);
		return "pages/curriculum";
	}

	// GET /{institution}/{campus}/{course}/{curriculum}/result
	@GetMapping("/result")
	public String result(@PathVariable String institution, @PathVariable String campus, @PathVariable String course,
			@PathVariable String curriculum, @RequestParam(required = false) List<String> done,
			@RequestParam(required = false) String track, @RequestParam(required = false) Integer maxHours,
			@RequestParam Map<String, String> params, HttpServletRequest request, Model model) {
		var simulation = curricula.simulate(institution, campus, course, curriculum,
				TranscriptQuery.from(done, params), TranscriptQuery.blankToNull(track), maxHours)
				.orElseThrow(CurriculumController::notFound);
		String query = request.getQueryString() == null ? "" : "?" + request.getQueryString();
		model.addAttribute("simulation", simulation);
		model.addAttribute("editPath", "/" + institution + "/" + campus + "/" + course + "/" + curriculum + query);
		return "pages/result";
	}

	private static ResponseStatusException notFound() {
		return new ResponseStatusException(HttpStatus.NOT_FOUND, "Estrutura curricular não encontrada");
	}
}
