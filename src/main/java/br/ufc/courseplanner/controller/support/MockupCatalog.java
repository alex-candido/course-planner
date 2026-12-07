package br.ufc.courseplanner.controller.support;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import br.ufc.courseplanner.dto.CampusCourses;
import br.ufc.courseplanner.dto.CourseRow;
import br.ufc.courseplanner.dto.Crumb;
import br.ufc.courseplanner.dto.CurriculumChoice;
import br.ufc.courseplanner.dto.FilterOption;
import br.ufc.courseplanner.dto.HomePage;
import br.ufc.courseplanner.dto.InstitutionCard;
import br.ufc.courseplanner.dto.InstitutionPage;
import br.ufc.courseplanner.dto.InstitutionSection;

// Dados de mentira dos protótipos (/mockups), no formato dos DTOs que os services vão devolver.
public class MockupCatalog {
	private static final int PREVIEW = 4;
	private static final int CAMPUS_PREVIEW = 6;

	enum Category {
		FEDERAL("federal", "Federais", "Federal"), STATE("state", "Estaduais", "Estadual"),
		MUNICIPAL("municipal", "Municipais", "Municipal"), PRIVATE("private", "Particulares", "Particular");

		final String value, plural, singular;

		Category(String value, String plural, String singular) {
			this.value = value;
			this.plural = plural;
			this.singular = singular;
		}
	}

	record Institution(String slug, String acronym, String name, Category category, String type, String city,
			String uf, int courses) {
	}

	private static final List<Institution> INSTITUTIONS = List.of(
			new Institution("ufc", "UFC", "Universidade Federal do Ceará", Category.FEDERAL, "Universidade", "Fortaleza", "CE", 3),
			new Institution("ifce", "IFCE", "Instituto Federal do Ceará", Category.FEDERAL, "Instituto Federal", "Fortaleza", "CE", 2),
			new Institution("ufca", "UFCA", "Universidade Federal do Cariri", Category.FEDERAL, "Universidade", "Juazeiro do Norte", "CE", 0),
			new Institution("ufpe", "UFPE", "Universidade Federal de Pernambuco", Category.FEDERAL, "Universidade", "Recife", "PE", 4),
			new Institution("ufrj", "UFRJ", "Universidade Federal do Rio de Janeiro", Category.FEDERAL, "Universidade", "Rio de Janeiro", "RJ", 5),
			new Institution("ufmg", "UFMG", "Universidade Federal de Minas Gerais", Category.FEDERAL, "Universidade", "Belo Horizonte", "MG", 1),
			new Institution("unb", "UnB", "Universidade de Brasília", Category.FEDERAL, "Universidade", "Brasília", "DF", 2),
			new Institution("uece", "UECE", "Universidade Estadual do Ceará", Category.STATE, "Universidade", "Fortaleza", "CE", 2),
			new Institution("urca", "URCA", "Universidade Regional do Cariri", Category.STATE, "Universidade", "Crato", "CE", 0),
			new Institution("usp", "USP", "Universidade de São Paulo", Category.STATE, "Universidade", "São Paulo", "SP", 6),
			new Institution("unicamp", "Unicamp", "Universidade Estadual de Campinas", Category.STATE, "Universidade", "Campinas", "SP", 3),
			new Institution("uerj", "UERJ", "Universidade do Estado do Rio de Janeiro", Category.STATE, "Universidade", "Rio de Janeiro", "RJ", 1),
			new Institution("uscs", "USCS", "Universidade Municipal de São Caetano do Sul", Category.MUNICIPAL, "Universidade", "São Caetano do Sul", "SP", 1),
			new Institution("unitau", "UNITAU", "Universidade de Taubaté", Category.MUNICIPAL, "Universidade", "Taubaté", "SP", 0),
			new Institution("unifor", "UNIFOR", "Universidade de Fortaleza", Category.PRIVATE, "Universidade", "Fortaleza", "CE", 4),
			new Institution("unichristus", "Unichristus", "Centro Universitário Christus", Category.PRIVATE, "Centro Universitário", "Fortaleza", "CE", 2),
			new Institution("ari-de-sa", "FAS", "Faculdade Ari de Sá", Category.PRIVATE, "Faculdade", "Fortaleza", "CE", 1),
			new Institution("puc-rio", "PUC-Rio", "Pontifícia Universidade Católica do Rio de Janeiro", Category.PRIVATE, "Universidade", "Rio de Janeiro", "RJ", 3));

	record Campus(String slug, String name, String shortName, String city, String uf) {
	}

	record Course(Campus campus, String slug, String name, String degree, String shift, int semesters, int hours,
			List<String> curricula) {
	}

