package br.ufc.courseplanner.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Tela 1: escolher o curso e o currículo. */
@Controller
public class HomeController {

	@GetMapping("/")
	public String index() {
		return "pages/index";
	}
}
