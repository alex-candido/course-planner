package br.ufc.courseplanner.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@Validated
@ConfigurationProperties(prefix = "planner")
public record PlannerProperties(@NotNull(message = "defina INTEGRA_SEED_ENABLED no .env") @Valid Seed seed) {
	public record Seed(@NotNull(message = "defina INTEGRA_SEED_ENABLED (true ou false) no .env") Boolean enabled) {
	}
}
