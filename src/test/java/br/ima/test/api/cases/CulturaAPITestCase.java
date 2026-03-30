package br.ima.test.api.cases;

import static br.zettalenium.test.core.BasicRest.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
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

public class CulturaAPITestCase extends IMAAPITestCase {
	private static final Logger LOGGER = LogManager.getLogger(CulturaAPITestCase.class);

	protected final static String API_PATH = "/cultura";
	protected final static String FILE_PATH = "cultura/";

	public static JSONObject novo(JSONObject cultura, JSONObject praga) {
		LOGGER.trace("Vincula a praga à cultura e faz o cadastro da praga");
		cultura.getJSONArray("pragaList").put(praga);
		assertEquals(1, cultura.getJSONArray("pragaList").length());
		return post(API_PATH, 201, cultura, JSONObject.class);
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Método que busca todos e confere se o busca individual retorna os mesmos resultados",
			createdAt = "26/09/2025",
			sprint = 6)
	@CleanIgnored
	public void testFluxoFindAllAndCheck() {
		LOGGER.trace("Busca todas as culturas de uma só vez e depois busca uma a uma. Deve vir os mesmos dados");
		super.testFluxoFindAllAndCheck(API_PATH, Optional.of("content"));
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida o fluxo básico de criação, consulta e edição de uma cultura associada a pragas, garantindo que os dados e alterações de tipo sejam persistidos corretamente.",
			createdAt = "26/09/2025",
			sprint = 6,
			cards = {1786})
	@Clean({"Cultura:Testes",
			"Praga:ExemplariusPragus"})
	public void testFluxoSimples() {
		LOGGER.trace("Salva uma nova praga");
		JSONObject praga = PragaAPITestCase.novo(TestUtils.jsonFromFile(PragaAPITestCase.FILE_PATH + "create.json"));
		assertNotNull(praga);

		LOGGER.trace("Salva uma nova cultura");
		JSONObject cultura = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		JSONObject resultCreate = novo(cultura, praga);
		Integer createdId = resultCreate.optInt("id");
		LOGGER.debug("Created Id: {}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Busca e verifica os dados");
		JSONObject expectedResult = TestUtils.jsonFromFile(FILE_PATH + "create-result.json");
		expectedResult.put("id", createdId);
		this.assertJsonContains(get(API_PATH + "/" + createdId, 200, null, JSONObject.class), expectedResult);

		LOGGER.trace("Edita dados da cultura e verifica se a edição foi feita como esperado.");
		resultCreate.put("tipoCultura", "PERENE");
		JSONObject resultPut = put(API_PATH + "/" + createdId, 202, resultCreate, JSONObject.class);
		expectedResult.put("version", 1);
		expectedResult.put("tipoCultura", "PERENE");
		this.assertJsonContains(resultPut, expectedResult);
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Método que testa que a validação de não permitir o cadastro de uma cultura com uma praga inativa",
			createdAt = "26/09/2025",
			sprint = 6,
			cards = {1799, 1813})
	@Clean({"Cultura:Testes",
			"Praga:ExemplariusPragus"})
	public void testVinculoCulturaPraga() {
		LOGGER.trace("Salva uma nova praga");
		JSONObject praga = PragaAPITestCase.novo(TestUtils.jsonFromFile(PragaAPITestCase.FILE_PATH + "create.json"));
		Integer createdId = praga.optInt("id");
		assertNotNull(createdId);

		LOGGER.trace("Desativa a praga");
		JSONObject resultPut = put(PragaAPITestCase.API_PATH + "/" + createdId, 200, praga.put("status","INATIVO"), JSONObject.class);
		assertEquals("INATIVO", resultPut.getString("status"));

		LOGGER.trace("Tenta salvar uma cultura vinculada a uma praga inativa e espera que retorne erro");
		JSONObject cultura = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		cultura.getJSONArray("pragaList").put(praga);

		String errorMessage = post(API_PATH, 409, cultura, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, String.format("Não é possível associar a praga %s pois ela está INATIVA", praga.getString("nomePopular")));
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida que o sistema impede o cadastro duplicado de cultura já existente.",
			createdAt = "26/09/2025",
			sprint = 6)
	@Clean({"Cultura:Testes",
			"Praga:ExemplariusPragus"})
	public void testValidacaoUnicidadeCultura() {
		LOGGER.trace("Salva uma nova praga");
		JSONObject praga = PragaAPITestCase.novo(TestUtils.jsonFromFile(PragaAPITestCase.FILE_PATH + "create.json"));
		assertNotNull(praga);

		LOGGER.trace("Salva a primeira cultura");
		JSONObject cultura = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		novo(cultura, praga);

		LOGGER.trace("Tenta salvar a segunda cultura com os mesmos dados e espera que retorne erro");
		String errorMessage = post(API_PATH, 409, cultura, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, String.format("Já existe uma cultura com o nome: %s", cultura.getString("nome")));
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Método que testa que a validação de unicidade de 'variedade' seja apenas dentro da entidade e não geral no sistema",
			createdAt = "26/09/2025",
			sprint = 6,
			cards = {1811})
	@Clean({"Cultura:Testes",
			"Cultura:TestesUnicidadeVariedade",
			"Praga:ExemplariusPragus"})
	public void testValidacaoUnicidadeVariedade() {
		LOGGER.trace("Salva uma nova praga");
		JSONObject praga = PragaAPITestCase.novo(TestUtils.jsonFromFile(PragaAPITestCase.FILE_PATH + "create.json"));
		assertNotNull(praga);

		LOGGER.trace("Tenta salvar uma cultura com variedades duplicadas e espera erro");
		JSONObject cultura = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		assertEquals(2,cultura.getJSONArray("variedadeList").length());

		cultura.getJSONArray("variedadeList").getJSONObject(0).put("nomeVariedade", "Frontend");
		String errorMessage = post(API_PATH, 409, cultura, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, String.format("Não é possível cadastrar variedades com nomes iguais: %s",
				cultura.getJSONArray("variedadeList").getJSONObject(0).getString("nomeVariedade")));

		LOGGER.trace("Remove as variedades duplicadas e finaliza o cadastro");
		cultura.getJSONArray("variedadeList").getJSONObject(0).put("nomeVariedade", "Backend");
		novo(cultura, praga);

		LOGGER.trace("Salva uma nova cultura com as mesmas variedades da anterior, dessa vez, esperando sucesso");
		cultura.put("nome","TestesUnicidadeVariedade");
		cultura.getJSONArray("pragaList").remove(0);
		novo(cultura, praga);
	}
}
