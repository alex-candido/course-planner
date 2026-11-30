package br.ufc.courseplanner;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Planejador de Curso: o aluno escolhe o curso, marca o que já cursou e descobre quanto falta para
 * se formar, o que pode cursar agora e um plano semestre a semestre.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class CoursePlannerApplication {

	public static void main(String[] args) {
		SpringApplication.run(CoursePlannerApplication.class, args);
	}
}
