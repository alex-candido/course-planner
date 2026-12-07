package br.ufc.courseplanner.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Data de hoje para o plano (2027.1 é o próximo semestre); nos testes entra um Clock fixo.
@Configuration
public class ClockConfig {
	@Bean
	Clock clock() {
		return Clock.system(ZoneId.of("America/Fortaleza"));
	}
}
