package br.ufc.courseplanner.config.support;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.core.io.ClassPathResource;

/**
 * Lê um CSV do seed (src/main/resources/seed): separador ponto e vírgula (os nomes têm vírgula),
 * linhas começando com "#" são comentários e a primeira linha útil é o cabeçalho.
 * Cada linha vira um mapa coluna → valor; campo vazio vira string vazia.
 */
public final class CsvFile {

	private static final String SEPARATOR = ";";

	private CsvFile() {
	}

	public static List<Map<String, String>> read(String path) {
		List<String> lines = lines(path);
		if (lines.isEmpty()) {
			return List.of();
		}
		String[] header = lines.getFirst().split(SEPARATOR, -1);
		List<Map<String, String>> rows = new ArrayList<>();
		for (int i = 1; i < lines.size(); i++) {
			String[] values = lines.get(i).split(SEPARATOR, -1);
			if (values.length != header.length) {
				throw new IllegalStateException("%s: a linha \"%s\" tem %d colunas, o cabeçalho tem %d"
						.formatted(path, lines.get(i), values.length, header.length));
			}
			Map<String, String> row = new LinkedHashMap<>();
			for (int column = 0; column < header.length; column++) {
				row.put(header[column].trim(), values[column].trim());
			}
			rows.add(row);
		}
		return rows;
	}

	private static List<String> lines(String path) {
		try (var input = new ClassPathResource(path).getInputStream()) {
			return new String(input.readAllBytes(), StandardCharsets.UTF_8).lines()
					.filter(line -> !line.isBlank() && !line.startsWith("#"))
					.toList();
		} catch (IOException e) {
			throw new UncheckedIOException("Não foi possível ler o seed " + path, e);
		}
	}
}
