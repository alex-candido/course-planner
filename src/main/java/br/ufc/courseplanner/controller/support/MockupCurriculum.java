package br.ufc.courseplanner.controller.support;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;

import org.springframework.core.io.ClassPathResource;

import br.ufc.courseplanner.dto.ActivityInput;
import br.ufc.courseplanner.dto.BlockedItem;
import br.ufc.courseplanner.dto.FilterOption;
import br.ufc.courseplanner.dto.HiddenField;
import br.ufc.courseplanner.dto.PlanItem;
import br.ufc.courseplanner.dto.PlanPage;
import br.ufc.courseplanner.dto.PlanTerm;
import br.ufc.courseplanner.dto.CoherenceAlert;
import br.ufc.courseplanner.dto.ComponentCheck;
import br.ufc.courseplanner.dto.Crumb;
import br.ufc.courseplanner.dto.CurriculumChoice;
import br.ufc.courseplanner.dto.ProgressLine;
import br.ufc.courseplanner.dto.TermSection;
import br.ufc.courseplanner.dto.TranscriptPage;

// Protótipos da etapa 2 e do plano com uma matriz real do seed (Computação, Elétrica ou Telecomunicações),
// lida dos CSVs sem passar pelo banco. Uma instância por estrutura; forSlug escolhe pelo endereço.
public class MockupCurriculum {
	private static final Map<String, MockupCurriculum> BY_SLUG = new LinkedHashMap<>();

	static {
		read("courses.csv").forEach(course -> read("curricula.csv").stream().filter(c -> c[2].equals(course[2]))
				.forEach(c -> BY_SLUG.put(c[0] + "-" + c[1] + "-" + c[2] + "-" + c[3].replace('.', '-'),
						new MockupCurriculum(c[2], c[3], course[3], Integer.parseInt(c[7]), Integer.parseInt(c[13])))));
	}

	// Estrutura que não está no seed (ex.: 2015.1) mostra Engenharia de Computação 2024.1.
	public static MockupCurriculum forSlug(String slug) {
		return BY_SLUG.getOrDefault(slug, BY_SLUG.get("ufc-pici-engenharia-de-computacao-2024-1"));
	}

	private final String course, curriculum, courseName;
	private final int electiveHours, semesters;

	record Item(String code, String name, int hours, boolean activity, String activityType, boolean mandatory,
			Integer term) {
		// TCC e estágio entram num semestre; complementares e extensão correm ao longo do curso.
		boolean inTerm() {
			return !activity || activityType.equals("FINAL_PROJECT") || activityType.equals("INTERNSHIP");
		}
	}

	record Track(String slug, String name, Set<String> components) {
	}

	private final List<Item> items = new ArrayList<>();
	private final Map<String, List<String>> prerequisites = new LinkedHashMap<>();
	private final List<Track> tracks = new ArrayList<>();

	private MockupCurriculum(String course, String curriculum, String courseName, int electiveHours, int semesters) {
		this.course = course;
		this.curriculum = curriculum;
		this.courseName = courseName;
		this.electiveHours = electiveHours;
		this.semesters = semesters;
		Map<String, String[]> catalog = new LinkedHashMap<>();
		read("components.csv").forEach(r -> catalog.put(r[1], r));
		read("curriculum-components.csv").stream().filter(r -> r[2].equals(course) && r[3].equals(curriculum))
				.forEach(r -> {
					String[] c = catalog.get(r[4]);
					items.add(new Item(r[4], c[2], Integer.parseInt(c[3]), c[4].equals("ACTIVITY"), c[5],
							r[5].equals("MANDATORY"), !r[6].isBlank() ? Integer.parseInt(r[6]) : null));
				});
		read("prerequisites.csv").stream().filter(r -> r[2].equals(course) && r[3].equals(curriculum))
				.forEach(r -> prerequisites.computeIfAbsent(r[4], k -> new ArrayList<>()).add(r[5]));
		read("tracks.csv").stream().filter(r -> r[2].equals(course) && r[3].equals(curriculum))
				.forEach(r -> tracks.add(new Track(r[4], r[5], Set.of(r[7].split(" ")))));
	}

