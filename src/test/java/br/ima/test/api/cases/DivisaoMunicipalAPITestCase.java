package br.ima.test.api.cases;

import static br.zettalenium.test.core.BasicRest.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.testng.Assert.assertEquals;

import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONObject;
import org.testng.annotations.Test;

import br.ima.test.api.IMAAPITestCase;
import br.zettalenium.test.core.TestUtils;
import br.zettalenium.test.core.db.Clean;
import br.zettalenium.test.core.db.CleanIgnored;
import br.zettalenium.test.core.documentation.ZettaTest;

public class DivisaoMunicipalAPITestCase extends IMAAPITestCase {
	private static final Logger LOGGER = LogManager.getLogger(DivisaoMunicipalAPITestCase.class);

	protected final static String API_PATH = "/divisaomunicipal";
	protected final static String FILE_PATH = "divisaomunicipal/";

	public static JSONObject novo(JSONObject divisaoMunicipal) {
		LOGGER.trace("Salva uma nova divisão municipal");
		return post(API_PATH, 201, divisaoMunicipal, JSONObject.class);
	}


	@Test
	@ZettaTest(qaAnalyst = "Ricardo Terra",
			description = "Método que busca todos e confere se o busca individual retorna os mesmos resultados",
			sprint = 1,
			createdAt = "16/04/2025")
	@CleanIgnored
	public void testFluxoFindAllAndCheck() {
		LOGGER.trace("Busca todas as divisões municipais de uma só vez e depois busca uma a uma. Deve vir os mesmos dados");
		super.testFluxoFindAllAndCheck(API_PATH, Optional.of("content"));
	}


	@Test
	@ZettaTest(qaAnalyst = "Ricardo Terra",
			description = "Valida o fluxo básico de criação, consulta e edição de uma divisão municipal, garantindo atualização correta de município e coordenadas geográficas.",
			createdAt = "16/04/2025",
			sprint = 1,
			cards = {776, 869, 719})
	@Clean({"DivisaoMunicipal:TUDM001-DV"})
	public void testFluxoSimples() {
		LOGGER.trace("Salva uma nova divisão municipal");
		JSONObject divisaoMunicipal = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		JSONObject resultCreate = post(API_PATH, 201, divisaoMunicipal, JSONObject.class);
		Integer createadId = resultCreate.optInt("id");
		LOGGER.debug("Created Id: {}", createadId);
		assertNotNull(createadId);

		LOGGER.trace("Busca e verifica os dados");
		JSONObject expectedResult = TestUtils.jsonFromFile(FILE_PATH + "create-result.json");
		expectedResult.put("id", createadId);
		this.assertJsonContains(get(API_PATH + "/" + createadId, 200, null, JSONObject.class), expectedResult);

		LOGGER.trace("Edita dados da divisão municipal e verifica se a edição foi feita como esperado.");
		resultCreate.put("municipio", "Nova Lima");
		resultCreate.getJSONObject("localizacao").put("latitude", -20.06754).put("longitude", -43.89175);
		JSONObject resultPut = put(API_PATH + "/" + createadId, 200, resultCreate, JSONObject.class);
		expectedResult.put("version", 1);
		expectedResult.put("municipio", "Nova Lima");
		expectedResult.getJSONObject("localizacao").put("latitude", -20.06754).put("longitude", -43.89175);
		this.assertJsonContains(resultPut, expectedResult);
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Método que verifica a checagem de cadastros duplicados no cadastro de divisão municipal",
			createdAt = "14/07/2025",
			sprint = 1,
			cards = {652})
	@Clean({"DivisaoMunicipal:TUDM001-DV"})
	public void testRegistroDuplicado() {
		LOGGER.trace("Salva uma nova divisão municipal");
		JSONObject divisaoMunicipal = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		post(API_PATH, 201, divisaoMunicipal, JSONObject.class);

		LOGGER.trace("Tenta salvar a mesma divisão novamente e espera erro de registro duplicado.");
		post(API_PATH, 409, divisaoMunicipal, JSONObject.class);
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida que o sistema rejeita divisões municipais com coordenadas incompatíveis com o município informado.",
			createdAt = "15/07/2025",
			sprint = 1,
			cards = {814})
	@Clean({"DivisaoMunicipal:TUDM001-DV"})
	public void testValidacaoCoordenadas() {
		LOGGER.trace("Salva uma nova divisão municipal");
		JSONObject divisaoMunicipal = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		divisaoMunicipal.getJSONObject("localizacao").put("latitude", 80);
		divisaoMunicipal.getJSONObject("localizacao").put("longitude", 80);
		String errorMessage = post(API_PATH, 409, divisaoMunicipal, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, "As coordenadas informadas não correspondem ao município selecionado.");
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Método que tenta cadastrar uma divisão com o município não pertencente ao estado selecionado e espera que o sistema retorne um erro",
			createdAt = "16/07/2025",
			sprint = 1)
	@Clean({"DivisaoMunicipal:TUDM001-DV"})
	public void testChecagemUF() {
		LOGGER.trace("Tenta salvar uma nova divisão inválida e espera erro");
		JSONObject divisaoMunicipal = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		divisaoMunicipal.put("estado", "AM");
		String errorMessage = post(API_PATH, 409, divisaoMunicipal, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, "O município selecionado não pertence ao estado informado.");
	}


	@Test
	@ZettaTest(qaAnalyst = "Ricardo Terra",
			description = "Valida que o filtro por município retorna apenas as divisões municipais correspondentes ao nome informado.",
			createdAt = "16/04/2025",
			sprint = 1)
	@Clean({"DivisaoMunicipal:Betim-DV",
			"DivisaoMunicipal:Contagem-DV"})
	public void testFiltroMunicipio() {
		LOGGER.trace("Salva duas novas divisões municipais");
		post(API_PATH, 201, TestUtils.jsonFromFile(FILE_PATH + "create-betim.json"), JSONObject.class);
		post(API_PATH, 201, TestUtils.jsonFromFile(FILE_PATH + "create-contagem.json"), JSONObject.class);

		LOGGER.trace("Busca as de Betim -> Deve retornar apenas 1");
		JSONArray resultRetrieveVarginha = get(API_PATH + "/municipio/Betim", 200, null, JSONArray.class);
		assertEquals(resultRetrieveVarginha.length(), 1);
		for (Object o : resultRetrieveVarginha) {
			assertEquals(((JSONObject) o).get("municipio"), "Betim");
		}

		LOGGER.trace("Busca as de Contagem -> Deve retornar apenas 1 também");
		JSONArray resultRetrieveBH = get(API_PATH + "/municipio/Contagem", 200, null, JSONArray.class);
		assertEquals(resultRetrieveBH.length(), 1);
		for (Object o : resultRetrieveBH) {
			assertEquals(((JSONObject) o).get("municipio"), "Contagem");
		}
	}
}
