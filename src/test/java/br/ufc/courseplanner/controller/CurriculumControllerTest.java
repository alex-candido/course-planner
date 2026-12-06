package br.ufc.courseplanner.controller;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.util.HtmlUtils;

import br.ufc.courseplanner.support.CleanDatabaseConfig;

// As três telas sobre o seed: início, marcar o que cursei e resultado.
@SpringBootTest
@AutoConfigureMockMvc
@Import(CleanDatabaseConfig.class)
class CurriculumControllerTest {
	static final String COMPUTING = "/ufc/pici/engenharia-de-computacao/2024.1";

	@Autowired
	MockMvc mvc;

	@Test
	void shouldListTheCoursesGroupedByInstitutionAndCampus() throws Exception {
		assertThat(render("/"), allOf(
				containsString("integra-course-group"),
				containsString("Fortaleza"),
				containsString("Engenharia Elétrica"),
				containsString("href=\"" + COMPUTING + "\"")));
	}

	@Test
	void shouldOpenTheCurriculumWithWhatTheUrlSaysWasDone() throws Exception {
		assertThat(render(COMPUTING + "?done=CB0704&h.ECP0002=40"), allOf(
				containsString("Engenharia de Computação"),
				containsString("1º semestre"),
				containsString("value=\"CB0704\" checked"),
				not(containsString("value=\"CD0381\" checked")),
				containsString("name=\"h.ECP0002\" value=\"40\"")));
	}

	@Test
	void shouldShowProgressAvailableComponentsAndThePlan() throws Exception {
		assertThat(render(COMPUTING + "/result?done=CB0704&track=hardware"), allOf(
				containsString("Quanto falta"),
				containsString("Pode cursar agora"),
				containsString("Cálculo Fundamental II"),
				containsString("Plano até a formatura"),
				containsString("Trilha Hardware e Sistemas Embarcados"),
				containsString("href=\"" + COMPUTING + "?done=CB0704&track=hardware\"")));
	}

	@Test
	void shouldAnswerNotFoundForAnUnknownCurriculum() throws Exception {
		mvc.perform(get("/ufc/pici/nao-existe/2024.1")).andExpect(status().isNotFound());
		mvc.perform(get(COMPUTING.replace("2024.1", "1999.1") + "/result")).andExpect(status().isNotFound());
	}

	// o Pug escapa acentos como entidades HTML; o teste confere o texto que o navegador mostra
	private String render(String path) throws Exception {
		return HtmlUtils.htmlUnescape(mvc.perform(get(path))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8));
	}
}