	private static final Campus PICI = new Campus("pici", "Campus do Pici", "Pici", "Fortaleza", "CE");
	private static final Campus SOBRAL = new Campus("sobral", "Campus de Sobral", "Sobral", "Sobral", "CE");
	private static final Campus QUIXADA = new Campus("quixada", "Campus de Quixadá", "Quixadá", "Quixadá", "CE");

	// Só a UFC tem cursos no protótipo; os de Sobral e Quixadá são de exemplo (o seed só tem o Pici).
	private static final List<Course> UFC_COURSES = List.of(
			new Course(PICI, "engenharia-de-computacao", "Engenharia de Computação", "Bacharelado", "Integral", 10, 3600, List.of("2024.1", "2015.1")),
			new Course(PICI, "engenharia-eletrica", "Engenharia Elétrica", "Bacharelado", "Integral", 10, 3788, List.of("2023.1", "2006.1")),
			new Course(PICI, "engenharia-de-telecomunicacoes", "Engenharia de Telecomunicações", "Bacharelado", "Integral", 10, 3600, List.of("2024.1")),
			new Course(PICI, "ciencia-da-computacao", "Ciência da Computação", "Bacharelado", "Integral", 8, 3200, List.of("2024.1")),
			new Course(PICI, "engenharia-civil", "Engenharia Civil", "Bacharelado", "Integral", 10, 3700, List.of("2022.1")),
			new Course(PICI, "engenharia-mecanica", "Engenharia Mecânica", "Bacharelado", "Integral", 10, 3760, List.of("2020.1", "2009.1")),
			new Course(PICI, "engenharia-quimica", "Engenharia Química", "Bacharelado", "Integral", 10, 3712, List.of("2021.1")),
			new Course(PICI, "fisica", "Física", "Licenciatura", "Noturno", 9, 3240, List.of("2019.1")),
			new Course(SOBRAL, "engenharia-de-computacao", "Engenharia de Computação", "Bacharelado", "Integral", 10, 3648, List.of("2019.1")),
			new Course(SOBRAL, "engenharia-eletrica", "Engenharia Elétrica", "Bacharelado", "Integral", 10, 3712, List.of("2019.1")),
			new Course(QUIXADA, "engenharia-de-software", "Engenharia de Software", "Bacharelado", "Integral", 8, 3200, List.of("2023.1")),
			new Course(QUIXADA, "redes-de-computadores", "Redes de Computadores", "Tecnólogo", "Noturno", 6, 2400, List.of("2018.1")));

	public InstitutionPage institution(String slug, String q, String campus, String shift, String degree) {
		Institution institution = INSTITUTIONS.stream().filter(i -> i.slug.equals(slug)).findFirst()
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
		List<Course> all = slug.equals("ufc") ? UFC_COURSES : List.of();
		String query = blankToNull(q), campusSlug = blankToNull(campus), shiftValue = blankToNull(shift),
				degreeValue = blankToNull(degree);
		List<Campus> campi = all.stream().map(Course::campus).distinct().toList();

		List<CampusCourses> groups = new ArrayList<>();
		for (Campus c : campi) {
			List<CourseRow> rows = all.stream().filter(course -> course.campus == c)
					.filter(course -> campusSlug == null || c.slug.equals(campusSlug))
					.filter(course -> shiftValue == null || course.shift.equals(shiftValue))
					.filter(course -> degreeValue == null || course.degree.equals(degreeValue))
					.filter(course -> query == null || plain(course.name).contains(plain(query)))
					.map(course -> row(slug, course)).toList();
			if (!rows.isEmpty()) {
				boolean preview = campusSlug == null && rows.size() > CAMPUS_PREVIEW;
				String more = UriComponentsBuilder.fromPath("/mockups/institutions/" + slug)
						.queryParamIfPresent("q", Optional.ofNullable(query)).queryParam("campus", c.slug)
						.queryParamIfPresent("shift", Optional.ofNullable(shiftValue))
						.queryParamIfPresent("degree", Optional.ofNullable(degreeValue)).encode().build().toUriString();
				groups.add(new CampusCourses(c.name, c.city + "/" + c.uf, count(rows.size(), "curso", "cursos"),
						preview ? rows.subList(0, CAMPUS_PREVIEW) : rows, preview ? "Ver todos (" + rows.size() + ")" : null,
						preview ? more : null));
			}
		}
		int found = groups.stream().mapToInt(g -> g.courses().size()).sum();

		List<FilterOption> campusOptions = new ArrayList<>(List.of(new FilterOption("", "Todos os campi", campusSlug == null)));
		campi.forEach(c -> campusOptions.add(new FilterOption(c.slug, c.shortName, c.slug.equals(campusSlug))));
		String path = "/mockups/institutions/" + slug;
		InstitutionCard card = card(institution);
		boolean filtered = query != null || campusSlug != null || shiftValue != null || degreeValue != null;
		String empty = all.isEmpty() ? "Ainda não temos os cursos da " + institution.acronym
				: "Nenhum curso com esses filtros";
		return new InstitutionPage(List.of(new Crumb("Início", "/mockups/home"), new Crumb(institution.acronym, null)),
				card, count(all.size(), "curso", "cursos") + " · " + count(campi.size(), "campus", "campi"), path,
				query, campusOptions, options("Todos os turnos", all.stream().map(Course::shift), shiftValue),
				options("Todos os graus", all.stream().map(Course::degree), degreeValue), groups, filtered,
				groups.isEmpty(), count(found, "curso encontrado", "cursos encontrados"), empty);
	}

