package br.ufc.courseplanner.support;

import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.boot.flyway.autoconfigure.FlywayMigrationStrategy;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * Nos testes, a base courseplanner_test é recriada (clean + migrate) uma única vez por execução da
 * suíte, para o seed partir do zero com os CSVs atuais (como no brzn-poo).
 */
@TestConfiguration(proxyBeanMethods = false)
public class CleanDatabaseConfig {

	private static final AtomicBoolean CLEANED = new AtomicBoolean(false);

	@Bean
	FlywayMigrationStrategy cleanMigrate() {
		return flyway -> {
			if (CLEANED.compareAndSet(false, true)) {
				flyway.clean();
			}
			flyway.migrate();
		};
	}
}
