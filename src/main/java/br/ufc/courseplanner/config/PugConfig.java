package br.ufc.courseplanner.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import de.neuland.pug4j.PugEngine;
import de.neuland.pug4j.spring.view.PugViewResolver;

/**
 * Páginas em Pug (spring-pug4j), como no brzn-poo: o controller devolve o nome da view
 * (ex.: "pages/index") e o template é lido de src/main/resources/templates/pages/index.pug.
 */
@Configuration
public class PugConfig {

	@Bean
	public PugViewResolver pugViewResolver(PugEngine engine) {
		PugViewResolver resolver = new PugViewResolver();
		resolver.setEngine(engine);
		resolver.setOrder(0);
		return resolver;
	}
}
