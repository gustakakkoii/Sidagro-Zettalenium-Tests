package br.ima.test.api.cases;

import static br.zettalenium.test.core.BasicRest.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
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

public class ExploracaoPecuariaAPITestCase extends IMAAPITestCase {
	private static final Logger LOGGER = LogManager.getLogger(ExploracaoPecuariaAPITestCase.class);

	public static final String API_PATH = "/exploracaopecuaria";
	public static final String FILE_PATH = "exploracaopecuaria/";

	@SafeVarargs
	public static JSONObject novo(JSONObject exploracaoPecuaria, Pair<String,Object>... others) {
		LOGGER.trace("Caso 'others' seja diferente de null, sobrescreve o JSON.");
		TestUtils.applyOverrides(exploracaoPecuaria, others);

		LOGGER.trace("Salva uma nova Exploração Pecuária.");
		return post(API_PATH, 201, exploracaoPecuaria, JSONObject.class);
	}

	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinícius Pereira",
			description = "Método que busca todos e confere se o busca individual retorna os mesmos resultados",
			createdAt = "14/01/2026",
			sprint = 11)
	@CleanIgnored()
	public void testFluxoFindAllAndCheck() {
		LOGGER.trace("Buscando todas as explorações e depois buscando individualmente para comparar os resultados.");
		super.testFluxoFindAllAndCheck(API_PATH, Optional.of("content"));
	}

	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinícius Pereira",
			description = "Valida o fluxo básico de criação, consulta e edição de uma exploração pecuária.",
			createdAt = "14/01/2026",
			sprint = 11,
			cards = {3597, 3618})
	@Clean({"ExploracaoPecuaria:5300100213",
			"EstabelecimentoAgropecuario:Fazenda Campo Belo",
			"PessoaFisica:85215246840",
			"PessoaJuridica:91900830000120",
			"Especie:5300100213"})
	public void testFluxoSimples() {
		LOGGER.trace("Salva uma nova Pessoa Física que será vinculada à Pessoa Jurídica.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva uma nova Pessoa Jurídica que será vinculada ao Estabelecimento.");
		JSONObject pessoaJuridicaCreate = PessoaJuridicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pj1.json"),
				Pair.of("representanteLegalList[0].pessoaFisica.id", pessoaFisicaCreate.getInt("id")));

		LOGGER.trace("Salva um novo Estabelecimento Agropecuário que será vinculado à Exploração Pecuária.");
		JSONObject estabelecimentoAgropecuarioCreate = EstabelecimentoAgropecuarioAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "estabelecimento-agropecuario.json"),
				Pair.of("pessoaList[0]", pessoaFisicaCreate),
				Pair.of("pessoaList[1]", pessoaJuridicaCreate)
		);

		LOGGER.trace("Salva uma nova Espécie que será vinculada à Exploração Pecuária.");
		JSONObject especieCreate = EspecieAPITestCase.novo(TestUtils.jsonFromFile(EspecieAPITestCase.FILE_PATH + "create-especie-exploracao.json"));

		LOGGER.trace("Carregando o JSON base de criação da Exploração Pecuária.");
		JSONObject exploracaoPecuaria = TestUtils.jsonFromFile(FILE_PATH + "create.json");

		LOGGER.trace("Criando a Exploração Pecuária.");
		JSONObject resultCreate = novo(exploracaoPecuaria,
				Pair.of("estabelecimentoAgropecuario.id", estabelecimentoAgropecuarioCreate.getInt("id")),
				Pair.of("especie.id", especieCreate.getInt("id")),
				Pair.of("pessoaExploracaoPecuariaList[0].pessoa.id", pessoaJuridicaCreate.getInt("id"))
		);
		Integer createdId = resultCreate.optInt("id");
		LOGGER.debug("Exploração Pecuária criada com id={}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Busca e verifica os dados");
		JSONObject expectedResult = TestUtils.jsonFromFile(FILE_PATH + "create-result.json");
		expectedResult.put("id", createdId);
		expectedResult.getJSONObject("especie").put("id", resultCreate.getJSONObject("especie").getInt("id"));
		expectedResult.getJSONObject("estabelecimentoAgropecuario").put("id", resultCreate.getJSONObject("estabelecimentoAgropecuario").getInt("id"));
		JSONObject resultGet = get(API_PATH + "/" + createdId, 200, null, JSONObject.class);
		this.assertJsonContains(resultGet, expectedResult);

		LOGGER.trace("Editando a Exploração Pecuária alterando a área útil de exploração.");
		JSONObject updateJson = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		updateJson.put("id", createdId);
		updateJson.getJSONObject("estabelecimentoAgropecuario").put("id", resultCreate.getJSONObject("estabelecimentoAgropecuario").getInt("id"));
		updateJson.getJSONObject("especie").put("id", resultCreate.getJSONObject("especie").getInt("id"));
		updateJson.getJSONArray("pessoaExploracaoPecuariaList").getJSONObject(0).getJSONObject("pessoa")
				.put("id", resultCreate.getJSONArray("pessoaExploracaoPecuariaList").getJSONObject(0).getJSONObject("pessoa").getInt("id"));
		updateJson.put("areaUtilExploracao", 800.0);
		JSONObject resultPut = put(API_PATH + "/" + createdId, 202, updateJson, JSONObject.class);

		LOGGER.trace("Validando se a edição foi realizada corretamente.");
		JSONObject expectedPut = new JSONObject();
		expectedPut.put("id", createdId).put("version", 1).put("areaUtilExploracao", 800.0);
		this.assertJsonContains(resultPut, expectedPut);
	}

	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinícius Pereira",
			description = "Valida que não é possível cadastrar a mesma exploração pecuária duas vezes.",
			createdAt = "15/01/2026",
			sprint = 11)
	@Clean({"ExploracaoPecuaria:5300100213",
			"EstabelecimentoAgropecuario:Fazenda Campo Belo",
			"PessoaFisica:85215246840",
			"PessoaJuridica:91900830000120",
			"Especie:5300100213"})
	public void testValidacaoExploracaoDuplicada() {
		LOGGER.trace("Salva uma nova Pessoa Física que será vinculada à Pessoa Jurídica.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva uma nova Pessoa Jurídica que será vinculada ao Estabelecimento.");
		JSONObject pessoaJuridicaCreate = PessoaJuridicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pj1.json"),
				Pair.of("representanteLegalList[0].pessoaFisica.id", pessoaFisicaCreate.getInt("id")));

		LOGGER.trace("Salva um novo Estabelecimento Agropecuário que será vinculado à Exploração Pecuária.");
		JSONObject estabelecimentoAgropecuarioCreate = EstabelecimentoAgropecuarioAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "estabelecimento-agropecuario.json"),
				Pair.of("pessoaList[0]", pessoaFisicaCreate),
				Pair.of("pessoaList[1]", pessoaJuridicaCreate)
		);

		LOGGER.trace("Salva uma nova Espécie que será vinculada à Exploração Pecuária.");
		JSONObject especieCreate = EspecieAPITestCase.novo(TestUtils.jsonFromFile(EspecieAPITestCase.FILE_PATH + "create-especie-exploracao.json"));

		LOGGER.trace("Carregando o JSON base de criação da Exploração Pecuária.");
		JSONObject exploracaoPecuaria = TestUtils.jsonFromFile(FILE_PATH + "create.json");

		LOGGER.trace("Criando a Exploração Pecuária.");
		JSONObject resultCreate = novo(exploracaoPecuaria,
				Pair.of("estabelecimentoAgropecuario.id", estabelecimentoAgropecuarioCreate.getInt("id")),
				Pair.of("especie.id", especieCreate.getInt("id")),
				Pair.of("pessoaExploracaoPecuariaList[0].pessoa.id", pessoaJuridicaCreate.getInt("id"))
		);

		Integer createdId = resultCreate.optInt("id");
		assertNotNull(createdId);

		LOGGER.trace("Tenta salvar novamente e espera que o sistema retorne erro.");
		resultCreate.remove("id");

		LOGGER.trace("Validando se a mensagem de erro de duplicidade é retornada corretamente.");
		JSONObject resultGet = get(API_PATH + "/" + createdId, 200, null, JSONObject.class);
		String errorMessage = post(API_PATH, 409, resultCreate, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, String.format("O produtor '%s' já possui uma exploração pecuária da espécie '%s' para o estabelecimento '%s'",
				resultGet.getJSONArray("pessoaExploracaoPecuariaList").getJSONObject(0).getJSONObject("pessoa").get("nome"),
				resultGet.getJSONObject("especie").get("nomeEspecie"), resultGet.getJSONObject("estabelecimentoAgropecuario").get("nomeEstabelecimento"))
		);
	}

	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinícius Pereira",
			description = "Valida que, quando todos os produtores são proprietários do estabelecimento, a exploração não exige data de vencimento.",
			createdAt = "16/01/2026",
			sprint = 11)
	@Clean({"ExploracaoPecuaria:5300100213",
			"EstabelecimentoAgropecuario:Fazenda Campo Belo",
			"PessoaFisica:85215246840",
			"PessoaJuridica:91900830000120",
			"Especie:5300100213"})
	public void testCadastroExploracaoProdutorNaoExigeDataVencimento() {
		LOGGER.trace("Salva uma nova Pessoa Física que será vinculada à Pessoa Jurídica.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva uma nova Pessoa Jurídica que será vinculada ao Estabelecimento.");
		JSONObject pessoaJuridicaCreate = PessoaJuridicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pj1.json"),
				Pair.of("representanteLegalList[0].pessoaFisica.id", pessoaFisicaCreate.getInt("id")));

		LOGGER.trace("Salva um novo Estabelecimento Agropecuário que será vinculado à Exploração Pecuária.");
		JSONObject estabelecimentoAgropecuarioCreate = EstabelecimentoAgropecuarioAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "estabelecimento-agropecuario.json"),
				Pair.of("pessoaList[0]", pessoaFisicaCreate),
				Pair.of("pessoaList[1]", pessoaJuridicaCreate)
		);

		LOGGER.trace("Salva uma nova Espécie que será vinculada à Exploração Pecuária.");
		JSONObject especieCreate = EspecieAPITestCase.novo(TestUtils.jsonFromFile(EspecieAPITestCase.FILE_PATH + "create-especie-exploracao.json"));

		LOGGER.trace("Carregando o JSON base de criação com produtor proprietário.");
		JSONObject exploracaoPecuaria = TestUtils.jsonFromFile(FILE_PATH + "create-proprietario.json");

		LOGGER.trace("Criando a Exploração Pecuária com produtor proprietário.");
		JSONObject resultCreate = novo(exploracaoPecuaria,
				Pair.of("estabelecimentoAgropecuario.id", estabelecimentoAgropecuarioCreate.getInt("id")),
				Pair.of("especie.id", especieCreate.getInt("id")),
				Pair.of("pessoaExploracaoPecuariaList[0].pessoa.id", pessoaJuridicaCreate.getInt("id"))
		);
		Integer createdId = resultCreate.optInt("id");
		assertNotNull(createdId);

		LOGGER.trace("Validando que a resposta do cadastro não traz data de vencimento preenchida.");
		JSONObject expectedCreate = new JSONObject();
		expectedCreate.put("id", createdId);
		expectedCreate.put("dataVencimento", JSONObject.NULL);
		this.assertJsonContains(resultCreate, expectedCreate);

		LOGGER.trace("Buscando a exploração criada para validar a persistência do comportamento.");
		JSONObject resultGet = get(API_PATH + "/" + createdId, 200, null, JSONObject.class);

		LOGGER.trace("Validando que a visualização não traz data de vencimento preenchida.");
		JSONObject expectedGet = new JSONObject();
		expectedGet.put("id", createdId);
		expectedGet.put("dataVencimento", JSONObject.NULL);
		this.assertJsonContains(resultGet, expectedGet);
	}

	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinícius Pereira",
			description = "Valida que não é possível cadastrar uma exploração pecuária sem pelo menos um produtor responsável.",
			createdAt = "16/01/2026",
			sprint = 11)
	@Clean({"ExploracaoPecuaria:5300100212",
			"EstabelecimentoAgropecuario:Casa Boa Esperança",
			"PessoaFisica:85215246840",
			"Especie:5300100212",
			"DivisaoMunicipal:DivisaoEstabelecimento"})
	public void testValidacaoExploracaoSemProdutorResponsavel() {
		LOGGER.trace("Salva uma nova Pessoa Física que será vinculada ao Estabelecimento Agropecuário.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva um novo Estabelecimento Agropecuário que será vinculado à Exploração Pecuária.");
		JSONObject estabelecimentoAgropecuarioCreate = EstabelecimentoAgropecuarioAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "estabelecimento-agropecuario.json"),
				Pair.of("pessoaList[0]", pessoaFisicaCreate)
		);

		LOGGER.trace("Carregando o JSON base de criação da Exploração Pecuária.");
		JSONObject exploracaoPecuaria = TestUtils.jsonFromFile(FILE_PATH + "create.json");

		LOGGER.trace("Criando uma Espécie pela API para associar à Exploração Pecuária.");
		JSONObject especie = EspecieAPITestCase.novo(TestUtils.jsonFromFile(EspecieAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Removendo a lista de produtores para simular exploração sem responsável.");
		exploracaoPecuaria.getJSONArray("pessoaExploracaoPecuariaList").remove(0);

		LOGGER.trace("Vinculando estabelecimento e espécie ao JSON da exploração.");
		exploracaoPecuaria.put("estabelecimentoAgropecuario", estabelecimentoAgropecuarioCreate).put("especie", especie);

		LOGGER.trace("Tentando cadastrar a exploração sem produtor e validando a mensagem de erro.");
		String errorMessage = post(API_PATH, 409, exploracaoPecuaria, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, "Deve ser informado pelo menos uma pessoa responsável pela exploração");
	}

	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinícius Pereira",
			description = "Valida que não é possível inativar Produtor, Estabelecimento ou Espécie vinculados a uma Exploração Ativa. Após inativar a Exploração, permite inativar as demais entidades.",
			createdAt = "16/01/2026",
			sprint = 11)
	@Clean({"ExploracaoPecuaria:5300100213",
			"EstabelecimentoAgropecuario:Fazenda Campo Belo",
			"PessoaFisica:85215246840",
			"PessoaJuridica:91900830000120",
			"Especie:5300100213"})
	public void testInativacaoEntidadesVinculadas() {
		LOGGER.trace("Salva uma nova Pessoa Física que será vinculada à Pessoa Jurídica.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva uma nova Pessoa Jurídica que será vinculada ao Estabelecimento.");
		JSONObject pessoaJuridicaCreate = PessoaJuridicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pj1.json"),
				Pair.of("representanteLegalList[0].pessoaFisica.id", pessoaFisicaCreate.getInt("id")));

		LOGGER.trace("Salva um novo Estabelecimento Agropecuário que será vinculado à Exploração Pecuária.");
		JSONObject estabelecimentoAgropecuarioCreate = EstabelecimentoAgropecuarioAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "estabelecimento-agropecuario.json"),
				Pair.of("pessoaList[0]", pessoaFisicaCreate),
				Pair.of("pessoaList[1]", pessoaJuridicaCreate)
		);

		LOGGER.trace("Salva uma nova Espécie que será vinculada à Exploração Pecuária.");
		JSONObject especieCreate = EspecieAPITestCase.novo(TestUtils.jsonFromFile(EspecieAPITestCase.FILE_PATH + "create-especie-exploracao.json"));

		LOGGER.trace("Carregando o JSON base de criação da Exploração Pecuária.");
		JSONObject exploracaoPecuaria = TestUtils.jsonFromFile(FILE_PATH + "create.json");

		LOGGER.trace("Criando a Exploração Pecuária.");
		JSONObject resultCreate = novo(exploracaoPecuaria,
				Pair.of("estabelecimentoAgropecuario.id", estabelecimentoAgropecuarioCreate.getInt("id")),
				Pair.of("especie.id", especieCreate.getInt("id")),
				Pair.of("pessoaExploracaoPecuariaList[0].pessoa.id", pessoaJuridicaCreate.getInt("id"))
		);
		Integer createdId = resultCreate.optInt("id");
		assertNotNull(createdId);

		LOGGER.trace("Buscando a exploração para obter os IDs das entidades vinculadas.");
		JSONObject resultGet = get(API_PATH + "/" + createdId, 200, null, JSONObject.class);

		int especieId = resultGet.getJSONObject("especie").getInt("id");
		int pessoaId = resultGet.getJSONArray("pessoaExploracaoPecuariaList").getJSONObject(0).getJSONObject("pessoa").getInt("id");
		int estabelecimentoId = resultGet.getJSONObject("estabelecimentoAgropecuario").getInt("id");

		LOGGER.trace("Carregando os payloads completos das entidades (necessário para PUT sem erro 400).");
		JSONObject especie = get(EspecieAPITestCase.API_PATH + "/" + especieId, 200, null, JSONObject.class);
		JSONObject pessoa = get(PessoaJuridicaAPITestCase.API_PATH + "/" + pessoaId, 200, null, JSONObject.class);
		JSONObject estabelecimentoAgropecuario = get(EstabelecimentoAgropecuarioAPITestCase.API_PATH + "/" + estabelecimentoId, 200, null, JSONObject.class);

		LOGGER.trace("Tentando inativar a espécie vinculada e esperando erro.");
		especie.put("status", "INATIVO");
		String errorMessage = put(EspecieAPITestCase.API_PATH + "/" + especieId, 409, especie, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, String.format("A espécie '%s' possui vínculo com uma ou mais explorações ATIVAS", especie.getString("nomeEspecie")));

		LOGGER.trace("Tentando inativar o produtor vinculado e esperando erro.");
		pessoa.put("status", "INATIVO");
		errorMessage = put(PessoaJuridicaAPITestCase.API_PATH + "/" + pessoaId, 409, pessoa, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, "Não é possível inativar a Pessoa Jurídica. Ela está associada a um ou mais Estabelecimentos Agropecuários que se encontram ATIVOS");

		LOGGER.trace("Tentando inativar o estabelecimento vinculado e esperando erro.");
		estabelecimentoAgropecuario.put("status", "INATIVO");
		estabelecimentoAgropecuario.put("nomeEstabelecimento", "Boa Esperança");
		errorMessage = put(EstabelecimentoAgropecuarioAPITestCase.API_PATH + "/" + estabelecimentoId, 409, estabelecimentoAgropecuario, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, "Não é possível inativar o Estabelecimento Agropecuário. Ele está associado a uma ou mais Explorações Pecuárias que se encontram ATIVAS");

		LOGGER.trace("Inativando a exploração usando o payload completo obtido por GET.");
		resultGet.put("status", "INATIVO");
		JSONObject resultPut = put(API_PATH + "/" + createdId, 202, resultGet, JSONObject.class);

		JSONObject expectedPut = TestUtils.jsonFromFile(FILE_PATH + "result-put.json");
		expectedPut.put("id", createdId).put("version", 1).put("status", "INATIVO");
		expectedPut.put("unidadeMedidaArea", "METROS_QUADRADOS");
		this.assertJsonContains(resultPut, expectedPut);

		LOGGER.trace("Inativando a espécie agora esperando sucesso.");
		especie.put("status", "INATIVO");
		put(EspecieAPITestCase.API_PATH + "/" + especieId, 202, especie, JSONObject.class);

		LOGGER.trace("Inativando o estabelecimento agora esperando sucesso.");
		estabelecimentoAgropecuario.put("status", "INATIVO");
		put(EstabelecimentoAgropecuarioAPITestCase.API_PATH + "/" + estabelecimentoId, 202, estabelecimentoAgropecuario, JSONObject.class);

		LOGGER.trace("Inativando o produtor agora esperando sucesso.");
		pessoa.put("status", "INATIVO");
		put(PessoaJuridicaAPITestCase.API_PATH + "/" + pessoaId, 200, pessoa, JSONObject.class);
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Verifica a validação do vínculo entre exploração pecuária pai e filha, impedindo a alteração da espécie enquanto o vínculo existir e permitindo a edição após a remoção do vínculo.",
			createdAt = "21/01/2026",
			sprint = 11,
			cards = {3692, 3698})
	@Clean({"ExploracaoPecuaria:5300100212",
			"ExploracaoPecuaria:5300100213",
			"EstabelecimentoAgropecuario:Fazenda Campo Belo",
			"EstabelecimentoAgropecuario:Casa Boa Esperança",
			"PessoaFisica:85215246840",
			"PessoaJuridica:91900830000120",
			"PessoaFisica:03208478020",
			"Especie:5300100212",
			"Especie:5300100213"})
	public void testVinculoExploracaoPai() {
		LOGGER.trace("Salva uma nova Pessoa Física que será vinculada à Pessoa Jurídica.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva uma nova Pessoa Jurídica que será vinculada ao Estabelecimento.");
		JSONObject pessoaJuridicaCreate = PessoaJuridicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pj1.json"),
				Pair.of("representanteLegalList[0].pessoaFisica.id", pessoaFisicaCreate.getInt("id")));

		LOGGER.trace("Salva um novo Estabelecimento Agropecuário que será vinculado à Exploração Pecuária.");
		JSONObject estabelecimentoAgropecuarioCreate = EstabelecimentoAgropecuarioAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "estabelecimento-agropecuario.json"),
				Pair.of("pessoaList[0]", pessoaFisicaCreate),
				Pair.of("pessoaList[1]", pessoaJuridicaCreate)
		);

		LOGGER.trace("Salva uma nova Espécie que será vinculada à Exploração Pecuária.");
		JSONObject especieCreate = EspecieAPITestCase.novo(TestUtils.jsonFromFile(EspecieAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Carregando o JSON base de criação da Exploração Pecuária.");
		JSONObject exploracaoPecuaria = TestUtils.jsonFromFile(FILE_PATH + "create.json");

		LOGGER.trace("Criando a Exploração Pecuária Pai.");
		JSONObject exploracaoPaiResultCreate = novo(exploracaoPecuaria,
				Pair.of("estabelecimentoAgropecuario.id", estabelecimentoAgropecuarioCreate.getInt("id")),
				Pair.of("especie.id", especieCreate.getInt("id")),
				Pair.of("pessoaExploracaoPecuariaList[0].pessoa.id", pessoaJuridicaCreate.getInt("id"))
		);
		Integer createdId = exploracaoPaiResultCreate.optInt("id");
		assertNotNull(createdId);

		LOGGER.trace("Criando Produtor para ser vinculado à Exploração Filha.");
		JSONObject produtor = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create-produtor-exploracao.json"));

		LOGGER.trace("Criando a Exploração Pecuária Filha.");
		JSONObject exploracaoFilha = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		exploracaoFilha.put("especie", exploracaoPaiResultCreate.getJSONObject("especie"));
		exploracaoFilha.put("estabelecimentoAgropecuario", exploracaoPaiResultCreate.getJSONObject("estabelecimentoAgropecuario"));
		exploracaoFilha.getJSONArray("pessoaExploracaoPecuariaList").getJSONObject(0).getJSONObject("pessoa").put("id", produtor.get("id")).put("version", produtor.get("version"));
		exploracaoFilha.put("possuiExploracaoPai", true);
		exploracaoFilha.put("exploracaoPecuariaPai", exploracaoPaiResultCreate);
		JSONObject exploracaoFilhaResultCreate = post(API_PATH, 201, exploracaoFilha, JSONObject.class);

		LOGGER.trace("Cria uma nova espécie para verificar a validação de edição.");
		JSONObject especieFilhaCreate = post(EspecieAPITestCase.API_PATH, 201,TestUtils.jsonFromFile(
				EspecieAPITestCase.FILE_PATH + "create-especie-exploracao.json"), JSONObject.class);
		Integer especieId = especieFilhaCreate.getInt("id");
		assertNotNull(especieId);

		LOGGER.trace("Valida que a Espécie da Exploração Filha não pode ser alterada enquanto estiver vinculada à Exploração Pai.");
		exploracaoFilhaResultCreate.getJSONObject("especie").put("id", especieId);
		String errorMessage = put(API_PATH + "/" + exploracaoFilhaResultCreate.get("id"), 409, exploracaoFilhaResultCreate, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage,"A espécie informada deve ser a mesma espécie da Exploração Pecuária Pai");

		LOGGER.trace("Valida que a Espécie da Exploração Pai não pode ser alterada enquanto existir vínculo com Exploração Filha.");
		exploracaoPaiResultCreate.getJSONObject("especie").put("id", especieId);
		errorMessage = put(API_PATH + "/" + exploracaoPaiResultCreate.get("id"), 409, exploracaoPaiResultCreate, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage,"Não é possível alterar a espécie de uma exploração que possui explorações filhas");

		LOGGER.trace("Remove o vínculo entre as Explorações para liberar a edição de Espécie.");
		exploracaoFilhaResultCreate.put("especie", exploracaoFilha.getJSONObject("especie"));
		exploracaoFilhaResultCreate.put("possuiExploracaoPai", false);
		JSONObject exploracaoFilhaEdit = put(API_PATH + "/" + exploracaoFilhaResultCreate.get("id"), 202, exploracaoFilhaResultCreate, JSONObject.class);

		LOGGER.trace("Edita a Espécie da Exploração Filha após remoção do vínculo, esperando sucesso.");
		exploracaoFilhaEdit.getJSONObject("especie").put("id", especieId);
		JSONObject resultPut = put(API_PATH + "/" + exploracaoFilhaEdit.get("id"), 202, exploracaoFilhaEdit, JSONObject.class);
		assertEquals(especieId, resultPut.getJSONObject("especie").getInt("id"));

		LOGGER.trace("Edita a Espécie da Exploração Pai após remoção do vínculo, esperando sucesso.");
		exploracaoPaiResultCreate.getJSONObject("especie").put("id", especieId);
		resultPut = put(API_PATH + "/" + exploracaoPaiResultCreate.get("id"), 202, exploracaoPaiResultCreate, JSONObject.class);
		assertEquals(especieId, resultPut.getJSONObject("especie").getInt("id"));
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Verifica a validação de que a área útil da exploração não pode ser superior à área produtiva do estabelecimento vinculado.",
			createdAt = "26/01/2026",
			sprint = 11,
			cards = {})
	@Clean({"ExploracaoPecuaria:5300100212",
			"EstabelecimentoAgropecuario:Fazenda Campo Belo",
			"PessoaFisica:85215246840",
			"PessoaJuridica:91900830000120",
			"Especie:5300100212"})
	public void testValidacaoArea() {
		LOGGER.trace("Salva uma nova Pessoa Física que será vinculada ao Estabelecimento Agropecuário.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva um novo Estabelecimento Agropecuário que será vinculado à Exploração Pecuária.");
		JSONObject estabelecimentoAgropecuario = EstabelecimentoAgropecuarioAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "estabelecimento-agropecuario.json"),
				Pair.of("pessoaList[0]", pessoaFisicaCreate)
		);

		LOGGER.trace("Carregando o JSON base de criação da Exploração Pecuária.");
		JSONObject exploracaoPecuaria = TestUtils.jsonFromFile(FILE_PATH + "create.json");

		LOGGER.trace("Criando uma Espécie pela API para associar à Exploração Pecuária.");
		JSONObject especie = EspecieAPITestCase.novo(TestUtils.jsonFromFile(EspecieAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Vinculando estabelecimento e espécie ao JSON da exploração.");
		exploracaoPecuaria.put("estabelecimentoAgropecuario", estabelecimentoAgropecuario).put("especie", especie);

		LOGGER.trace("Editando a Área Útil da Exploração.");
		exploracaoPecuaria.put("areaUtilExploracao", estabelecimentoAgropecuario.getDouble("areaProdutiva") + 1);

		LOGGER.trace("Tentando cadastrar a exploração validando a mensagem de erro.");
		String errorMessage = post(API_PATH, 409, exploracaoPecuaria, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, "A área útil da exploração não pode ser maior que a área produtiva do estabelecimento");
	}
}