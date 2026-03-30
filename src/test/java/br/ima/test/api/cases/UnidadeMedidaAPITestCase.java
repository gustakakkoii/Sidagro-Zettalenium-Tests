package br.ima.test.api.cases;

import static br.zettalenium.test.core.BasicRest.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.testng.Assert.assertNotEquals;
import static org.testng.Assert.assertTrue;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONObject;
import org.testng.annotations.Test;

import br.ima.test.api.IMAAPITestCase;
import br.zettalenium.test.core.TestUtils;
import br.zettalenium.test.core.db.Clean;
import br.zettalenium.test.core.db.CleanIgnored;
import br.zettalenium.test.core.documentation.ZettaTest;

public class UnidadeMedidaAPITestCase extends IMAAPITestCase {
	private static final Logger LOGGER = LogManager.getLogger(UnidadeMedidaAPITestCase.class);

	public final static String API_PATH = "/unidademedida";
	public final static String FILE_PATH = "unidademedida/";

	@SafeVarargs
	public static JSONObject novo(JSONObject unidadeMedida, Pair<String,Object>... others) {
		LOGGER.trace("Caso 'others' seja diferente de null, sobrescreve o JSON.");
		TestUtils.applyOverrides(unidadeMedida, others);

		LOGGER.trace("Salva uma nova Unidade de Medida.");
		return post(API_PATH, 201, unidadeMedida, JSONObject.class);
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Verifica se a busca por id retorna os mesmos resultados da busca por todos os registros.",
			createdAt = "11/11/2025",
			sprint = 8)
	@CleanIgnored
	public void testFluxoFindAllAndCheck() {
		LOGGER.trace("Busca todas as unidades de medida de uma só vez e depois busca um a um. Esperando os mesmos dados");
		super.testFluxoFindAllAndCheck(API_PATH, Optional.of("content"));
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Verifica o fluxo completo de criação, consulta e edição de uma unidade de medida, garantindo que os dados sejam atualizados conforme o esperado.",
			createdAt = "11/11/2025",
			sprint = 8,
			cards = {2545, 2549, 2567, 2574, 2577})
	@Clean({"UnidadeMedida:Quilograma"})
	public void testFluxoSimples() {
		LOGGER.trace("Salva uma nova Unidade de Medida");
		JSONObject unidadeMedida = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		JSONObject resultCreate = novo(unidadeMedida);
		Integer createdId = resultCreate.optInt("id");
		LOGGER.debug("Unidade de Medida criada com ID: {}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Busca e verifica os dados");
		JSONObject expectedResult = TestUtils.jsonFromFile(FILE_PATH + "create-result.json");
		expectedResult.put("id", createdId);
		this.assertJsonContains(get(API_PATH + "/" + createdId, 200, null, JSONObject.class), expectedResult);

		LOGGER.trace("Edita dados da Unidade de Medida e verifica se a edição foi feita como esperado.");
		resultCreate.put("descricao", "Descrição editada");
		JSONObject resultPut = put(API_PATH + "/" + createdId, 202, resultCreate, JSONObject.class);
		expectedResult.put("version", 1);
		expectedResult.put("descricao", "Descrição editada");
		this.assertJsonContains(resultPut, expectedResult);
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Verifica se o sistema impede a criação de registros duplicados",
			createdAt = "11/11/2025",
			sprint = 8,
			cards = {2537})
	@Clean({"UnidadeMedida:Quilograma"})
	public void testCriacaoDuplicada() {
		LOGGER.trace("Salva uma nova Unidade de Medida");
		JSONObject unidadeMedida = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		JSONObject resultCreate = novo(unidadeMedida);
		Integer createdId = resultCreate.optInt("id");
		assertNotNull(createdId);
		LOGGER.debug("Unidade de Medida criada com ID: {}", createdId);

		LOGGER.trace("Tenta criar a mesma Unidade de Medida e espera erro de duplicidade");
		String errorMessage = post(API_PATH, 409, unidadeMedida, JSONObject.class).getString("message");
		this.assertContainsOrER(errorMessage, String.format("Já existe uma Unidade de Medida cadastrada com o nome: %s", unidadeMedida.getString("nome")));
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Verifica os campos obrigatórios do cadastro de Unidade de Medida",
			createdAt = "11/11/2025",
			sprint = 8,
			cards = {2545, 2589})
	@Clean({"UnidadeMedida:Quilograma"})
	public void testSemCampoObrigatorio() {
		LOGGER.trace("Tenta criar uma Unidade de Medida sem o Tipo de Unidade de Medida");
		JSONObject unidadeMedida = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		unidadeMedida.remove("categoriaAgroList");
		String errorMessage = post(API_PATH, 400, unidadeMedida, JSONObject.class).getJSONArray("errors").getJSONObject(0).getString("message");
		assertContainsOrER(errorMessage, "A lista categorias não pode ser vazia");

		LOGGER.trace("Tenta criar uma Unidade de Medida sem nome");
		JSONObject nome = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		nome.remove("nome");
		String errorMessage2 = post(API_PATH, 400, nome, JSONObject.class).getJSONArray("errors").getJSONObject(0).getString("message");
		assertContainsOrER(errorMessage2, "O campo nome é obrigatório");

		LOGGER.trace("Tenta criar uma Unidade de Medida sem Descrição");
		JSONObject unidadeMedida3 = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		unidadeMedida3.remove("descricao");
		String errorMessage3 = post(API_PATH, 400, unidadeMedida3, JSONObject.class).getJSONArray("errors").getJSONObject(0).getString("message");
		assertContainsOrER(errorMessage3, "O campo descricao é obrigatório");
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Verifica o limite de caracteres dos campos Nome e Descrição",
			createdAt = "19/11/2025",
			sprint = 8,
			cards = {2589, 2590})
	@Clean({"UnidadeMedida:Quilograma"})
	public void testTamanhoMaximoCampos() {
		LOGGER.trace("Tenta criar uma Unidade de Medida com nome acima de 255 caracteres");
		JSONObject unidadeMedida = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		unidadeMedida.put("nome", TestUtils.randomString(256));
		String errorMessage = post(API_PATH, 400, unidadeMedida, JSONObject.class).getJSONArray("errors").getJSONObject(0).getString("message");
		assertContainsOrER(errorMessage, "O campo nome deve ter entre 0 e 255 caracteres");

		LOGGER.trace("Tenta criar uma Unidade de Medida com Descrição acima de 255 caracteres");
		JSONObject unidadeMedida2 = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		unidadeMedida2.put("descricao", TestUtils.randomString(256));
		String errorMessage2 = post(API_PATH, 400, unidadeMedida2, JSONObject.class).getJSONArray("errors").getJSONObject(0).getString("message");
		assertContainsOrER(errorMessage2, "O campo descrição deve ter entre 0 e 255 caracteres");

		LOGGER.trace("Tenta criar com exatamente 255 caracteres (deve funcionar)");
		JSONObject unidadeMedida3 = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		unidadeMedida3.put("descricao", TestUtils.randomString(255));
		post(API_PATH, 201, unidadeMedida3, JSONObject.class);
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Verifica se o campo lastModifiedDate é retornado corretamente após a edição de uma Unidade de Medida",
			createdAt = "12/11/2025",
			sprint = 8,
			cards = {2549})
	@Clean({"UnidadeMedida:Quilograma"})
	public void testLastModifiedDateAposEdicao() {
		LOGGER.trace("Cria uma nova Unidade de Medida para verificar atualização de lastModifiedDate");
		JSONObject unidadeMedida = TestUtils.jsonFromFile(FILE_PATH + "create.json");

		LOGGER.trace("Salva uma nova Unidade de Medida");
		JSONObject resultCreate = novo(unidadeMedida);
		Integer createdId = resultCreate.optInt("id");
		assertNotNull(createdId);

		String lastModifiedAntes = resultCreate.optString("lastModifiedDate", null);
		assertNotNull(lastModifiedAntes);

		LOGGER.trace("Edita a Unidade de Medida criada e salva novamente");
		resultCreate.put("descrição", "Descrição editada"); /*verificar nome do campo*/
		JSONObject resultPut = put(API_PATH + "/" + createdId, 202, resultCreate, JSONObject.class);
		assertNotNull(resultPut);

		String lastModifiedDepois = resultPut.optString("lastModifiedDate", null);
		assertNotNull(lastModifiedDepois);

		LOGGER.trace("Valida se o campo lastModifiedDate foi alterado após a edição");
		assertNotEquals(lastModifiedAntes, lastModifiedDepois);

		LOGGER.trace("Verifica se a data e hora de modificação é recente");
		LocalDateTime dataRetornada = LocalDateTime.parse(lastModifiedDepois);
		LocalDateTime agora = LocalDateTime.now();
		Duration diferenca = Duration.between(dataRetornada, agora).abs();
		assertTrue(diferenca.toMinutes() < 1);
	}
}