	private static CourseRow row(String institution, Course course) {
		String base = "/mockups/curricula/" + institution + "-" + course.campus.slug + "-" + course.slug + "-";
		List<CurriculumChoice> choices = course.curricula.stream()
				.map(code -> new CurriculumChoice(code, base + code.replace('.', '-'))).toList();
		String profile = course.semesters + " semestres · " + String.format("%,d", course.hours).replace(',', '.') + " h";
		return new CourseRow(course.name, course.degree + " · " + course.shift, profile, choices.get(0).code(), choices.get(0).path(),
				choices.subList(1, choices.size()), choices.size() > 1);
	}

	private static List<FilterOption> options(String allLabel, Stream<String> values, String selected) {
		List<FilterOption> options = new ArrayList<>(List.of(new FilterOption("", allLabel, selected == null)));
		values.distinct().sorted().forEach(v -> options.add(new FilterOption(v, v, v.equals(selected))));
		return options;
	}

	private static String count(int n, String one, String many) {
		return n + " " + (n == 1 ? one : many);
	}

	public HomePage home(String q, String category, String uf) {
		String query = blankToNull(q);
		Optional<Category> selected = INSTITUTIONS.stream().map(Institution::category).distinct()
				.filter(c -> c.value.equals(category)).findFirst();
		String state = blankToNull(uf);
		List<Institution> found = INSTITUTIONS.stream()
				.filter(i -> query == null || plain(i.acronym + " " + i.name + " " + i.city).contains(plain(query)))
				.filter(i -> state == null || i.uf.equals(state)).toList();

		List<InstitutionSection> sections = new ArrayList<>();
		for (Category c : Category.values()) {
			if (selected.isPresent() && selected.get() != c) {
				continue;
			}
			List<InstitutionCard> items = found.stream().filter(i -> i.category == c).map(MockupCatalog::card).toList();
			if (items.isEmpty()) {
				continue;
			}
			boolean preview = selected.isEmpty() && items.size() > PREVIEW;
			sections.add(new InstitutionSection(c.plural, items.size(), preview ? items.subList(0, PREVIEW) : items,
					preview ? "Ver todas (" + items.size() + ")" : null, preview ? href(query, c.value, state) : null));
		}
		int count = sections.stream().mapToInt(InstitutionSection::total).sum();

		List<FilterOption> categories = new ArrayList<>(List.of(new FilterOption("", "Todas", selected.isEmpty())));
		for (Category c : Category.values()) {
			categories.add(new FilterOption(c.value, c.plural, selected.orElse(null) == c));
		}
		List<FilterOption> ufs = new ArrayList<>(List.of(new FilterOption("", "Todos os estados", state == null)));
		INSTITUTIONS.stream().map(Institution::uf).distinct().sorted()
				.forEach(u -> ufs.add(new FilterOption(u, u, u.equals(state))));

		boolean filtered = query != null || selected.isPresent() || state != null;
		String empty = query != null ? "Ainda não temos “" + query + "” no catálogo"
				: "Nenhuma instituição com esses filtros";
		return new HomePage(query, categories, ufs, sections, filtered, sections.isEmpty(),
				count == 1 ? "1 instituição encontrada" : count + " instituições encontradas", empty);
	}

	private static InstitutionCard card(Institution i) {
		String courses = i.courses == 0 ? "Em breve" : i.courses == 1 ? "1 curso" : i.courses + " cursos";
		return new InstitutionCard(i.slug, i.acronym, i.name, i.category.singular, i.type, i.city, i.uf, courses,
				"/mockups/institutions/" + i.slug);
	}

	private static String href(String q, String category, String uf) {
		return UriComponentsBuilder.fromPath("/mockups/home").queryParamIfPresent("q", Optional.ofNullable(q))
				.queryParam("category", category).queryParamIfPresent("uf", Optional.ofNullable(uf))
				.encode().build().toUriString();
	}

	// Sem acento e sem maiúsculas: "ceara" encontra "Ceará".
	private static String plain(String text) {
		return Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase();
	}

	private static String blankToNull(String value) {
		return value == null || value.isBlank() ? null : value.trim();
	}
}