	public TranscriptPage page(String slug, List<String> doneCodes, Map<String, Integer> activityHours) {
		Set<String> done = Set.copyOf(doneCodes);
		String path = "/mockups/curricula/" + slug;
		Map<String, String> names = new LinkedHashMap<>();
		items.forEach(i -> names.put(i.code, i.name));

		List<TermSection> terms = new ArrayList<>();
		boolean opened = false;
		int lastTerm = items.stream().filter(i -> i.mandatory && !i.activity && i.term != null).mapToInt(Item::term).max().orElse(0);
		for (int t = 1; t <= lastTerm; t++) {
			int term = t;
			List<Item> inTerm = items.stream().filter(i -> i.mandatory && !i.activity && Integer.valueOf(term).equals(i.term)).toList();
			long checked = inTerm.stream().filter(i -> done.contains(i.code)).count();
			boolean complete = checked == inTerm.size();
			boolean open = !complete && !opened;
			opened |= open;
			terms.add(new TermSection("term-" + t, t + "º semestre", complete ? "✓ Concluído" : checked + " de " + inTerm.size(), open, complete,
					inTerm.stream().map(i -> check(i, done)).toList()));
		}

		List<Item> electiveItems = items.stream().filter(i -> !i.mandatory && !i.activity).toList();
		int electiveDone = electiveItems.stream().filter(i -> done.contains(i.code)).mapToInt(Item::hours).sum();
		TermSection electives = new TermSection("electives", "Optativas", hours(electiveDone) + " de " + hours(electiveHours),
				false, electiveDone >= electiveHours, electiveItems.stream().map(i -> check(i, done)).toList());

		List<Item> activityItems = items.stream().filter(i -> i.activity).toList();
		List<ActivityInput> activities = activityItems.stream().map(i -> new ActivityInput(i.code, i.name,
				"h." + i.code, activityHours.getOrDefault(i.code, 0),
				activityHours.containsKey(i.code) ? String.valueOf(activityHours.get(i.code)) : "", i.hours, "de " + hours(i.hours), "c-" + i.code)).toList();
		int activitiesRequired = activityItems.stream().mapToInt(Item::hours).sum();
		int activitiesDone = activities.stream().mapToInt(a -> Math.min(a.hours(), a.requiredHours())).sum();

		int mandatoryRequired = items.stream().filter(i -> i.mandatory && !i.activity).mapToInt(Item::hours).sum();
		int mandatoryDone = items.stream().filter(i -> i.mandatory && !i.activity && done.contains(i.code)).mapToInt(Item::hours).sum();
		int required = mandatoryRequired + electiveHours + activitiesRequired;
		int counted = mandatoryDone + Math.min(electiveDone, electiveHours) + activitiesDone;

		List<CoherenceAlert> alerts = new ArrayList<>();
		items.stream().filter(i -> done.contains(i.code)).forEach(i -> prerequisites.getOrDefault(i.code, List.of())
				.stream().filter(Predicate.not(done::contains)).forEach(p -> alerts.add(new CoherenceAlert(
						"Você marcou " + i.name + " sem " + names.getOrDefault(p, p) + ", que é pré-requisito.", "#c-" + i.code))));
		activities.stream().filter(a -> a.hours() > a.requiredHours()).forEach(a -> alerts.add(new CoherenceAlert(
				a.name() + ": " + hours(a.hours()) + " informadas, mas o curso exige " + hours(a.requiredHours()) + ".", "#" + a.anchor())));
		int lastMarked = 0;
		for (int t = 0; t < terms.size(); t++) {
			if (terms.get(t).components().stream().anyMatch(ComponentCheck::checked)) {
				lastMarked = t + 1;
			}
		}
		List<String> skipped = new ArrayList<>();
		for (int t = 0; t < lastMarked - 1; t++) {
			if (terms.get(t).components().stream().noneMatch(ComponentCheck::checked)) {
				skipped.add((t + 1) + "º");
			}
		}
		if (!skipped.isEmpty()) {
			String list = skipped.size() == 1 ? skipped.get(0)
					: String.join(", ", skipped.subList(0, skipped.size() - 1)) + " e do " + skipped.getLast();
			alerts.add(new CoherenceAlert("Você marcou cadeiras do " + lastMarked + "º semestre, mas nenhuma do "
					+ list + ".", "#term-" + skipped.get(0).replace("º", "")));
		}

		return new TranscriptPage(List.of(new Crumb("Início", "/mockups/home"),
				new Crumb("UFC", "/mockups/institutions/ufc"), new Crumb("Campus do Pici", "/mockups/institutions/ufc?campus=pici"),
				new Crumb(courseName, null)), courseName,
				"UFC · Campus do Pici · Bacharelado · Integral · 10 semestres · " + hours(required), curriculum,
				List.of(new CurriculumChoice("2015.1", "/mockups/curricula/ufc-pici-" + course + "-2015-1")),
				path, path + "/plan", terms.stream().filter(t -> !t.complete()).toList(),
				terms.stream().filter(TermSection::complete).toList(), doneSummary(terms), electives, activities, hours(activitiesDone) + " de " + hours(activitiesRequired),
				opened ? false : activitiesDone < activitiesRequired,
				counted * 100 / required, hours(counted) + " de " + hours(required),
				List.of(line("Obrigatórias", mandatoryDone, mandatoryRequired),
						line("Optativas", Math.min(electiveDone, electiveHours), electiveHours),
						line("Atividades", activitiesDone, activitiesRequired)),
				alerts, alerts.size() == 1 ? "1 aviso" : alerts.size() + " avisos", !alerts.isEmpty(),
				live(terms));
	}

