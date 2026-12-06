package br.ufc.courseplanner.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import br.ufc.courseplanner.service.CurriculumService;

@Controller
public class HomeController {
	private final CurriculumService curricula;

	public HomeController(CurriculumService curricula) {
		this.curricula = curricula;
	}

	// GET /
	@GetMapping("/")
	public String index(Model model) {
		model.addAttribute("groups", curricula.groupedCourses());
		return "pages/index";
	}

	// GET /design-system
	@GetMapping("/design-system")
	public String designSystem() {
		return "pages/design-system";
	}
}
