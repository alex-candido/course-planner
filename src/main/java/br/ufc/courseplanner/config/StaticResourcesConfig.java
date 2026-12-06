package br.ufc.courseplanner.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.ShallowEtagHeaderFilter;

// CSS e JS têm nome fixo e vêm do jar com data fixa (1980): a revalidação do navegador usa um ETag
// calculado pelo conteúdo, então um arquivo novo depois de um deploy nunca fica preso no cache.
@Configuration
public class StaticResourcesConfig {
	@Bean
	public FilterRegistrationBean<ShallowEtagHeaderFilter> staticResourcesEtag() {
		var registration = new FilterRegistrationBean<>(new ShallowEtagHeaderFilter());
		registration.addUrlPatterns("/css/*", "/js/*");
		return registration;
	}
}