	private static final List<Integer> HOUR_LIMITS = List.of(240, 320, 400, 480);
	private static final List<Integer> course_LIMITS = List.of(4, 5, 6, 7, 8);
	private static final int MAX_TERMS = 20;

	// O plano: semestre a semestre, as obrigatórias liberadas primeiro (pelo semestre sugerido), depois as
	// optativas (as da trilha antes) até fechar as horas de optativa, respeitando a carga escolhida.
	// skip = "CODIGO-N": adiar a cadeira no semestre N do plano.
	public PlanPage plan(String slug, List<String> doneCodes, Map<String, Integer> activityHours, String trackSlug,
			Integer hourLimit, Integer courseLimit, List<String> skips) {
		Set<String> done = Set.copyOf(doneCodes);
		Map<String, String> names = new LinkedHashMap<>();
		items.forEach(i -> names.put(i.code, i.name));
		Track track = tracks.stream().filter(t -> t.slug.equals(trackSlug)).findFirst().orElse(null);
		Set<String> trackCodes = track == null ? Set.of() : track.components;
		int hoursPerTerm = hourLimit != null && HOUR_LIMITS.contains(hourLimit) ? hourLimit : 400;
		Integer coursesPerTerm = courseLimit != null && course_LIMITS.contains(courseLimit) ? courseLimit : null;
		Set<String> skipped = skips == null ? Set.of() : Set.copyOf(skips);

		String path = "/mockups/curricula/" + slug;
		String planPath = path + "/plan";
		List<String> state = new ArrayList<>();
		doneCodes.forEach(c -> state.add("done=" + c));
		activityHours.forEach((c, h) -> state.add("h." + c + "=" + h));
		List<String> options = new ArrayList<>(state);
		if (track != null) {
			options.add("track=" + track.slug);
		}
		options.add("hours=" + hoursPerTerm);
		if (coursesPerTerm != null) {
			options.add("courses=" + coursesPerTerm);
		}
		skipped.forEach(k -> options.add("skip=" + k));

		// quanto falta de cada coisa
		int electiveDone = items.stream().filter(i -> !i.mandatory && !i.activity && done.contains(i.code)).mapToInt(Item::hours).sum();
		int electiveNeed = Math.max(0, electiveHours - electiveDone);
		Map<String, Integer> remainingHours = new LinkedHashMap<>();
		items.stream().filter(i -> i.mandatory).forEach(i -> {
			int left = i.activity ? Math.max(0, i.hours - activityHours.getOrDefault(i.code, 0)) : (done.contains(i.code) ? 0 : i.hours);
			if (left > 0) {
				remainingHours.put(i.code, left);
			}
		});
		int required = items.stream().filter(i -> i.mandatory).mapToInt(Item::hours).sum() + electiveHours;
		int missing = remainingHours.values().stream().mapToInt(Integer::intValue).sum() + electiveNeed;

		Comparator<Item> byTerm = Comparator.comparing((Item i) -> i.term == null ? 99 : i.term).thenComparing(Item::code);
		Set<String> have = new HashSet<>(done);
		Set<String> planned = new HashSet<>();
		List<PlanTerm> terms = new ArrayList<>();
		String warning = null;
		int[] start = startTerm();
		for (int n = 1; n <= MAX_TERMS; n++) {
			int term = n;
			List<Item> picked = new ArrayList<>();
			int load = 0;
			List<Item> mandatory = items.stream().filter(i -> i.mandatory && i.inTerm() && remainingHours.containsKey(i.code)
					&& !planned.contains(i.code)).sorted(byTerm).toList();
			for (Item i : mandatory) {
				int h = remainingHours.get(i.code);
				if (unlocked(i, have) && !skipped.contains(i.code + "-" + term) && load + h <= hoursPerTerm
						&& (coursesPerTerm == null || picked.size() < coursesPerTerm)) {
					picked.add(i);
					load += h;
				}
			}
			int electivePlanned = 0;
			List<Item> electives = items.stream().filter(i -> !i.mandatory && !i.activity && !done.contains(i.code)
					&& !planned.contains(i.code)).sorted(Comparator.comparing((Item i) -> !trackCodes.contains(i.code))
					.thenComparing(Item::code)).toList();
			for (Item i : electives) {
				if (electiveNeed - electivePlanned <= 0) {
					break;
				}
				if (unlocked(i, have) && !skipped.contains(i.code + "-" + term) && load + i.hours <= hoursPerTerm
						&& (coursesPerTerm == null || picked.size() < coursesPerTerm)) {
					picked.add(i);
					load += i.hours;
					electivePlanned += i.hours;
				}
			}
			boolean mandatoryLeft = remainingHours.keySet().stream().anyMatch(c -> !planned.contains(c)
					&& items.stream().anyMatch(i -> i.code.equals(c) && i.inTerm()));
			if (picked.isEmpty()) {
				if (mandatoryLeft || electiveNeed > 0) {
					List<String> stuck = mandatory.stream().map(Item::name).toList();
					warning = stuck.isEmpty() ? "Faltaram " + hours(electiveNeed) + " de optativas que não couberam no plano."
							: "O plano não fecha: " + String.join(", ", stuck) + " não pôde entrar (falta pré-requisito).";
				}
				break;
			}
			electiveNeed -= electivePlanned;
			List<PlanItem> planItems = new ArrayList<>();
			for (Item i : picked) {
				planned.add(i.code);
				int h = i.mandatory ? remainingHours.get(i.code) : i.hours;
				planItems.add(new PlanItem(i.code, i.name, hours(h), kind(i), trackCodes.contains(i.code),
						planPath + "?" + String.join("&", options) + "&skip=" + i.code + "-" + term));
			}
			have.addAll(picked.stream().map(Item::code).toList());
			terms.add(new PlanTerm(term + "º semestre · " + termLabel(start, term - 1),
					hours(load) + " · " + (picked.size() == 1 ? "1 cadeira" : picked.size() + " cadeiras"), planItems));
			if (n == MAX_TERMS) {
				warning = "O plano passou de " + MAX_TERMS + " semestres; aumente a carga por semestre.";
			}
		}

		List<PlanItem> ongoing = items.stream().filter(i -> i.mandatory && !i.inTerm() && remainingHours.containsKey(i.code))
				.map(i -> new PlanItem(i.code, i.name, "faltam " + hours(remainingHours.get(i.code)), kind(i), false, null)).toList();

		List<Item> open = items.stream().filter(i -> i.inTerm() && !done.contains(i.code)
				&& (i.mandatory ? remainingHours.containsKey(i.code) : true)).toList();
		List<PlanItem> available = open.stream().filter(i -> unlocked(i, done))
				.sorted(Comparator.comparing((Item i) -> i.mandatory ? 0 : trackCodes.contains(i.code) ? 1 : 2).thenComparing(byTerm))
				.map(i -> new PlanItem(i.code, i.name, hours(i.hours), kind(i), trackCodes.contains(i.code), null)).toList();
		List<BlockedItem> blocked = open.stream().filter(i -> !unlocked(i, done)).sorted(byTerm)
				.map(i -> new BlockedItem(i.code, i.name, "Falta: " + String.join(", ", prerequisites.get(i.code).stream()
						.filter(Predicate.not(done::contains)).map(c -> names.getOrDefault(c, c)).toList()))).toList();

		List<FilterOption> trackOptions = new ArrayList<>(List.of(new FilterOption("", "Nenhuma", track == null)));
		tracks.forEach(t -> trackOptions.add(new FilterOption(t.slug, t.name, t == track)));
		List<FilterOption> hourOptions = HOUR_LIMITS.stream().map(h -> new FilterOption(String.valueOf(h), "até " + hours(h), h == hoursPerTerm)).toList();
		List<FilterOption> courseOptions = new ArrayList<>(List.of(new FilterOption("", "Sem limite", coursesPerTerm == null)));
		course_LIMITS.forEach(c -> courseOptions.add(new FilterOption(String.valueOf(c), "até " + c + " cadeiras", c.equals(coursesPerTerm))));
		List<HiddenField> hidden = new ArrayList<>();
		doneCodes.forEach(c -> hidden.add(new HiddenField("done", c)));
		activityHours.forEach((c, h) -> hidden.add(new HiddenField("h." + c, String.valueOf(h))));
		skipped.forEach(k -> hidden.add(new HiddenField("skip", k)));

		int percent = (required - missing) * 100 / required;
		String graduation = terms.isEmpty() ? "Você já cumpriu tudo" : "Formatura prevista: " + terms.size() + " semestres";
		String date = terms.isEmpty() ? "" : "Começando em " + termLabel(start, 0) + ", termina em " + termLabel(start, terms.size() - 1) + ".";
		return new PlanPage(List.of(new Crumb("Início", "/mockups/home"), new Crumb("UFC", "/mockups/institutions/ufc"),
				new Crumb("Campus do Pici", "/mockups/institutions/ufc?campus=pici"),
				new Crumb(courseName, path + (state.isEmpty() ? "" : "?" + String.join("&", state))),
				new Crumb("Plano", null)), courseName,
				"UFC · Campus do Pici · Estrutura " + curriculum, planPath,
				path + (state.isEmpty() ? "" : "?" + String.join("&", state)),
				"Faltam " + hours(missing), percent, hours(required - missing) + " de " + hours(required) + " (" + percent + "%)",
				graduation, date, warning, trackOptions, hourOptions, courseOptions, hidden, terms, ongoing, !ongoing.isEmpty(),
				available, available.size() + " cadeiras", blocked, blocked.size() + " cadeiras",
				courseName, "UFC · Campus do Pici · Estrutura " + curriculum,
				percent + "% concluído · " + (terms.isEmpty() ? "pronto para se formar" : "formatura em " + terms.size()
						+ " semestres (" + termLabel(start, terms.size() - 1) + ")") + (track == null ? "" : " · trilha " + track.name));
	}

