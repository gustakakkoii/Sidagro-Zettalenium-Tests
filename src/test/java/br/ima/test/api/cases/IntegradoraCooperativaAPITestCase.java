package br.ima.test.api.cases;

import static br.zettalenium.test.core.BasicRest.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;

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

public class IntegradoraCooperativaAPITestCase extends IMAAPITestCase {
	private static final Logger LOGGER = LogManager.getLogger(IntegradoraCooperativaAPITestCase.class);

	protected final static String API_PATH = "/integradoracooperativa";
	protected final static String FILE_PATH = "integradoracooperativa/";

	@SafeVarargs
	public static JSONObject novo(JSONObject integradoraCooperativa, Pair<String,Object>... others) {
		LOGGER.trace("Caso 'others' seja diferente de null, sobrescreve o JSON.");
		TestUtils.applyOverrides(integradoraCooperativa, others);

		LOGGER.trace("Salva uma nova Integradora/Cooperativa.");
		return post(API_PATH, 201, integradoraCooperativa, JSONObject.class);
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Método que busca todos e confere se o busca individual retorna os mesmos resultados",
			createdAt = "07/07/2025")
	@CleanIgnored
	public void testFluxoFindAllAndCheck() {
		LOGGER.trace("Busca todas as integradora/cooperativas de uma só vez e depois busca uma a uma. Deve vir os mesmos dados");
		super.testFluxoFindAllAndCheck(API_PATH, Optional.of("content"));
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Testa o fluxo completo de criação, consulta e edição de uma integradora, garantindo que as alterações sejam persistidas e retornadas corretamente pela API.",
			createdAt = "07/07/2025",
			sprint = 4,
			cards = {635, 638, 636, 792, 628})
	@Clean({"IntegradoraCooperativa:56516684000133"})
	public void testFluxoSimples() {
		LOGGER.trace("Salva uma nova integradora");
		JSONObject integradora = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		JSONObject resultCreate = novo(integradora);
		Integer createdId = resultCreate.optInt("id");
		LOGGER.debug("Created Id: {}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Busca e verifica os dados");
		JSONObject expectedResult = TestUtils.jsonFromFile(FILE_PATH + "create-result.json");
		expectedResult.put("id", createdId);
		this.assertJsonContains(get(API_PATH + "/" + createdId, 200, null, JSONObject.class), expectedResult);

		LOGGER.trace("Edita dados da integradora e verifica se a edição foi feita como esperado.");
		resultCreate.put("status", "INATIVO");

		JSONObject resultPut = put(API_PATH + "/" + createdId, 202, resultCreate, JSONObject.class);
		expectedResult.put("version", 1);
		expectedResult.put("status", "INATIVO");
		this.assertJsonContains(resultPut, expectedResult);
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida a criação de uma nova integradora e em seguida testa a tentativa de cadastro duplicado, garantindo que o sistema retorna erro.",
			createdAt = "07/07/2025",
			sprint = 4)
	@Clean({"IntegradoraCooperativa:56516684000133"})
	public void testCriacaoDuplicada() {
		LOGGER.trace("Cria uma nova integradora");
		JSONObject integradora = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		JSONObject resultCreate = novo(integradora);
		Integer createdId = resultCreate.optInt("id");
		assertNotNull(createdId);
		LOGGER.debug("Integradora criada com ID: {}", createdId);

		LOGGER.trace("Tenta criar a mesma integradora novamente e espera erro de duplicidade (409)");
		post(API_PATH, 409, integradora, JSONObject.class);
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida a edição dos dados de endereço de uma integradora, verificando se as alterações são aplicadas corretamente e retornadas pela API.",
			createdAt = "07/07/2025",
			sprint = 4,
			cards = {1059})
	@Clean({"IntegradoraCooperativa:56516684000133"})
	public void testEditarendereco() {
		LOGGER.trace("Salva uma nova integradora");
		JSONObject integradora = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		JSONObject resultCreate = novo(integradora);
		Integer createdId = resultCreate.optInt("id");
		LOGGER.debug("Created Id: {}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Edita dados da integradora e verifica se a edição foi feita como esperado.");
		resultCreate.getJSONObject("endereco").put("zona", "URBANA");
		resultCreate.getJSONObject("endereco").put("numero", "20");
		resultCreate.getJSONObject("endereco").put("bairro", "Nogueiras");
		resultCreate.getJSONObject("endereco").put("endereco", "Rua Claudio");
		resultCreate.getJSONObject("endereco").put("cep", "35488000");

		JSONObject resultPut = put(API_PATH + "/" + createdId, 202, resultCreate, JSONObject.class);
		resultCreate.put("version", 1);
		resultCreate.getJSONObject("endereco").put("version", 1);
		resultPut.getJSONObject("endereco").remove("id");
		resultCreate.getJSONObject("endereco").remove("id");
		resultCreate.getJSONObject("endereco").put("version", 1);
		this.assertJsonContains(resultPut, resultCreate);
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Verifica se o sistema valida corretamente o CEP ao criar uma integradora, retornando erro quando o CEP informado é inválido.",
			createdAt = "14/08/2025",
			sprint = 4,
			cards = {1140})
	@Clean({"IntegradoraCooperativa:56516684000133"})
	public void testValidacaoCep() {
		LOGGER.trace("Salva uma nova integradora com cep inválido e espera que o sistema retorne erro");
		JSONObject integradora = TestUtils.jsonFromFile(FILE_PATH + "create-zona-urbana.json");
		integradora.getJSONObject("endereco").put("cep", 12345000);
		String errorMessage = post(API_PATH, 404, integradora, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, "Endereço não encontrado para o cep:");
	}
}