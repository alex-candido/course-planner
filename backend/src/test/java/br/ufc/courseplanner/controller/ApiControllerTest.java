package br.ufc.courseplanner.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import br.ufc.courseplanner.support.CleanDatabaseConfig;

@SpringBootTest
@AutoConfigureMockMvc
@Import(CleanDatabaseConfig.class)
class ApiControllerTest {
	static final String COMPUTING = "/api/curricula/ufc-pici-engenharia-de-computacao-2024-1";

	@Autowired
	MockMvc mvc;

	@Test
	void shouldSearchInstitutions() throws Exception {
		mvc.perform(get("/api/institutions").param("q", "ufc")).andExpect(status().isOk())
				.andExpect(jsonPath("$[0].slug").value("ufc"));
	}

	@Test
	void shouldShowAnInstitutionOr404() throws Exception {
		mvc.perform(get("/api/institutions/ufc")).andExpect(status().isOk())
				.andExpect(jsonPath("$.campuses[0].name").value("Campus do Pici"));
		mvc.perform(get("/api/institutions/nada")).andExpect(status().isNotFound());
	}

	@Test
	void shouldShowTheCurriculum() throws Exception {
		mvc.perform(get(COMPUTING)).andExpect(status().isOk())
				.andExpect(jsonPath("$.code").value("2024.1"))
				.andExpect(jsonPath("$.course.name").value("Engenharia de Computação"));
		mvc.perform(get("/api/curricula/nada")).andExpect(status().isNotFound());
	}

	@Test
	void shouldCheckWhatTheStudentMarked() throws Exception {
		mvc.perform(get(COMPUTING + "/check").param("done", "CB0704").param("h.ECP0002", "40"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.progress.total.doneHours").isNumber())
				.andExpect(jsonPath("$.alerts").isArray());
	}

	@Test
	void shouldPlanUntilGraduation() throws Exception {
		mvc.perform(get(COMPUTING + "/plan").param("done", "CB0704").param("hours", "320").param("skip", "CK0211-1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.maxHoursPerTerm").value(320))
				.andExpect(jsonPath("$.terms[0].label").isString())
				.andExpect(jsonPath("$.graduation").isString());
	}
}
