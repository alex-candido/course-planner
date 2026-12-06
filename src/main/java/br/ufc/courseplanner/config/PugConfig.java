package br.ufc.courseplanner.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import de.neuland.pug4j.PugEngine;
import de.neuland.pug4j.spring.view.PugViewResolver;

@Configuration
public class PugConfig {
	@Bean
	public PugViewResolver pugViewResolver(PugEngine engine) {
		PugViewResolver resolver = new PugViewResolver();
		resolver.setEngine(engine);
		resolver.setContentType("text/html;charset=UTF-8");
		resolver.setOrder(0);
		return resolver;
	}
}
