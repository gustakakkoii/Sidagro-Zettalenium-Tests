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

public class EspecieAPITestCase extends IMAAPITestCase {
	private static final Logger LOGGER = LogManager.getLogger(EspecieAPITestCase.class);

	public final static String API_PATH = "/especie";
	public final static String FILE_PATH = "especie/";

	@SafeVarargs
	public static JSONObject novo(JSONObject especie, Pair<String,Object>... others) {
		LOGGER.trace("Caso 'others' seja diferente de null, sobrescreve o JSON.");
		TestUtils.applyOverrides(especie, others);

		LOGGER.trace("Salva uma nova Espécie.");
		return post(API_PATH, 201, especie, JSONObject.class);
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Método que busca todos e confere se o busca individual retorna os mesmos resultados",
			createdAt = "11/06/2025",
			sprint = 3)
	@CleanIgnored()
	public void testFluxoFindAllAndCheck() {
		LOGGER.trace("Busca todas Especies de uma só vez e depois busca uma a uma. Deve vir os mesmos dados");
		super.testFluxoFindAllAndCheck(API_PATH, Optional.of("content"));
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida o fluxo básico de criação, consulta e edição de uma espécie, garantindo que os dados sejam salvos e atualizados corretamente.",
			createdAt = "11/06/2025",
			sprint = 3)
	@Clean({"Especie:5300100212"})
	public void testFluxoSimples() {
		LOGGER.trace("Salva uma nova especie");
		JSONObject especie = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		JSONObject resultCreate = post(API_PATH, 201, especie, JSONObject.class);
		Integer createadId = resultCreate.optInt("id");
		LOGGER.debug("Created Id: {}", createadId);
		assertNotNull(createadId);

		LOGGER.trace("Busca e verifica os dados");
		JSONObject expectedResult = TestUtils.jsonFromFile(FILE_PATH + "create-result.json");
		expectedResult.put("id", createadId);
		JSONObject resultGet = get(API_PATH + "/" + createadId, 200, null, JSONObject.class);
		this.assertJsonContains(resultGet, expectedResult);

		LOGGER.trace("Edita dados da espécie e verifica se a edição foi feita como esperada.");
		resultGet.put("nomeEspecie", "Sapo");
		JSONObject resultPut = put(API_PATH + "/" + createadId, 202, resultGet, JSONObject.class);
		expectedResult.put("version", 1);
		expectedResult.put("nomeEspecie", "Sapo");
		this.assertJsonContains(resultPut, expectedResult);
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Método que testa alguns casos que não deveriam acontecer e espera que o sistema retorne o erros.",
			createdAt = "11/06/2025",
			sprint = 3,
			cards = {994})
	@Clean("Especie:5300100212")
	public void testCasosDeErro() {
		LOGGER.trace("Salva uma nova especie");
		JSONObject especie = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		post(API_PATH, 201, especie, JSONObject.class);

		LOGGER.trace("Tenta salvar a mesma espécie e espera que o sistema retorne um erro");
		post(API_PATH, 409, especie, JSONObject.class);

		LOGGER.trace("Tenta salvar uma espécie INATIVA e espera que retorne erro");
		especie.put("nomeEspecie", "Sapo Inativo");
		especie.put("status", "INATIVO");
		post(API_PATH, 409, especie, JSONObject.class);
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida que o sistema permite cadastrar corretamente espécies pertencentes a todos os tipos",
			createdAt = "30/07/2025",
			sprint = 3,
			cards = {907})
	@Clean({"Especie:5300100214",
			"Especie:5300100215",
			"Especie:5300100216",
			"Especie:5300100217",
			"Especie:5300100218",
			"Especie:5300100219",
			"Especie:5300100210",
			"Especie:5300100221"})
	public void testCadastroTipos() {
		LOGGER.trace("Salva uma especie do grupo 'GRANDES_ROEDORES'");
		JSONObject especie = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		especie.put("grupo", "GRANDES_ROEDORES");
		especie.put("codigoMAPA", "5300100214");
		post(API_PATH, 201, especie, JSONObject.class);

		LOGGER.trace("Salva uma especie do grupo 'EQUIDEOS'");
		especie.put("nomeEspecie", "Jegue");
		especie.put("grupo", "EQUIDEOS");
		especie.put("codigoMAPA", "5300100215");
		post(API_PATH, 201, especie, JSONObject.class);

		LOGGER.trace("Salva uma especie do grupo 'INVERTEBRADOS_AQUATICOS'");
		especie.put("nomeEspecie", "Kraken");
		especie.put("grupo", "INVERTEBRADOS_AQUATICOS");
		especie.put("codigoMAPA", "5300100216");
		post(API_PATH, 201, especie, JSONObject.class);

		LOGGER.trace("Salva uma especie do grupo 'AVES'");
		especie.put("nomeEspecie", "Galinha d'angola");
		especie.put("grupo", "AVES");
		especie.put("codigoMAPA", "5300100217");
		post(API_PATH, 201, especie, JSONObject.class);

		LOGGER.trace("Salva uma especie do grupo 'BOVIDEOS'");
		especie.put("nomeEspecie", "Boi bandido");
		especie.put("grupo", "BOVIDEOS");
		especie.put("codigoMAPA", "5300100218");
		post(API_PATH, 201, especie, JSONObject.class);

		LOGGER.trace("Salva uma especie do grupo 'CRUSTACEOS'");
		especie.put("nomeEspecie", "Sirigueijo");
		especie.put("grupo", "CRUSTACEOS");
		especie.put("codigoMAPA", "5300100219");
		post(API_PATH, 201, especie, JSONObject.class);

		LOGGER.trace("Salva uma especie do grupo 'PEIXES'");
		especie.put("nomeEspecie", "Tubarão Martelo");
		especie.put("grupo", "PEIXES");
		especie.put("codigoMAPA", "5300100210");
		post(API_PATH, 201, especie, JSONObject.class);

		LOGGER.trace("Salva uma especie do grupo 'TAYASSUIDEOS'");
		especie.put("nomeEspecie", "Porco-do-mato");
		especie.put("grupo", "TAYASSUIDEOS");
		especie.put("codigoMAPA", "5300100221");
		post(API_PATH, 201, especie, JSONObject.class);
	}


	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinicius Pereira",
			description = "Valida que o sistema impede o cadastro duplicado de espécies, garantindo integridade e unicidade dos registros.",
			createdAt = "14/10/2025",
			sprint = 3)
	@Clean({"Especie:5300100222"})
	public void testCadastroDuplicado() {
		LOGGER.trace("Cria uma nova espécie com dados válidos");
		JSONObject especie = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		especie.put("nomeEspecie", "CapivaraTestesAutomatizados");
		especie.put("codigoMAPA", "5300100222");

		LOGGER.trace("Salva a especie pela primeira vez");
		post(API_PATH, 201, especie, JSONObject.class);

		LOGGER.trace("Tenta salvar a mesma especie novamente");
		String response = post(API_PATH, 409, especie, JSONObject.class).optString("message");

		LOGGER.trace("Verifica se a mensagem de erro é adequada");
		assertContainsOrER(response, "Já existe uma espécie com o nome: " + especie.get("nomeEspecie"));
	}
}