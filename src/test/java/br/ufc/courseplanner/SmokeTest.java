package br.ufc.courseplanner;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import br.ufc.courseplanner.support.CleanDatabaseConfig;

/** A aplicação sobe, conecta no banco e serve a tela inicial. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(CleanDatabaseConfig.class)
class SmokeTest {

	@Autowired
	MockMvc mvc;

	@Test
	void shouldServeHomePage() throws Exception {
		mvc.perform(get("/"))
				.andExpect(status().isOk())
				.andExpect(content().string(Matchers.containsString("Planejador de Curso")));
	}
}
