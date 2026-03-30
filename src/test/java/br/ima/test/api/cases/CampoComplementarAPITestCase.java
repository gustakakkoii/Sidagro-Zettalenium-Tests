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

public class CampoComplementarAPITestCase extends IMAAPITestCase {
	private static final Logger LOGGER = LogManager.getLogger(CampoComplementarAPITestCase.class);

	private final static String API_PATH = "/campocomplementar";
	private final static String FILE_PATH = "campocomplementar/";


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Método que busca todos e confere se o busca individual retorna os mesmos resultados",
			createdAt = "12/06/2025",
			sprint = 3)
	@CleanIgnored
	public void testFluxoFindAllAndCheck() {
		LOGGER.trace("Busca todos campos de uma só vez e depois busca um a um. Deve vir os mesmos dados");
		super.testFluxoFindAllAndCheck(API_PATH, Optional.of("content"));
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida o fluxo básico de criação, consulta e edição de um campo complementar, garantindo associação com espécies e atualização correta do status.",
			createdAt = "11/06/2025",
			sprint = 3,
			cards = {1010, 1308, 1336})
	@Clean({"ExploracaoPecuaria:ANF002",
			"CampoComplementar:ANF002"})
	public void testFluxoSimples() {
		LOGGER.trace("Salva uma nova espécie");
		JSONObject resultEspecie = EspecieAPITestCase.novo(TestUtils.jsonFromFile(EspecieAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Salva um novo campo complementar para a espécie");
		JSONObject campoComplementar = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		campoComplementar.getJSONArray("especieAssociadaList").put(resultEspecie);
		JSONObject resultCreate = post(API_PATH, 201, campoComplementar, JSONObject.class);
		Integer createdId = resultCreate.optInt("id");
		LOGGER.debug("Created Id: {}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Busca e verifica os dados");
		JSONObject expectedResult = TestUtils.jsonFromFile(FILE_PATH + "create-result.json");
		expectedResult.put("id", createdId);
		expectedResult.getJSONArray("especieAssociadaList").getJSONObject(0).put("id", resultEspecie.getInt("id"));
		JSONObject getResult = get(API_PATH + "/" + createdId, 200, null, JSONObject.class);
		getResult.getJSONArray("especieAssociadaList").getJSONObject(0).remove("id");
		this.assertJsonContains(expectedResult, getResult);

		LOGGER.trace("Edita dados do campo complementar e verifica se a edição foi feita como esperada.");
		resultCreate.put("status", "INATIVO");
		JSONObject resultPut = put(API_PATH + "/" + createdId, 202, resultCreate, JSONObject.class);
		expectedResult.put("version", 1);
		expectedResult.put("status", "INATIVO");
		this.assertJsonContains(resultPut, expectedResult);
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Método que testa alguns casos que não deveriam acontecer e espera que o sistema retorne o erros.",
			createdAt = "17/06/2025",
			sprint = 3,
			cards={1363})
	@Clean({"ExploracaoPecuaria:ANF002",
			"CampoComplementar:ANF002"})
	public void testCasosErro() {
		LOGGER.trace("Tenta cadastrar um campo sem o campo obrigatorio tipoCampo e espera um erro");
		JSONObject resultEspecie = EspecieAPITestCase.novo(TestUtils.jsonFromFile(EspecieAPITestCase.FILE_PATH + "create.json"));
		JSONObject campoComplementar = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		campoComplementar.getJSONArray("especieAssociadaList").put(resultEspecie);
		campoComplementar.remove("tipoCampo");
		post(API_PATH, 400, campoComplementar, JSONObject.class);

		LOGGER.trace("Tenta cadastrar um campo sem espécie e espera um erro");
		campoComplementar.put("tipoCampo", "TIPO_MANEJO");
		campoComplementar.getJSONArray("especieAssociadaList").remove(0);
		post(API_PATH, 400, campoComplementar, JSONObject.class);

		LOGGER.trace("Tenta cadastrar um campo sem o campo obrigatorio valoresPossiveis e espera um erro");
		campoComplementar.getJSONArray("especieAssociadaList").put(resultEspecie);
		campoComplementar.remove("valorPossivelList");
		post(API_PATH, 400, campoComplementar, JSONObject.class);
	}


	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinicius Pereira",
			description = "Valida que o sistema impede o cadastro duplicado de campo complementar já associado a uma espécie.",
			createdAt = "14/10/2025",
			sprint = 3)
	@Clean({"CampoComplementar:ANF010",
			"Especie:ANF010"})
	public void testCadastroDuplicado() {
		LOGGER.trace("Cria uma nova espécie para associar ao campo complementar");
		JSONObject especie = TestUtils.jsonFromFile(EspecieAPITestCase.FILE_PATH + "create.json");
		especie.put("nomeEspecie", "TartarugaTestesAutomatizados");
		especie.put("codigoMAPA", "ANF010");
		JSONObject resultEspecie = EspecieAPITestCase.novo(especie);

		LOGGER.trace("Cria um novo campo complementar com dados válidos");
		JSONObject campoComplementar = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		campoComplementar.put("nomeCampo", "Tipo de Manejo");
		campoComplementar.getJSONArray("especieAssociadaList").put(resultEspecie);

		LOGGER.trace("Salva o campo complementar pela primeira vez");
		post(API_PATH, 201, campoComplementar, JSONObject.class);

		LOGGER.trace("Tenta salvar o mesmo campo complementar novamente");
		String response = post(API_PATH, 409, campoComplementar, JSONObject.class).optString("message");

		LOGGER.trace("Verifica se a mensagem de erro indica duplicidade");
		assertContainsOrER(response, String.format("'Tipo de Manejo' já está associado à(s) seguinte(s) espécie(s): %s", resultEspecie.get("nomeEspecie")));
	}
}
