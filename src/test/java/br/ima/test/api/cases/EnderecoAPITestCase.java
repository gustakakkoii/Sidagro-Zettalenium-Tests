package br.ima.test.api.cases;

import static br.zettalenium.test.core.BasicRest.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONObject;
import org.testng.annotations.Test;

import br.ima.test.api.IMAAPITestCase;
import br.zettalenium.test.core.TestUtils;
import br.zettalenium.test.core.db.Clean;
import br.zettalenium.test.core.db.CleanIgnored;
import br.zettalenium.test.core.documentation.ZettaTest;

public class EnderecoAPITestCase extends IMAAPITestCase {
	private static final Logger LOGGER = LogManager.getLogger(EnderecoAPITestCase.class);

	public final static String API_PATH = "/endereco";
	public final static String FILE_PATH = "endereco/";

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Método que busca todos e confere se o busca individual retorna os mesmos resultados",
			createdAt = "10/06/2025")
	@CleanIgnored()
	public void testFluxoFindAllAndCheck() {
		LOGGER.trace("Busca todos Endereços de uma só vez e depois busca um a um. Deve vir os mesmos dados");
		super.testFluxoFindAllAndCheck(API_PATH, Optional.of("content"));
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida o fluxo completo de um endereço, incluindo criação, consulta, edição e exclusão, garantindo que os dados e associações sejam persistidos e removidos corretamente.",
			createdAt = "10/06/2025")
	@Clean({"Endereco:38030160",
			"DivisaoMunicipal:TUDM001-DV"})
	public void testFluxoSimples() {
		LOGGER.trace("Salva um novo endereço");
		JSONObject resultDM = DivisaoMunicipalAPITestCase.novo(TestUtils.jsonFromFile(DivisaoMunicipalAPITestCase.FILE_PATH + "create.json"));
		JSONObject endereco = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		endereco.getJSONArray("divisaoMunicipalList").put(resultDM);
		JSONObject resultCreate = post(API_PATH, 201, endereco, JSONObject.class);
		Integer createadId = resultCreate.optInt("id");
		LOGGER.debug("Created Id: {}", createadId);
		assertNotNull(createadId);

		LOGGER.trace("Busca e verifica os dados");
		JSONObject expectedResult = TestUtils.jsonFromFile(FILE_PATH + "create-result.json");
		expectedResult.put("id", createadId);
		endereco.put("divisaoMunicipalList", new org.json.JSONArray());
		endereco.getJSONArray("divisaoMunicipalList").put(resultDM);
		this.assertJsonContains(get(API_PATH + "/" + createadId, 200, null, JSONObject.class), expectedResult);

		LOGGER.trace("Edita dados do endereço e verifica se a edição foi feita como esperada.");
		resultCreate.put("municipio", "Lavras");
		JSONObject resultPut = put(API_PATH + "/" + createadId, 202, resultCreate, JSONObject.class);
		expectedResult.put("version", 1);
		expectedResult.put("municipio", "Lavras");
		this.assertJsonContains(resultPut, expectedResult);

		LOGGER.trace("Deleta o registro recém criado e verifica o resultado.");
		delete(API_PATH + "/" + createadId, 204, null, String.class);

		LOGGER.trace("Busca e verifica se foi excluído, isto é, retorna 404");
		get(API_PATH + "/" + createadId, 404, null, JSONObject.class);
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida se o sistema impede inconsistências entre município e coordenadas ao editar um endereço urbano, retornando erro quando os dados não correspondem.",
			createdAt = "14/11/2025")
	@Clean({"Endereco:36570003",
			"DivisaoMunicipal:TUDM001-DV"})
	public void testValidacaoCoordenadasUrbanas() {
		LOGGER.trace("Salva um novo endereço urbano.");
		JSONObject endereco = TestUtils.jsonFromFile(FILE_PATH + "create-urbano.json");
		JSONObject resultCreate = post(API_PATH, 201, endereco, JSONObject.class);
		Integer createdId = resultCreate.optInt("id");
		LOGGER.debug("Created Id: {}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Tenta alterar para um município que não corresponde as coordenadas e espera que retorne uma mensagem de erro");
		resultCreate.put("municipio", "Lavras");
		String errorMessage = put(API_PATH + "/" + createdId, 409, resultCreate, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, "As coordenadas informadas não correspondem ao município selecionado");

		LOGGER.trace("Faz as alterações necessárias e finaliza a edição");
		resultCreate.put("municipio", "Viçosa");
		put(API_PATH + "/" + createdId, 202, resultCreate, JSONObject.class);
	}
}
