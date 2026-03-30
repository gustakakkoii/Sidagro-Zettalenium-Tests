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

public class PragaAPITestCase extends IMAAPITestCase{
	private static final Logger LOGGER = LogManager.getLogger(PragaAPITestCase.class);

	public final static String API_PATH = "/praga";
	public final static String FILE_PATH = "praga/";

	@SafeVarargs
	public static JSONObject novo(JSONObject praga, Pair<String,Object>... others) {
		LOGGER.trace("Caso 'others' seja diferente de null, sobrescreve o JSON.");
		TestUtils.applyOverrides(praga, others);

		LOGGER.trace("Salva uma nova Praga.");
		return post(API_PATH, 201, praga, JSONObject.class);
	}


	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinicius Pereira",
			description = "Método que busca todos e confere se o busca individual retorna os mesmos resultados",
			createdAt = "25/09/2025",
			sprint = 6)
	@CleanIgnored
	public void testFluxoFindAllAndCheck() {
		LOGGER.trace("Busca todas as pragas de uma só vez e depois busca uma a uma. Deve vir os mesmos dados");
		super.testFluxoFindAllAndCheck(API_PATH, Optional.of("content"));
	}


	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinicius Pereira",
			description = "Valida o fluxo básico de criação, consulta e edição de uma praga, garantindo que os dados sejam salvos e atualizados corretamente",
			createdAt = "25/09/2025",
			sprint = 6)
	@Clean({"praga:ExemplariusPragus"})
	public void testFluxoSimples() {
		LOGGER.trace("Salva uma nova praga");
		JSONObject praga = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		JSONObject resultCreate = post(API_PATH, 201, praga, JSONObject.class);
		Integer createdId = resultCreate.optInt("id");
		LOGGER.debug("Created Id: {}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Busca e verifica os dados");
		JSONObject expectedResult = TestUtils.jsonFromFile(FILE_PATH + "create-result.json");
		expectedResult.put("id", createdId);
		this.assertJsonContains(get(API_PATH + "/" + createdId, 200, null, JSONObject.class), expectedResult);

		LOGGER.trace("Edita dados de uma praga e verifica se a edição foi feita como esperado");
		resultCreate.put("nomePopular", "Percevejo");
		JSONObject resultPut = put(API_PATH + "/" + createdId, 200, resultCreate, JSONObject.class);
		expectedResult.put("version", 1);
		expectedResult.put("nomePopular", "Percevejo");
		this.assertJsonContains(resultPut, expectedResult);
	}


	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinicius Pereira",
			description = "Valida que não é possível cadastrar a mesma praga duas vezes e verifica se o sistema retorna erro de duplicidade.",
			createdAt = "25/09/2025",
			sprint = 6)
	@Clean({"praga:ExemplariusPragus"})
	public void testRegistroDuplicado() {
		LOGGER.trace("Salva uma nova praga");
		JSONObject praga = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		post(API_PATH, 201, praga, JSONObject.class);

		LOGGER.trace("Tenta salvar a mesma praga novamente e espera erro de registro duplicado");
		post(API_PATH, 409, praga, JSONObject.class);
	}


	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinicius Pereira",
			description = "Valida que o cadastro de praga sem nome científico não é permitido e verifica se a mensagem de erro é exibida corretamente.",
			createdAt = "25/09/2025",
			sprint = 6)
	@CleanIgnored
	public void testSemCampoObrigatorio() {
		LOGGER.trace("Tenta criar uma praga sem o nome científico");
		JSONObject praga = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		praga.remove("nomeCientifico");

		String errorMessage = post(API_PATH, 400, praga, JSONObject.class).getJSONArray("errors").getJSONObject(0).getString("message");
		assertContainsOrER(errorMessage, "Nome científico é um campo obrigatório");
	}
}




