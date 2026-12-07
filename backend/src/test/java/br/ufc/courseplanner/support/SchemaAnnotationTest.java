package br.ufc.courseplanner.support;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.jdbc.core.JdbcTemplate;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class SchemaAnnotationTest {
	private static final Path MODEL_DIR = Path.of("src/main/java/br/ufc/courseplanner/model");

	@Autowired JdbcTemplate jdbc;

	@Test
	void shouldKeepSchemaCommentsInEntitiesUpToDate() throws Exception {
		var changes = new SchemaAnnotator(jdbc).diff(MODEL_DIR);

		if ("write".equals(System.getProperty("annotate"))) {
			SchemaAnnotator.write(changes);
			return;
		}

		assertThat(changes)
				.as("Comentários de schema desatualizados. Rode: docker compose run --rm test "
						+ "mvn -B test -Dtest=SchemaAnnotationTest -Dannotate=write")
				.extracting(SchemaAnnotator.Change::table)
				.isEmpty();
	}
}
