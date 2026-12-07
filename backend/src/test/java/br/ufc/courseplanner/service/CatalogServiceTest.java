package br.ufc.courseplanner.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import br.ufc.courseplanner.dto.InstitutionDetail;
import br.ufc.courseplanner.dto.InstitutionSummary;
import br.ufc.courseplanner.support.CleanDatabaseConfig;

// Sobre o seed: só a UFC, com 3 cursos no Campus do Pici.
@SpringBootTest
@Import(CleanDatabaseConfig.class)
class CatalogServiceTest {
	@Autowired
	CatalogService catalog;

	@Test
	void shouldListInstitutionsWithCategoryOrganizationAndCourseCount() {
		var all = catalog.search(null, null, null);

		assertThat(all).hasSize(1);
		assertThat(all).filteredOn(i -> i.slug().equals("ufc")).singleElement().satisfies(ufc -> {
			assertThat(ufc.category()).isEqualTo("federal");
			assertThat(ufc.categoryLabel()).isEqualTo("Federal");
			assertThat(ufc.categoryPlural()).isEqualTo("Federais");
			assertThat(ufc.organization()).isEqualTo("Universidade");
			assertThat(ufc.courseCount()).isEqualTo(3);
		});
	}

	@Test
	void shouldSearchByAcronymNameOrCityIgnoringAccents() {
		assertThat(catalog.search("ceara", null, null)).extracting(InstitutionSummary::acronym).containsExactly("UFC");
		assertThat(catalog.search("fortaleza", null, null)).extracting(InstitutionSummary::acronym).containsExactly("UFC");
		assertThat(catalog.search("usp", null, null)).isEmpty();
	}

	@Test
	void shouldCombineCategoryAndState() {
		assertThat(catalog.search(null, "federal", "CE")).extracting(InstitutionSummary::acronym).containsExactly("UFC");
		assertThat(catalog.search(null, "state", "CE")).isEmpty();
	}

	@Test
	void shouldListTheCoursesOfTheInstitutionByCampus() {
		var ufc = catalog.find("ufc").orElseThrow();

		assertThat(ufc.campuses()).singleElement().extracting(InstitutionDetail.CampusCourses::name)
				.isEqualTo("Campus do Pici");
		assertThat(ufc.campuses().get(0).courses()).filteredOn(c -> c.name().equals("Engenharia de Computação"))
				.singleElement().satisfies(course -> {
					assertThat(course.degreeLabel()).isEqualTo("Bacharelado");
					assertThat(course.shift()).isEqualTo("full-time");
					assertThat(course.shiftLabel()).isEqualTo("Integral");
					assertThat(course.standardSemesters()).isEqualTo(10);
					assertThat(course.totalHours()).isEqualTo(3600);
					assertThat(course.current().slug()).isEqualTo("ufc-pici-engenharia-de-computacao-2024-1");
				});
		assertThat(catalog.find("nada")).isEmpty();
	}
}