	private boolean unlocked(Item i, Set<String> have) {
		return have.containsAll(prerequisites.getOrDefault(i.code, List.of()));
	}

	private static String kind(Item i) {
		return i.activity ? "Atividade" : i.mandatory ? "Obrigatória" : "Optativa";
	}

	// Primeiro semestre do plano: o próximo semestre letivo (dezembro de 2026 → 2027.1).
	private static int[] startTerm() {
		LocalDate today = LocalDate.now();
		return today.getMonthValue() <= 6 ? new int[] { today.getYear(), 2 } : new int[] { today.getYear() + 1, 1 };
	}

	private static String termLabel(int[] start, int offset) {
		int index = (start[1] - 1) + offset;
		return (start[0] + index / 2) + "." + (index % 2 + 1);
	}

	// "1º e 2º semestres" (os semestres já completos, agrupados no topo da matriz)
	private static String doneSummary(List<TermSection> terms) {
		List<String> done = terms.stream().filter(TermSection::complete).map(t -> t.title().replace(" semestre", "")).toList();
		if (done.isEmpty()) {
			return "";
		}
		String list = done.size() == 1 ? done.get(0)
				: String.join(", ", done.subList(0, done.size() - 1)) + " e " + done.getLast();
		return list + (done.size() == 1 ? " semestre" : " semestres");
	}

