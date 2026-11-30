package br.ufc.courseplanner.model.support;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import br.ufc.courseplanner.model.AllOfRequirement;
import br.ufc.courseplanner.model.AnyOfRequirement;
import br.ufc.courseplanner.model.ComponentRequirement;
import br.ufc.courseplanner.model.Requirement;

// expressão := termo ("OU" termo)* ; termo := fator ("E" fator)* ; fator := "(" expressão ")" | CÓDIGO
public class RequirementParser {
	private static final Pattern TOKEN = Pattern.compile("\\(|\\)|[A-Za-z0-9]+");

	private final String expression;
	private final List<String> tokens = new ArrayList<>();
	private int position;

	public RequirementParser(String expression) {
		this.expression = expression;
		Matcher matcher = TOKEN.matcher(expression);
		while (matcher.find()) {
			tokens.add(matcher.group());
		}
	}

	public Requirement parse() {
		Requirement requirement = parseOr();
		if (position < tokens.size()) {
			throw error("sobrou \"" + tokens.get(position) + "\"");
		}
		return requirement;
	}

	private Requirement parseOr() {
		List<Requirement> options = new ArrayList<>(List.of(parseAnd()));
		while (accept("OU")) {
			options.add(parseAnd());
		}
		return options.size() == 1 ? options.getFirst() : new AnyOfRequirement(options);
	}

	private Requirement parseAnd() {
		List<Requirement> parts = new ArrayList<>(List.of(parseFactor()));
		while (accept("E")) {
			parts.add(parseFactor());
		}
		return parts.size() == 1 ? parts.getFirst() : new AllOfRequirement(parts);
	}

	private Requirement parseFactor() {
		if (accept("(")) {
			Requirement inner = parseOr();
			if (!accept(")")) {
				throw error("faltou fechar o parêntese");
			}
			return inner;
		}
		if (position >= tokens.size()) {
			throw error("terminou antes da hora");
		}
		String token = tokens.get(position);
		if (token.equals(")") || token.equalsIgnoreCase("E") || token.equalsIgnoreCase("OU")) {
			throw error("esperava um código e veio \"" + token + "\"");
		}
		position++;
		return new ComponentRequirement(token.toUpperCase());
	}

	private boolean accept(String expected) {
		if (position < tokens.size() && tokens.get(position).equalsIgnoreCase(expected)) {
			position++;
			return true;
		}
		return false;
	}

	private IllegalArgumentException error(String detail) {
		return new IllegalArgumentException("Expressão de requisito inválida: \"" + expression + "\" (" + detail + ")");
	}
}
