package br.ima.test.api.cases;

import br.ima.test.api.IMAAPITestCase;
import br.zettalenium.test.core.TestUtils;
import br.zettalenium.test.core.db.Clean;
import br.zettalenium.test.core.db.CleanIgnored;
import br.zettalenium.test.core.documentation.ZettaTest;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONObject;
import org.testng.annotations.Test;

import java.util.Optional;

import static br.zettalenium.test.core.BasicRest.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class UnidadeAdministrativaAPITestCase extends IMAAPITestCase {
	private static final Logger LOGGER = LogManager.getLogger(UnidadeAdministrativaAPITestCase.class);

	public final static String API_PATH = "/unidadeadministrativa";
	public final static String FILE_PATH = "unidadeadministrativa/";

	@SafeVarargs
	public static JSONObject novo(JSONObject unidadeAdministrativa, Pair<String,Object>... others) {
		LOGGER.trace("Caso 'others' seja diferente de null, sobrescreve o JSON.");
		TestUtils.applyOverrides(unidadeAdministrativa, others);

		LOGGER.trace("Salva uma nova Unidade Administrativa.");
		return post(API_PATH, 201, unidadeAdministrativa, JSONObject.class);
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Método que busca todos e confere se o busca individual retorna os mesmos resultados",
			createdAt = "03/10/2025",
			sprint = 6)
	@CleanIgnored
	public void testFluxoFindAllAndCheck() {
		LOGGER.trace("Busca todas as unidades administrativas de uma só vez e depois busca uma a uma. Deve vir os mesmos dados");
		super.testFluxoFindAllAndCheck(API_PATH, Optional.of("content"));
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida o fluxo de criação, consulta e edição de uma unidade administrativa, garantindo atualização correta",
			createdAt = "03/10/2025",
			sprint = 6,
			cards = {1962})
	@Clean({"UnidadeAdministrativa:Coordenadoria Regional Itaguara"})
	public void testFluxoSimples() {
		LOGGER.trace("Salva uma nova unidade administrativa");
		JSONObject resultCreate = novo(TestUtils.jsonFromFile(FILE_PATH + "create-coordenadoria.json"));
		Integer createdId = resultCreate.optInt("id");
		LOGGER.debug("Created Id: {}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Busca e verifica os dados");
		JSONObject expectedResult = TestUtils.jsonFromFile(FILE_PATH + "create-coordenadoria-result.json");
		expectedResult.put("id", createdId);
		this.assertJsonContains(get(API_PATH + "/" + createdId, 200, null, JSONObject.class), expectedResult);

		LOGGER.trace("Edita dados da unidade administrativa e verifica se a edição foi feita como esperado.");
		resultCreate.put("sigla", "CRITG02");
		JSONObject resultPut = put(API_PATH + "/" + createdId, 202, resultCreate, JSONObject.class);
		expectedResult.put("version", 1);
		expectedResult.put("sigla", "CRITG02");
		this.assertJsonContains(resultPut, expectedResult);
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida a unicidade de nome e sigla ao cadastrar uma unidade administrativa, retornando erro em casos de duplicidade.",
			createdAt = "03/10/2025",
			sprint = 6)
	@Clean({"UnidadeAdministrativa:SecretariaItaguara",
			"UnidadeAdministrativa:Coordenadoria Regional Itaguara"})
	public void testValidacaoUnicidade() {
		LOGGER.trace("Salva uma nova unidade administrativa");
		JSONObject unidadeAdministrativa = TestUtils.jsonFromFile(FILE_PATH + "create-coordenadoria.json");
		JSONObject resultCreate = novo(unidadeAdministrativa);
		assertNotNull(resultCreate);

		LOGGER.trace("Tenta salvar uma unidade com os mesmo dados e espera que o sistema gere erro de duplicidade");
		String errorMessage =  post(API_PATH, 409, unidadeAdministrativa, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, "Já existe uma Unidade Administrativa com o nome: " + unidadeAdministrativa.get("nome"));

		LOGGER.trace("Tenta salvar uma unidade com o nome diferente para testar unicidade de sigla");
		unidadeAdministrativa.put("nome", "SecretariaItaguara");
		errorMessage =  post(API_PATH, 409, unidadeAdministrativa, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage,String.format("Já existe uma Unidade Administrativa com a sigla: %s", unidadeAdministrativa.get("sigla")));

		LOGGER.trace("Altera a sigla e conclui o cadastro");
		unidadeAdministrativa.put("sigla", "CRITG03");
		assertNotNull(novo(unidadeAdministrativa));
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Método que testa a validação de que a divisão municipal vinculada à unidade administrativa deve pertencer ao município",
			createdAt = "06/10/2025",
			sprint = 6,
			cards = {1987})
	@Clean({"DivisaoMunicipal:Betim-DV",
			"UnidadeAdministrativa:Coordenadoria Regional Itaguara"})
	public void testValidacaoMunicipio() {
		LOGGER.trace("Salva uma nova divisão municipal no município de Betim");
		JSONObject divisaoBetim = DivisaoMunicipalAPITestCase.novo(TestUtils.jsonFromFile(DivisaoMunicipalAPITestCase.FILE_PATH + "create-betim.json"));
		assertNotNull(divisaoBetim);

		LOGGER.trace("Tenta salvar uma unidade administrativa em Lavras com uma divisão de Betim e espera que retorne erro");
		JSONObject unidadeAdministrativa = TestUtils.jsonFromFile(FILE_PATH + "create-coordenadoria.json");
		JSONArray divisaoMunicipalList = new JSONArray().put(divisaoBetim);
		unidadeAdministrativa.getJSONObject("endereco").put("divisaoMunicipalList", divisaoMunicipalList);
		String errorMessage = post(API_PATH, 409, unidadeAdministrativa, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, String.format("A divisão municipal '%s' não pertence ao município '%s'",
				divisaoBetim.getString("divisaoMunicipal"), unidadeAdministrativa.getJSONObject("endereco").getString("municipio")));
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Método que testa a validação de inativação de unidades administrativas que possuam filhos",
			createdAt = "06/10/2025",
			sprint = 6)
	@Clean({"UnidadeAdministrativa:Escritorio Seccional Itaguara",
			"UnidadeAdministrativa:Coordenadoria Regional Itaguara"})
	public void testValidacaoInativacao() {
		LOGGER.trace("Salva uma nova coordenadoria regional");
		JSONObject coordenadoriaRegional = novo(TestUtils.jsonFromFile(FILE_PATH + "create-coordenadoria.json"));
		Integer coordenadoriaRegionalId = coordenadoriaRegional.optInt("id");
		assertNotNull(coordenadoriaRegionalId);

		LOGGER.trace("Salva um novo escritório seccional filho da coordenadoria criada anteriormente");
		JSONObject escritorioSeccional = TestUtils.jsonFromFile(FILE_PATH + "create-escritorio-seccional.json");
		escritorioSeccional.getJSONObject("unidadePai").put("id", coordenadoriaRegionalId);
		JSONObject resultCreateEscritorio = novo(escritorioSeccional);
		Integer escritorioSeccionalId = resultCreateEscritorio.optInt("id");
		assertNotNull(escritorioSeccionalId);

		LOGGER.trace("Tenta desativar a coordenadoria e espera erro pois existem unidades filhas ativas");
		coordenadoriaRegional.put("status", "INATIVO");
		String errorMessage = put(API_PATH + "/" + coordenadoriaRegionalId, 409, coordenadoriaRegional, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, "Não é possível inativar a unidade administrativa pois existem unidades filhas ativas");

		LOGGER.trace("Desativa o escritorio seccional");
		escritorioSeccional.put("status", "INATIVO");
		put(API_PATH + "/" + escritorioSeccionalId, 202, resultCreateEscritorio, JSONObject.class);

		LOGGER.trace("Desativa a coordenadoria regional");
		errorMessage = put(API_PATH + "/" + coordenadoriaRegionalId, 409, coordenadoriaRegional, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, "Não é possível inativar a unidade administrativa pois existem unidades filhas ativas");
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Método que testa a validação de vínculos com unidades administrativas pais",
			createdAt = "06/10/2025",
			sprint = 6)
	@Clean({"UnidadeAdministrativa:Escritorio Municipal Itaguara",
			"UnidadeAdministrativa:Escritorio Seccional Itaguara",
			"UnidadeAdministrativa:Coordenadoria Regional Itaguara"})
	public void testValidacaoEntidadePai() {
		LOGGER.trace("Salva uma nova unidade administrativa do tipo 'COORDENADORIA_REGIONAL'");
		JSONObject unidadeAdministrativa = TestUtils.jsonFromFile(FILE_PATH + "create-coordenadoria.json");
		JSONObject coordenadoriaRegional = novo(unidadeAdministrativa);
		Integer coordenadoriaRegionalId = coordenadoriaRegional.optInt("id");
		assertNotNull(coordenadoriaRegionalId);

		LOGGER.trace("Tenta criar uma unidade do tipo 'ESCRITORIO_SECCIONAL' com 'ESCRITORIO_CENTRAL' como pai e espera erro");
		JSONObject escritorioSeccional = TestUtils.jsonFromFile(FILE_PATH + "create-escritorio-seccional.json");
		escritorioSeccional.getJSONObject("unidadePai").put("id", 1);
		String errorMessage =  post(API_PATH, 409, escritorioSeccional, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, "O tipo da unidade pai deve ser Coordenadoria Regional");

		LOGGER.trace("Salva uma unidade administrativa do tipo 'ESCRITORIO_SECCIONAL', dessa vez com 'COORDENADORIA_REGIONAL' como pai");
		escritorioSeccional.getJSONObject("unidadePai").put("id", coordenadoriaRegionalId);
		JSONObject resultEscritorioSeccional = novo(escritorioSeccional);
		Integer escritorioSeccionalId = resultEscritorioSeccional.optInt("id");
		assertNotNull(escritorioSeccionalId);

		LOGGER.trace("Tenta criar uma unidade do tipo 'COORDENADORIA_REGIONAL' com 'ESCRITORIO_SECCIONAL' como pai e espera erro");
		unidadeAdministrativa.put("nome", "Coordenadoria Regional Oliveira")
				.put("sigla", "CRITG04")
				.getJSONObject("unidadePai").put("id", escritorioSeccionalId);
		unidadeAdministrativa.getJSONObject("tipoUnidadeAdministrativa").put("value", "COORDENADORIA_REGIONAL");
		errorMessage =  post(API_PATH, 409, unidadeAdministrativa, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, "O tipo da unidade pai deve ser Escritório Central");

		LOGGER.trace("Tenta criar uma unidade do tipo 'ESCRITORIO_MUNICIPAL' com 'COORDENADORIA_REGIONAL' como pai e espera erro'");
		unidadeAdministrativa.put("nome", "Escritorio Municipal Itaguara")
				.put("sigla", "CRITG045")
				.getJSONObject("unidadePai").put("id", coordenadoriaRegionalId);
		unidadeAdministrativa.getJSONObject("tipoUnidadeAdministrativa").put("value", "ESCRITORIO_MUNICIPAL");
		errorMessage =  post(API_PATH, 409, unidadeAdministrativa, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, "O tipo da unidade pai deve ser Escritório Seccional");

		LOGGER.trace("Salva uma unidade administrativa do tipo 'ESCRITORIO_MUNICIPAL', dessa vez com 'ESCRITORIO_SECCIONAL' como pai");
		unidadeAdministrativa.getJSONObject("unidadePai").put("id", escritorioSeccionalId);
		assertNotNull(novo(unidadeAdministrativa));
	}
}