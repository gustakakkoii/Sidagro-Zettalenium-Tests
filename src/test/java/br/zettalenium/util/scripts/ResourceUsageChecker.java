package br.zettalenium.util.scripts;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.logging.*;
import java.util.logging.Formatter;

public class ResourceUsageChecker {

	private static final Logger LOGGER = Logger.getLogger(ResourceUsageChecker.class.getName());

	public static void main(String[] args) throws IOException {
		configureLogger();

		Path projectRoot = Paths.get("").toAbsolutePath();
		Path resRoot = projectRoot.resolve("src/test/resources");

		Path queriesDir = resRoot.resolve("queries");
		Path jsonDir1 = resRoot.resolve("json");
		Path jsonDir2 = resRoot.resolve("rest");
		Path codeDir = projectRoot.resolve("src/test/java/br/ima/test");

		LOGGER.info("------------------------------------------------------------");
		LOGGER.info("  INICIANDO ANÁLISE DE USO DE RECURSOS (SQL / JSON)");
		LOGGER.info("------------------------------------------------------------");

		List<Path> resources = new ArrayList<>();

		LOGGER.info("> Coletando arquivos SQL e JSON...\n");

		collectResources(queriesDir, resources, ".sql");
		collectResources(jsonDir1, resources, ".json");
		collectResources(jsonDir2, resources, ".json");

		LOGGER.info("> Total de arquivos encontrados: " + resources.size() + "\n");

		LOGGER.info("> Verificando uso no código...\n");

		Map<Path, Boolean> usageMap = checkUsage(resources, codeDir, resRoot);

		LOGGER.info("============================================================");
		LOGGER.info("                       ARQUIVOS USADOS");
		LOGGER.info("============================================================");

		usageMap.entrySet().stream().filter(Map.Entry::getValue).forEach(e -> LOGGER.info("  - " + e.getKey()));

		LOGGER.info("\n============================================================");
		LOGGER.info("                   ARQUIVOS NÃO UTILIZADOS");
		LOGGER.info("============================================================");

		usageMap.entrySet().stream().filter(e -> !e.getValue()).forEach(e -> LOGGER.info("  - " + e.getKey()));

		LOGGER.info("\nProcesso concluído.\n");
	}

	private static void collectResources(Path root, List<Path> list, String extension) throws IOException {

		if (!Files.exists(root)) {
			LOGGER.info("Diretório não encontrado: " + root);
			return;
		}

		LOGGER.info("Lendo: " + root);

		Files.walkFileTree(root, new SimpleFileVisitor<>() {
			@Override
			public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {

				String fileName = file.getFileName().toString();

				if (extension.equals(".sql") && fileName.contains("-clean")) {
					return FileVisitResult.CONTINUE;
				}

				if (fileName.endsWith(extension)) {
					list.add(file);
				}

				return FileVisitResult.CONTINUE;
			}
		});

		LOGGER.info("OK");
	}

	private static Map<Path, Boolean> checkUsage(List<Path> resources, Path codeDir, Path resRoot) throws IOException {
		List<String> codeFiles = new ArrayList<>();

		Files.walkFileTree(codeDir, new SimpleFileVisitor<>() {
			@Override
			public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
				if (file.getFileName().toString().endsWith(".java")) {
					try {
						codeFiles.add(Files.readString(file));
					} catch (IOException e) {
						LOGGER.log(Level.WARNING, "Erro lendo arquivo: " + file, e);
					}
				}
				return FileVisitResult.CONTINUE;
			}
		});

		Map<Path, Boolean> map = new LinkedHashMap<>();

		for (Path resource : resources) {
			String fileName = resource.getFileName().toString();
			String nameNoExt = fileName.contains(".") ? fileName.substring(0, fileName.lastIndexOf(".")) : fileName;
			String relativeToRes = resRoot.relativize(resource).toString().replace("\\", "/");

			boolean used = codeFiles.stream().anyMatch(content -> content.contains(fileName)
					|| content.contains(nameNoExt) || content.contains(relativeToRes));

			map.put(Paths.get(relativeToRes), used);
		}

		return map;
	}

	private static void configureLogger() {
		Logger root = Logger.getLogger("");
		Handler console = root.getHandlers()[0];

		console.setFormatter(new Formatter() {
			public String format(LogRecord r) {
				return r.getMessage() + System.lineSeparator();
			}
		});

		root.setLevel(Level.INFO);
		console.setLevel(Level.ALL);
	}
}
