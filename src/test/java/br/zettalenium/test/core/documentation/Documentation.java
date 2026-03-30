package br.zettalenium.test.core.documentation;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.util.Strings;
import org.reflections.Reflections;

import br.ima.test.api.IMAAPITestCase;
import br.ima.test.web.IMAWebTestCase;
import br.zettalenium.test.core.TestUtils;

/**
 * Classe executável que gera o arquivo HTML de documentação dos testes.
 * Pode filtrar por sprints.
 *
 * Exemplos:
 *   java Documentation        -> gera todas as sprints
 *   java Documentation 1      -> gera apenas sprint 1
 *   java Documentation 1,2,3  -> gera sprints 1, 2 e 3
 *
 * @author Terra e Joao
 */
public class Documentation {
	private final static Logger LOGGER = LogManager.getLogger(Documentation.class);
	private static final String HTML_OUT_FILENAME = "documentation.html";

	private static final String FLAG_MENU_API = "<!-- #menuAPI -->";
	private static final String FLAG_MENU_WEB = "<!-- #menuWEB -->";
	private static final String FLAG_ENTRIES_API = "<!-- #entriesAPI -->";
	private static final String FLAG_ENTRIES_WEB = "<!-- #entriesWEB -->";
	private static final String FLAG_TOTAL_TESTES_API = "<!-- #totalTestesAPI -->";
	private static final String FLAG_TOTAL_TESTES_WEB = "<!-- #totalTestesWEB -->";
	private static final String FLAG_HEADER_INFO = "<!-- #headerInfo -->";

	public static void main(String[] args) {
		final Set<Integer> sprintFilter = new HashSet<>();
		boolean filterBySprint = false;
		String headerInfo = "";

		if (args.length > 0 && !args[0].trim().isEmpty()) {
			String sprintArg = args[0].trim().toLowerCase(Locale.ROOT);
			String[] parts = sprintArg.split(",");

			for (String p : parts) {
				if (!p.trim().isEmpty()) {
					sprintFilter.add(Integer.parseInt(p.trim()));
				}
			}
			filterBySprint = true;
			LOGGER.trace("Gerando documentação para sprint(s): " + sprintFilter);
		} else {
			LOGGER.trace("Nenhuma sprint informada — gerando documentação completa (todas as sprints).");
		}

		StringBuilder html = new StringBuilder(TestUtils.readTextFile(TestUtils.RESOURCE_FOLDER + "/base.html"));

		final StringBuilder menuAPI = new StringBuilder();
		final StringBuilder entriesAPI = new StringBuilder();
		int totalAPI = find("br.ima.test.api.cases", IMAAPITestCase.class, menuAPI, entriesAPI, sprintFilter, filterBySprint);

		final StringBuilder menuWEB = new StringBuilder();
		final StringBuilder entriesWEB = new StringBuilder();
		int totalWEB = find("br.ima.test.web.cases", IMAWebTestCase.class, menuWEB, entriesWEB, sprintFilter, filterBySprint);

		if (filterBySprint) {
			headerInfo = "<h1>Testes Funcionais Automatizados Sprint(s): " + sprintFilter + "</h1>";
		} else {
			headerInfo = "<h1>Inclui todas as sprints</h1>";
		}
		headerInfo += "<br/><p><small>Relatório gerado em: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) + "</small></p>";

		String htmlResult = html.toString()
				.replace(FLAG_HEADER_INFO, headerInfo)
				.replace(FLAG_MENU_API, menuAPI.toString())
				.replace(FLAG_ENTRIES_API, entriesAPI.toString())
				.replace(FLAG_TOTAL_TESTES_API, String.valueOf(totalAPI))
				.replace(FLAG_MENU_WEB, menuWEB.toString())
				.replace(FLAG_ENTRIES_WEB, entriesWEB.toString())
				.replace(FLAG_TOTAL_TESTES_WEB, String.valueOf(totalWEB));

		TestUtils.writeTextFile(HTML_OUT_FILENAME, htmlResult);
		LOGGER.trace("Relatório gerado: " + HTML_OUT_FILENAME);
	}

	private static <T> int find(final String packageRoot, final Class<T> baseClazz, StringBuilder menu,
								StringBuilder entries, final Set<Integer> sprintFilter, boolean filterBySprint) {
		Reflections reflections = new Reflections(packageRoot);
		Set<Class<? extends T>> allClasses = reflections.getSubTypesOf(baseClazz);
		int total = 0;

		for (Class<? extends T> clazz : allClasses) {
			Method[] methods = clazz.getDeclaredMethods();

			List<Method> sprintMethods = Arrays.stream(methods)
					.filter(m -> {
						ZettaTest ann = m.getAnnotation(ZettaTest.class);
						if (ann == null) return false;
						if (!filterBySprint) return true; // mostra todas as sprints
						return sprintFilter.contains(ann.sprint());
					})
					.filter(m -> Modifier.isPublic(m.getModifiers()) && !Modifier.isStatic(m.getModifiers()))
					.sorted(Comparator.comparing(Method::getName))
					.toList();

			if (sprintMethods.isEmpty()) continue;

			menu.append("<li><a class='dropdown-item' href='#").append(clazz.getSimpleName()).append("'>")
					.append(clazz.getSimpleName()).append("</a></li>");

			entries.append("<div style='margin-top:3%; text-align:justify;'>");
			entries.append("<h2 id='").append(clazz.getSimpleName()).append("'><a name='")
					.append(clazz.getSimpleName()).append("'>").append(clazz.getSimpleName()).append("</a></h2>");

			for (Method m : sprintMethods) {
				ZettaTest test = m.getAnnotation(ZettaTest.class);
				if (test == null) continue;
				total++;

				entries.append("<strong>").append(m.getName()).append("</strong><br/>");
				entries.append("<ul>");
				entries.append("<li class='paper'>Sprint: <i>").append(test.sprint()).append("</i></li>");
				entries.append("<li class='paper'>Testador: <i>").append(test.qaAnalyst()).append("</i></li>");
				entries.append("<li class='paper'>Criado em: <i>").append(test.createdAt()).append("</i></li>");
				if (Strings.isNotBlank(test.lastRevisedAt())) {
					entries.append("<li class='paper'>Revisado em: <i>").append(test.lastRevisedAt()).append("</i></li>");
				}
				entries.append("<li class='paper'>Descrição: <i>").append(test.description()).append("</i></li>");
				if (test.cards().length > 0) {
					entries.append("<li class='paper'>Cards: <i>")
							.append(TestUtils.formatListWithAnd(
									Arrays.stream(test.cards()).mapToObj(String::valueOf).collect(Collectors.toList())))
							.append("</i></li>");
				}
				if (Strings.isNotBlank(test.notes())) {
					entries.append("<li class='paper' style='color: red;'>Anotações: <i>")
							.append(test.notes()).append("</i></li>");
				}
				entries.append("</ul>");
			}

			entries.append("</div>");
		}
		return total;
	}
}