package br.ufc.courseplanner.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * Validador das variáveis de ambiente da aplicação ({@code planner.*}, listadas em .env.example).
 * Se uma faltar ou estiver errada, a aplicação não sobe e a mensagem diz qual definir no .env.
 * As variáveis do banco vão direto para spring.datasource e são conferidas pelo próprio Spring.
 */
@Validated
@ConfigurationProperties(prefix = "planner")
public record PlannerProperties(@NotNull(message = "defina SEED_ENABLED no .env") @Valid Seed seed) {

	/** Carga das matrizes curriculares de exemplo (src/main/resources/seed). */
	public record Seed(@NotNull(message = "defina SEED_ENABLED (true ou false) no .env") Boolean enabled) {
	}
}
