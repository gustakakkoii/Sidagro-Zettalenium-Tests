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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class ProfissionalVegetalAPITestCase extends IMAAPITestCase {
	private static final Logger LOGGER = LogManager.getLogger(ProfissionalVegetalAPITestCase.class);
	public final static String API_PATH = "/profissionalareavegetal";
	public final static String FILE_PATH = "profissionalareavegetal/";

	@SafeVarargs
	public static JSONObject novo(JSONObject profissionalVegetal, Pair<String,Object>... others) {
		LOGGER.trace("Caso 'others' seja diferente de null, sobrescreve o JSON.");
		TestUtils.applyOverrides(profissionalVegetal, others);

		LOGGER.trace("Salva um novo Profissional de Área Vegetal.");
		return post(API_PATH, 201, profissionalVegetal, JSONObject.class);
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Método que busca todos e confere se o busca individual retorna os mesmos resultados.",
			createdAt = "16/03/2026",
			sprint = 13)
	@CleanIgnored()
	public void testFluxoFindAllAndCheck() {
		LOGGER.trace("Buscando todos os Profissionais e depois buscando individualmente para comparar os resultados.");
		super.testFluxoFindAllAndCheck(API_PATH, Optional.of("content"));
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida o fluxo básico de criação, consulta e edição de um Profissional da Área Vegetal com habilitação do tipo CFO.",
			sprint = 13,
			cards = {4480, 4486},
			createdAt = "11/02/2026")
	@Clean({"ProfissionalAreaVegetal:85215246840",
			"UnidadeAdministrativa:Coordenadoria Regional Itaguara",
			"PessoaFisica:85215246840",
			"Praga:ExemplariusPragus"})
	public void testFluxoSimplesCFO() {
		LOGGER.trace("Salva uma nova Pessoa Física que será vinculada à Pessoa Jurídica.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva uma nova Unidade Administrativa para ser vinculada ao profissional.");
		JSONObject unidadeAdministrativaCreate = UnidadeAdministrativaAPITestCase.novo(TestUtils.jsonFromFile(UnidadeAdministrativaAPITestCase.FILE_PATH + "create-coordenadoria.json"));

		LOGGER.trace("Salva uma nova Praga que será vinculada ao Profissional Vegetal.");
		JSONObject pragaCreate = PragaAPITestCase.novo(TestUtils.jsonFromFile(PragaAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Salva um novo Profissional da Área Vegetal.");
		JSONObject resultCreate = novo(TestUtils.jsonFromFile(FILE_PATH + "create.json"),
				Pair.of("pessoaFisica.id", pessoaFisicaCreate.getInt("id")),
				Pair.of("coordenadoriaRegional.id",unidadeAdministrativaCreate.getInt("id")),
				Pair.of("profissionalAreaVegetalPragaList[0].praga", pragaCreate)
		);
		Integer createdId = resultCreate.optInt("id");
		LOGGER.debug("Created Id: {}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Busca pelo novo Profissional e verifica se os resultados são trazidos de acordo com o esperado.");
		JSONObject resultGet = get(API_PATH + "/" + resultCreate.getInt("id"), 200, null, JSONObject.class);
		JSONObject expectedResult = TestUtils.jsonFromFile(FILE_PATH + "create-result.json");
		this.assertJsonContains(resultGet, expectedResult);

		LOGGER.trace("Faz a edição do Profissional e verifica o resultado.");
		resultCreate.put("status", "INATIVO");
		resultCreate.put("profissionalAreaVegetalPragaList", JSONObject.NULL);
		JSONObject resultPut = put(API_PATH + "/" + resultCreate.getInt("id"), 202, resultGet, JSONObject.class);
		expectedResult.put("version", 1);
		this.assertJsonContains(resultPut, expectedResult);
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida o fluxo básico de criação, consulta e edição de um Profissional da Área Vegetal com habilitação do tipo PTV.",
			sprint = 13,
			createdAt = "11/02/2026")
	@Clean({"ProfissionalAreaVegetal:85215246840",
			"EstabelecimentoAgropecuario:Fazenda Campo Belo",
			"UnidadeAdministrativa:Coordenadoria Regional Itaguara",
			"ProfissionalServicoOficial:85215246840",
			"PessoaFisica:85215246840"})
	public void testFluxoSimplesPTV() {
		LOGGER.trace("Salva uma nova Pessoa Física que será vinculada à Pessoa Jurídica.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva uma nova Unidade Administrativa para ser vinculada ao profissional.");
		JSONObject unidadeAdministrativaCreate = UnidadeAdministrativaAPITestCase.novo(TestUtils.jsonFromFile(UnidadeAdministrativaAPITestCase.FILE_PATH + "create-coordenadoria.json"));

		LOGGER.trace("Salva um novo Estabelecimento Agropecuário.");
		JSONObject estabelecimentoCreate = EstabelecimentoAgropecuarioAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "estabelecimento-agropecuario.json"),
				Pair.of("pessoaList[0]", pessoaFisicaCreate));

		LOGGER.trace("Salva o Profissional de Serviço Oficial.");
		ProfissionalServicoOficialAPITestCase.novo(TestUtils.jsonFromFile(ProfissionalServicoOficialAPITestCase.FILE_PATH + "create.json"),
				Pair.of("pessoaFisica.id", pessoaFisicaCreate.getInt("id")),
				Pair.of("unidadeAdministrativa.id", unidadeAdministrativaCreate.getInt("id"))
		);

		LOGGER.trace("Salva um novo Profissional da Área Vegetal.");
		JSONObject resultCreate = novo(TestUtils.jsonFromFile(FILE_PATH + "create-ptv.json"),
				Pair.of("pessoaFisica.id", pessoaFisicaCreate.getInt("id")),
				Pair.of("coordenadoriaRegional.id",unidadeAdministrativaCreate.getInt("id")),
				Pair.of("estabelecimentoAgropecuarioList[0].id", estabelecimentoCreate.getInt("id"))
		);
		Integer createdId = resultCreate.optInt("id");
		LOGGER.debug("Created Id: {}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Busca pelo novo Profissional e verifica se os resultados são trazidos de acordo com o esperado.");
		JSONObject resultGet = get(API_PATH + "/" + resultCreate.getInt("id"), 200, null, JSONObject.class);
		JSONObject expectedResult = TestUtils.jsonFromFile(FILE_PATH + "create-ptv-result.json");
		this.assertJsonContains(resultGet, expectedResult);

		LOGGER.trace("Faz a edição do Profissional e verifica o resultado.");
		resultCreate.put("status", "INATIVO");
		resultCreate.put("profissionalAreaVegetalPragaList", JSONObject.NULL);
		JSONObject resultPut = put(API_PATH + "/" + resultCreate.getInt("id"), 202, resultGet, JSONObject.class);
		expectedResult.put("version", 1);
		this.assertJsonContains(resultPut, expectedResult);
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida as regras de negócio relacionadas à edição de um Profissional da Área Vegetal com habilitação do tipo CFO.",
			sprint = 13,
			createdAt = "11/02/2026",
			cards = {4558, 4661, 4490 })
	@Clean({"ProfissionalAreaVegetal:85215246840",
			"UnidadeAdministrativa:Coordenadoria Regional Itaguara",
			"PessoaFisica:85215246840",
			"Praga:ExemplariusPragus",
			"Praga:EmpoascaKraemeri"})
	public void testFluxoEdicaoCFO() {
		LOGGER.trace("Salva uma nova Pessoa Física que será vinculada à Pessoa Jurídica.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva uma nova Unidade Administrativa para ser vinculada ao profissional.");
		JSONObject unidadeAdministrativaCreate = UnidadeAdministrativaAPITestCase.novo(TestUtils.jsonFromFile(UnidadeAdministrativaAPITestCase.FILE_PATH + "create-coordenadoria.json"));

		LOGGER.trace("Salva uma nova Praga que será vinculada ao Profissional Vegetal.");
		JSONObject pragaCreate = PragaAPITestCase.novo(TestUtils.jsonFromFile(PragaAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Salva uma segunda Praga que será utilizada na edição.");
		JSONObject pragaEdit = PragaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH+ "praga.json"));

		LOGGER.trace("Salva um novo Profissional da Área Vegetal.");
		JSONObject resultCreate = novo(TestUtils.jsonFromFile(FILE_PATH + "create.json"),
				Pair.of("pessoaFisica.id", pessoaFisicaCreate.getInt("id")),
				Pair.of("coordenadoriaRegional.id",unidadeAdministrativaCreate.getInt("id")),
				Pair.of("profissionalAreaVegetalPragaList[0].praga", pragaCreate)
		);
		Integer createdId = resultCreate.getInt("id");
		LOGGER.debug("Created Id: {}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Busca pelo Profissional recém cadastrado.");
		JSONObject resultGet = get(API_PATH + "/" + createdId, 200, null, JSONObject.class);

		LOGGER.trace("Adiciona uma Praga à lista e verifica se a adição foi feita corretamente.");
		JSONObject pragaList = new JSONObject();
		pragaList.put("dataVencimentoHabilitacao", "2029-03-15");
		pragaList.put("dataCursoHabilitacao", "2024-03-15");
		pragaList.put("praga", pragaEdit);
		resultGet.getJSONArray("profissionalAreaVegetalPragaList").put(pragaList);
		JSONObject resultPut = put(API_PATH + "/" + createdId, 202, resultGet, JSONObject.class);
		assertEquals(2, resultPut.getJSONArray("profissionalAreaVegetalPragaList").length());

		LOGGER.trace("Remove todas as Pragas da lista e verifica o resultado.");
		resultGet.put("profissionalAreaVegetalPragaList", new JSONArray());
		resultPut = put(API_PATH + "/" + createdId, 202, resultGet, JSONObject.class);
		assertEquals(0, resultPut.getJSONArray("profissionalAreaVegetalPragaList").length());
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida as regras de negócio relacionadas à edição de um Profissional da Área Vegetal com habilitação do tipo PTV.",
			sprint = 13,
			createdAt = "11/02/2026")
	@Clean({"ProfissionalAreaVegetal:85215246840",
			"EstabelecimentoAgropecuario:Fazenda Campo Belo",
			"EstabelecimentoAgropecuario:Casa Boa Esperança",
			"UnidadeAdministrativa:Coordenadoria Regional Itaguara",
			"ProfissionalServicoOficial:85215246840",
			"PessoaFisica:85215246840"})
	public void testFluxoEdicaoPTV() {
		LOGGER.trace("Salva uma nova Pessoa Física que será vinculada à Pessoa Jurídica.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva uma nova Unidade Administrativa para ser vinculada ao profissional.");
		JSONObject unidadeAdministrativaCreate = UnidadeAdministrativaAPITestCase.novo(TestUtils.jsonFromFile(UnidadeAdministrativaAPITestCase.FILE_PATH + "create-coordenadoria.json"));

		LOGGER.trace("Salva um novo Estabelecimento Agropecuário.");
		JSONObject estabelecimentoCreate = EstabelecimentoAgropecuarioAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "estabelecimento-agropecuario.json"),
				Pair.of("pessoaList[0]", pessoaFisicaCreate));

		LOGGER.trace("Salva um segundo Estabelecimento que será utilizada na edição.");
		JSONObject estabelecimentoEdit = EstabelecimentoAgropecuarioAPITestCase.novo(TestUtils.jsonFromFile(EstabelecimentoAgropecuarioAPITestCase.FILE_PATH + "create.json"),
				Pair.of("pessoaList[0]", pessoaFisicaCreate));

		LOGGER.trace("Salva o Profissional de Serviço Oficial.");
		ProfissionalServicoOficialAPITestCase.novo(TestUtils.jsonFromFile(ProfissionalServicoOficialAPITestCase.FILE_PATH + "create.json"),
				Pair.of("pessoaFisica.id", pessoaFisicaCreate.getInt("id")),
				Pair.of("unidadeAdministrativa.id", unidadeAdministrativaCreate.getInt("id"))
		);

		LOGGER.trace("Salva um novo Profissional da Área Vegetal.");
		JSONObject resultCreate = novo(TestUtils.jsonFromFile(FILE_PATH + "create-ptv.json"),
				Pair.of("pessoaFisica.id", pessoaFisicaCreate.getInt("id")),
				Pair.of("coordenadoriaRegional.id",unidadeAdministrativaCreate.getInt("id")),
				Pair.of("estabelecimentoAgropecuarioList[0].id", estabelecimentoCreate.getInt("id"))
		);
		Integer createdId = resultCreate.optInt("id");
		LOGGER.debug("Created Id: {}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Busca pelo Profissional recém cadastrado.");
		JSONObject resultGet = get(API_PATH + "/" + createdId, 200, null, JSONObject.class);

		LOGGER.trace("Adiciona um Estabelecimento à lista e verifica se a adição foi feita corretamente.");
		resultGet.getJSONArray("estabelecimentoAgropecuarioList").put(estabelecimentoEdit);
		JSONObject resultPut = put(API_PATH + "/" + createdId, 202, resultGet, JSONObject.class);
		assertEquals(2, resultPut.getJSONArray("estabelecimentoAgropecuarioList").length());

		LOGGER.trace("Remove todos os Estabelecimentos da lista e verifica o resultado.");
		resultGet.put("estabelecimentoAgropecuarioList", new JSONArray());
		resultPut = put(API_PATH + "/" + createdId, 202, resultGet, JSONObject.class);
		assertEquals(0, resultPut.getJSONArray("estabelecimentoAgropecuarioList").length());
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida o fluxo básico de criação, consulta e edição de um Profissional da Área Vegetal com habilitação do tipo CFO.",
			sprint = 13,
			cards = {4281, 4340, 4341, 5024},
			createdAt = "11/02/2026")
	@Clean({"ProfissionalAreaVegetal:85215246840",
			"UnidadeAdministrativa:Coordenadoria Regional Itaguara",
			"PessoaFisica:85215246840",
			"Praga:ExemplariusPragus"})
	public void testValidacaoVinculos() {
		LOGGER.trace("Salva uma nova Pessoa Física que será vinculada à Pessoa Jurídica.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva uma nova Unidade Administrativa para ser vinculada ao profissional.");
		JSONObject unidadeAdministrativaCreate = UnidadeAdministrativaAPITestCase.novo(TestUtils.jsonFromFile(UnidadeAdministrativaAPITestCase.FILE_PATH + "create-coordenadoria.json"));

		LOGGER.trace("Salva uma nova Praga que será vinculada ao Profissional Vegetal.");
		JSONObject pragaCreate = PragaAPITestCase.novo(TestUtils.jsonFromFile(PragaAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Salva um novo Profissional da Área Vegetal.");
		JSONObject resultCreate = novo(TestUtils.jsonFromFile(FILE_PATH + "create.json"),
				Pair.of("pessoaFisica.id", pessoaFisicaCreate.getInt("id")),
				Pair.of("coordenadoriaRegional.id",unidadeAdministrativaCreate.getInt("id")),
				Pair.of("profissionalAreaVegetalPragaList[0].praga", pragaCreate)
		);
		Integer createdId = resultCreate.optInt("id");
		LOGGER.debug("Created Id: {}", createdId);
		assertNotNull(createdId);

		int pessoaFisicaId = pessoaFisicaCreate.getInt("id");
		JSONObject resultGetPessoa = get(PessoaFisicaAPITestCase.API_PATH + "/" + pessoaFisicaId, 200, null, JSONObject.class);
		resultGetPessoa.put("status", "INATIVO");
		String errorMessage = put(PessoaFisicaAPITestCase.API_PATH + "/" + pessoaFisicaId, 409, resultGetPessoa, JSONObject.class).getString("message");
		this.assertContainsOrER(errorMessage, "Não é possível inativar a Pessoa Física, pois ela está vinculada a um Profissional de Área Vegetal ATIVO");

		LOGGER.trace("Tenta Inativar a Unidade Administrativa e espera que retorne erro de vínculo.");
		int unidadeAdministrativaId = unidadeAdministrativaCreate.getInt("id");
		JSONObject resultGetUnidade = get(UnidadeAdministrativaAPITestCase.API_PATH + "/" + unidadeAdministrativaId, 200, null, JSONObject.class);
		resultGetUnidade.put("status", "INATIVO");
		errorMessage = put(UnidadeAdministrativaAPITestCase.API_PATH + "/" + unidadeAdministrativaId, 409, resultGetUnidade, JSONObject.class).getString("message");
		this.assertContainsOrER(errorMessage, "Não é possível inativar a unidade administrativa pois existem profissionais da área vegetal ATIVOS vinculados a ela");

		LOGGER.trace("Tenta Inativar a Praga e espera que retorne erro de vínculo.");
		int pragaId = pragaCreate.getInt("id");
		JSONObject resultGetPraga = get(PragaAPITestCase.API_PATH + "/" + pragaId, 200, null, JSONObject.class);
		resultGetPraga.put("status", "INATIVO");
		errorMessage = put(PragaAPITestCase.API_PATH + "/" + pragaId, 409, resultGetPraga, JSONObject.class).getString("message");
		this.assertContainsOrER(errorMessage, "Não é possível inativar a praga pois existem profissionais da área vegetal ATIVOS vinculados a ela");

		LOGGER.trace("Inativa o Profisisonal de Área Vegetal.");
		JSONObject resultGet = get(API_PATH + "/" + createdId, 200, null, JSONObject.class);
		resultGet.put("status", "INATIVO");
		put(API_PATH + "/" + createdId, 200, resultGet, JSONObject.class);

		LOGGER.trace("Inativa a Pessoa Física, dessa vez esperando sucesso pois o Profissional está inativo.");
		put(PessoaFisicaAPITestCase.API_PATH + "/" + pessoaFisicaId, 200, resultGetPessoa, JSONObject.class);

		LOGGER.trace("Inativa a Unidade Administrativa, dessa vez esperando sucesso pois o Profissional está inativo.");
		put(UnidadeAdministrativaAPITestCase.API_PATH + "/" + unidadeAdministrativaId, 200, resultGetUnidade, JSONObject.class);

		LOGGER.trace("Por fim, inativa a Praga vinculada.");
		put(PragaAPITestCase.API_PATH + "/" + pragaId, 200, resultGetPraga, JSONObject.class);
	}
}