	private static String live(List<TermSection> terms) {
		List<String> selectors = new ArrayList<>(List.of("#mobile-bar", "#count-electives", "#count-activities"));
		terms.forEach(t -> selectors.add("#count-" + t.anchor()));
		return String.join(",", selectors);
	}

	private static ComponentCheck check(Item i, Set<String> done) {
		return new ComponentCheck(i.code, i.name, hours(i.hours), plain(i.name + " " + i.code), "c-" + i.code,
				done.contains(i.code));
	}

	private static ProgressLine line(String label, int done, int required) {
		return new ProgressLine(label, hours(done) + " de " + hours(required), required == 0 ? 100 : done * 100 / required);
	}

	static String hours(int h) {
		return String.format("%,d", h).replace(',', '.') + " h";
	}

	private static String plain(String text) {
		return Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase();
	}

	private static String[] pad(String[] row) {
		String[] padded = Arrays.copyOf(row, Math.max(row.length, 7));
		Arrays.setAll(padded, i -> padded[i] == null ? "" : padded[i]);
		return padded;
	}

	private static List<String[]> read(String file) {
		try (var reader = new BufferedReader(new InputStreamReader(new ClassPathResource("seed/" + file).getInputStream(),
				StandardCharsets.UTF_8))) {
			return reader.lines().filter(l -> !l.startsWith("#") && !l.isBlank()).skip(1)
					.map(l -> l.split(";", -1)).map(MockupCurriculum::pad).toList();
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}
