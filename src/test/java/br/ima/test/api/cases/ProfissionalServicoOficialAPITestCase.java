package br.ima.test.api.cases;

import br.ima.test.api.IMAAPITestCase;
import br.zettalenium.test.core.TestUtils;
import br.zettalenium.test.core.db.Clean;
import br.zettalenium.test.core.db.CleanIgnored;
import br.zettalenium.test.core.documentation.ZettaTest;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONObject;
import org.testng.annotations.Test;
import java.util.Optional;
import static br.zettalenium.test.core.BasicRest.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class ProfissionalServicoOficialAPITestCase extends IMAAPITestCase {
	private static final Logger LOGGER = LogManager.getLogger(ProfissionalServicoOficialAPITestCase.class);

	public static final String API_PATH = "/profissionalservicooficial";
	public static final String FILE_PATH = "profissionalservicooficial/";

	@SafeVarargs
	public static JSONObject novo(JSONObject profissionalServicoOficial, Pair<String,Object>... others) {
		LOGGER.trace("Caso 'others' seja diferente de null, sobrescreve o JSON.");
		TestUtils.applyOverrides(profissionalServicoOficial, others);

		LOGGER.trace("Salva um novo Profissional de Serviço Oficial.");
		return post(API_PATH, 201, profissionalServicoOficial, JSONObject.class);
	}

	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinícius Pereira",
			description = "Método que busca todos e confere se o busca individual retorna os mesmos resultados.",
			createdAt = "28/01/2026",
			sprint = 12)
	@CleanIgnored()
	public void testFluxoFindAllAndCheck() {
		LOGGER.trace("Buscando todos os profissionais e depois buscando individualmente para comparar os resultados.");
		super.testFluxoFindAllAndCheck(API_PATH, Optional.of("content"));
	}


	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinícius Pereira",
			description = "Valida o fluxo básico de criação, consulta e edição de um Profissional de Serviço Oficial.",
			createdAt = "28/01/2026",
			sprint = 12)
	@Clean({"ProfissionalServicoOficial:09668406079",
			"PessoaFisica:09668406079",
			"UnidadeAdministrativa:Coordenadoria Regional Itaguara"})
	public void testFluxoSimples() {
		LOGGER.trace("Criando uma Pessoa Física pela API para associar ao Profissional de Serviço Oficial.");
		JSONObject pessoaFisica = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Criando uma Unidade Administrativa pela API para associar ao Profissional de Serviço Oficial.");
		JSONObject unidadeAdministrativa = UnidadeAdministrativaAPITestCase.novo(TestUtils.jsonFromFile(UnidadeAdministrativaAPITestCase.FILE_PATH + "create-coordenadoria.json"));

		LOGGER.trace("Carregando o JSON base de criação do Profissional de Serviço Oficial.");
		JSONObject profissional = TestUtils.jsonFromFile(FILE_PATH + "create.json");

		LOGGER.trace("Criando o Profissional de Serviço Oficial.");
		JSONObject resultCreate = novo(profissional,
				Pair.of("pessoaFisica.id", pessoaFisica.getInt("id")),
				Pair.of("unidadeAdministrativa.id", unidadeAdministrativa.getInt("id"))
		);
		Integer createdId = resultCreate.optInt("id");
		LOGGER.debug("Profissional de Serviço Oficial criado com id={}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Buscando e verificando os dados do cadastro.");
		JSONObject expectedResult = TestUtils.jsonFromFile(FILE_PATH + "create-result.json");
		expectedResult.put("id", createdId);

		expectedResult.getJSONObject("pessoaFisica").put("id", resultCreate.getJSONObject("pessoaFisica").getInt("id"));
		expectedResult.getJSONObject("unidadeAdministrativa").put("id", resultCreate.getJSONObject("unidadeAdministrativa").getInt("id"));

		JSONObject resultGet = get(API_PATH + "/" + createdId, 200, null, JSONObject.class);
		this.assertJsonContains(resultGet, expectedResult);

		LOGGER.trace("Editando o Profissional de Serviço Oficial alterando observação e MASP.");
		resultCreate.put("masp", "1017185-8");
		resultCreate.put("observacao", "Novo valor do MASP do profissional");
		JSONObject resultPut = put(API_PATH + "/" + createdId, 202, resultCreate, JSONObject.class);
		expectedResult.put("version", 1);
		expectedResult.put("masp", "1017185-8");
		expectedResult.put("observacao", "Novo valor do MASP do profissional");
		this.assertJsonContains(resultPut, expectedResult);

		LOGGER.trace("Validando se a edição foi realizada corretamente.");
		JSONObject expectedPut = TestUtils.jsonFromFile(FILE_PATH + "result-edit.json");
		expectedPut.put("id", createdId);
		this.assertJsonContains(resultPut, expectedPut);
	}


	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinícius Pereira",
			description = "Valida que não é possível cadastrar o mesmo profissional de serviço oficial duas vezes.",
			createdAt = "29/01/2026",
			sprint = 12)
	@Clean({"ProfissionalServicoOficial:09668406079",
			"PessoaFisica:09668406079",
			"UnidadeAdministrativa:Coordenadoria Regional Itaguara"})
	public void testValidacaoProfissionalDuplicado() {
		LOGGER.trace("Criando uma Pessoa Física pela API para associar ao Profissional de Serviço Oficial.");
		JSONObject pessoaFisica = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Criando uma Unidade Administrativa pela API para associar ao Profissional de Serviço Oficial.");
		JSONObject unidadeAdministrativa = UnidadeAdministrativaAPITestCase.novo(TestUtils.jsonFromFile(UnidadeAdministrativaAPITestCase.FILE_PATH + "create-coordenadoria.json"));

		LOGGER.trace("Salva o primeiro Profissional de Serviço Oficial.");
		JSONObject resultCreate = novo( TestUtils.jsonFromFile(FILE_PATH + "create.json"),
				Pair.of("pessoaFisica.id", pessoaFisica.getInt("id")),
				Pair.of("unidadeAdministrativa.id", unidadeAdministrativa.getInt("id"))
		);
		Integer createdId = resultCreate.optInt("id");
		assertNotNull(createdId);

		LOGGER.trace("Tenta salvar novamente (reusando o payload) e espera que o sistema retorne erro.");
		resultCreate.remove("id");
		String errorMessage = post(API_PATH, 409, resultCreate, JSONObject.class).getString("message");

		LOGGER.trace("Validando a mensagem de erro de unicidade.");
		assertContainsOrER(errorMessage, "Já existe um cadastro de profissional serviço oficial para a pessoa física selecionada");
	}


	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinícius Pereira",
			description = "Valida a obrigatoriedade condicional do MASP ao alterar o tipo de serviço de Federal para Estadual.",
			createdAt = "29/01/2026",
			sprint = 12)
	@Clean({"ProfissionalServicoOficial:09668406079",
			"PessoaFisica:09668406079",
			"UnidadeAdministrativa:Coordenadoria Regional Itaguara"})
	public void testFluxoMaspFederalParaEstadual() {
		LOGGER.trace("Criando uma Pessoa Física pela API para associar ao Profissional de Serviço Oficial.");
		JSONObject pessoaFisica = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Criando uma Unidade Administrativa pela API para associar ao Profissional de Serviço Oficial.");
		JSONObject unidadeAdministrativa = UnidadeAdministrativaAPITestCase.novo(TestUtils.jsonFromFile(UnidadeAdministrativaAPITestCase.FILE_PATH + "create-coordenadoria.json"));

		LOGGER.trace("Carregando o JSON base e preparando para cenário FEDERAL.");
		JSONObject profissionalJson = TestUtils.jsonFromFile(FILE_PATH + "create.json");

		LOGGER.trace("Ajustando o JSON para criar como FEDERAL e remover o MASP.");
		profissionalJson.remove("masp");
		profissionalJson.put("servicoOficial", "FEDERAL");

		LOGGER.trace("Criando o Profissional de Serviço Oficial como FEDERAL.");
		JSONObject resultCreate = novo(profissionalJson,
				Pair.of("pessoaFisica.id", pessoaFisica.getInt("id")),
				Pair.of("unidadeAdministrativa.id", unidadeAdministrativa.getInt("id"))
		);
		Integer idProfissional = resultCreate.optInt("id");
		assertNotNull(idProfissional);

		LOGGER.trace("Alterando o tipo de serviço para ESTADUAL sem o MASP.");
		resultCreate.remove("masp");
		resultCreate.put("servicoOficial", "ESTADUAL");

		LOGGER.trace("Enviando um PUT sem o MASP");
		JSONObject resultError = put(API_PATH + "/" + idProfissional, 409, resultCreate, JSONObject.class);
		String errorMessage = resultError.optString("message", resultError.toString());
		assertContainsOrER(errorMessage.toLowerCase(), "masp");

		LOGGER.trace("Corrigindo o JSON e adicionando o MASP obrigatório para ESTADUAL.");
		resultCreate.put("masp", "1017185-8");

		LOGGER.trace("Enviando o JSON corrigido.");
		JSONObject resultUpdate = put(API_PATH + "/" + idProfissional, 202, resultCreate, JSONObject.class);

		LOGGER.trace("Validando se a edição foi realizada corretamente.");
		JSONObject expectedPut = new JSONObject();
		expectedPut.put("version", 1);
		expectedPut.put("servicoOficial", "ESTADUAL");
		expectedPut.put("masp", "1017185-8");
		this.assertJsonContains(resultUpdate, expectedPut);
	}


	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinícius Pereira",
			description = "Valida que não é possível inativar uma Pessoa Física vinculada a um Profissional Ativo. Após inativar o Profissional, permite inativar a Pessoa.",
			createdAt = "29/01/2026",
			sprint = 12,
			cards = {3875})
	@Clean({"ProfissionalServicoOficial:09668406079",
			"PessoaFisica:09668406079",
			"UnidadeAdministrativa:Coordenadoria Regional Itaguara"})
	public void testValidacaoInativacaoPessoaVinculada() {
		LOGGER.trace("Criando uma Pessoa Física pela API para associar ao Profissional de Serviço Oficial.");
		JSONObject pessoaFisica = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Criando uma Unidade Administrativa pela API para associar ao Profissional de Serviço Oficial.");
		JSONObject unidadeAdministrativa = UnidadeAdministrativaAPITestCase.novo(TestUtils.jsonFromFile(UnidadeAdministrativaAPITestCase.FILE_PATH + "create-coordenadoria.json"));

		LOGGER.trace("Criando o Profissional de Serviço Oficial.");
		JSONObject resultCreate = novo(TestUtils.jsonFromFile(FILE_PATH + "create.json"),
				Pair.of("pessoaFisica.id", pessoaFisica.getInt("id")),
				Pair.of("unidadeAdministrativa.id", unidadeAdministrativa.getInt("id"))
		);
		Integer createdId = resultCreate.optInt("id");
		assertNotNull(createdId);

		LOGGER.trace("Buscando o profissional para obter o ID da pessoa física vinculada.");
		JSONObject resultGet = get(API_PATH + "/" + createdId, 200, null, JSONObject.class);

		int pessoaId = resultGet.getJSONObject("pessoaFisica").getInt("id");

		LOGGER.trace("Carregando o payload completo da Pessoa Física.");
		JSONObject pessoa = get(PessoaFisicaAPITestCase.API_PATH + "/" + pessoaId, 200, null, JSONObject.class);

		LOGGER.trace("Tentando inativar a pessoa vinculada e esperando erro.");
		pessoa.put("status", "INATIVO");

		String errorMessage = put(PessoaFisicaAPITestCase.API_PATH + "/" + pessoaId, 409, pessoa, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, "Não é possível inativar a Pessoa Física, pois ela está vinculada a um Profissional de Serviço Oficial ATIVO");

		LOGGER.trace("Inativando o Profissional de Serviço Oficial.");
		resultGet.put("status", "INATIVO");
		JSONObject resultPut = put(API_PATH + "/" + createdId, 202, resultGet, JSONObject.class);

		LOGGER.trace("Validando se o Profissional foi inativado corretamente.");
		JSONObject expectedPut = new JSONObject();
		expectedPut.put("id", createdId).put("version", 1).put("status", "INATIVO");
		this.assertJsonContains(resultPut, expectedPut);

		LOGGER.trace("Inativando a Pessoa Física agora esperando sucesso.");
		put(PessoaFisicaAPITestCase.API_PATH + "/" + pessoaId, 200, pessoa, JSONObject.class);
	}


	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinícius Pereira",
			description = "Valida a obrigatoriedade da Unidade Administrativa na criação do Profissional.",
			createdAt = "29/01/2026",
			sprint = 12,
			cards = {3876})
	@Clean({"ProfissionalServicoOficial:09668406079",
			"PessoaFisica:09668406079",
			"UnidadeAdministrativa:Coordenadoria Regional Itaguara"})
	public void testValidacaoUnidadeAdministrativaObrigatoria() {
		LOGGER.trace("Carregando o JSON base.");
		JSONObject profissionalJson = TestUtils.jsonFromFile(FILE_PATH + "create.json");

		LOGGER.trace("Criando apenas a Pessoa Física necessária.");
		JSONObject pessoaFisica = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create.json"));
		profissionalJson.getJSONObject("pessoaFisica").put("id", pessoaFisica.getInt("id"));

		LOGGER.trace("Removendo a Unidade Administrativa do JSON.");
		profissionalJson.remove("unidadeAdministrativa");

		LOGGER.trace("Enviando POST sem Unidade Administrativa.");
		JSONObject resultError = post(API_PATH, 400, profissionalJson, JSONObject.class);

		LOGGER.trace("Extraindo a mensagem de erro retornada dentro do array.");
		String errorMessage = resultError.getJSONArray("errors").getJSONObject(0).getString("message");

		LOGGER.trace("Mensagem limpa recebida: {}", errorMessage);
		assertContainsOrER(errorMessage, "Unidade administrativa é obrigatória");
	}
}
