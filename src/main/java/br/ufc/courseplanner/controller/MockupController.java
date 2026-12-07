package br.ufc.courseplanner.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import br.ufc.courseplanner.controller.support.MockupCatalog;
import br.ufc.courseplanner.controller.support.MockupCurriculum;
import br.ufc.courseplanner.controller.support.TranscriptQuery;
import br.ufc.courseplanner.dto.Crumb;

// Protótipos das telas com dados de mentira, para fechar o design antes de ligar nos dados reais.
@Controller
public class MockupController {
	private final MockupCatalog catalog = new MockupCatalog();
	private final MockupCurriculum curriculum = new MockupCurriculum();

	// GET /mockups/home?q=&category=&uf=
	@GetMapping("/mockups/home")
	public String home(@RequestParam(required = false) String q, @RequestParam(required = false) String category,
			@RequestParam(required = false) String uf, Model model) {
		model.addAttribute("page", catalog.home(q, category, uf));
		return "pages/mockups/home";
	}

	// GET /mockups/institutions/{slug}?q=&campus=&shift=&degree=
	@GetMapping("/mockups/institutions/{slug}")
	public String institution(@PathVariable String slug, @RequestParam(required = false) String q,
			@RequestParam(required = false) String campus, @RequestParam(required = false) String shift,
			@RequestParam(required = false) String degree, Model model) {
		model.addAttribute("page", catalog.institution(slug, q, campus, shift, degree));
		return "pages/mockups/institution";
	}

	// GET /mockups/curricula/{slug}?done=CB0704&h.ECT0001=40
	@GetMapping("/mockups/curricula/{slug}")
	public String curriculum(@PathVariable String slug, @RequestParam(required = false) List<String> done,
			@RequestParam Map<String, String> params, Model model) {
		model.addAttribute("page", curriculum.page(slug, done == null ? List.of() : done, activityHours(params)));
		return "pages/mockups/curriculum";
	}

	// GET /mockups/curricula/{slug}/plan?done=...&track=software&hours=400&courses=6&skip=TI0167-2
	@GetMapping("/mockups/curricula/{slug}/plan")
	public String plan(@PathVariable String slug, @RequestParam(required = false) List<String> done,
			@RequestParam(required = false) String track, @RequestParam(required = false) Integer hours,
			@RequestParam(required = false) Integer courses, @RequestParam(required = false) List<String> skip,
			@RequestParam Map<String, String> params, Model model) {
		model.addAttribute("page", curriculum.plan(slug, done == null ? List.of() : done, activityHours(params), track,
				hours, courses, skip));
		return "pages/mockups/plan";
	}

	// GET /mockups/plans: a lista vem do localStorage (Alpine); o servidor só entrega a página.
	@GetMapping("/mockups/plans")
	public String plans(Model model) {
		model.addAttribute("breadcrumb", List.of(new Crumb("Início", "/mockups/home"), new Crumb("Meus planos", null)));
		return "pages/mockups/plans";
	}

	private static Map<String, Integer> activityHours(Map<String, String> params) {
		Map<String, Integer> hours = new LinkedHashMap<>();
		params.forEach((name, value) -> {
			if (name.startsWith(TranscriptQuery.HOURS_PREFIX) && value.matches("\\d{1,4}") && Integer.parseInt(value) > 0) {
				hours.put(name.substring(TranscriptQuery.HOURS_PREFIX.length()), Integer.parseInt(value));
			}
		});
		return hours;
	}
}
