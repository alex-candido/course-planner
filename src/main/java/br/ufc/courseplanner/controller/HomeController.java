package br.ufc.courseplanner.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
	@GetMapping("/")
	public String index() {
		return "pages/index";
	}

	@GetMapping("/design-system")
	public String designSystem() {
		return "pages/design-system";
	}
}
