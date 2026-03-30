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
import static br.zettalenium.test.core.BasicRest.put;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class EstabelecimentoAgroindustrialPOVAPITestCase extends IMAAPITestCase {
	private static final Logger LOGGER = LogManager.getLogger(EstabelecimentoAgroindustrialPOVAPITestCase.class);

	public static final String API_PATH = "/estabelecimentoagroindustrialprodutoorigemvegetal";
	public static final String FILE_PATH = "estabelecimentoagroindustrialpov/";

	@SafeVarargs
	public static JSONObject novo(JSONObject estabelecimentoAgroindustrialPOV, Pair<String, Object>... others) {
		LOGGER.trace("Caso 'others' seja diferente de null, sobrescreve o JSON.");
		TestUtils.applyOverrides(estabelecimentoAgroindustrialPOV, others);

		LOGGER.trace("Salva um novo Estabelecimento Agroindustrial de Produtos de Origem Vegetal.");
		return post(API_PATH, 201, estabelecimentoAgroindustrialPOV, JSONObject.class);
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Verifica se a busca por id retorna os mesmos dados da busca por todos.",
			sprint = 12,
			createdAt = "25/02/2026")
	@CleanIgnored
	public void testFluxoFindAllAndCheck() {
		LOGGER.trace("Busca todos os estabelecimentos agroindustriais e valida a consistência da busca individual.");
		super.testFluxoFindAllAndCheck(API_PATH, Optional.of("content"));
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida o fluxo completo de criação, consulta e edição de um Estabelecimento Agroindustrial de Produto de Origem Vegetal.",
			sprint = 12,
			createdAt = "25/02/2026")
	@Clean({"EstabelecimentoAgroIndustrialPOV:MAPA-MG-12345",
			"EstabelecimentoAgroIndustrialPOV:MAPA-MG-9876",
			"ProfissionalAreaVegetal:85215246840",
			"UnidadeAdministrativa:Coordenadoria Regional Itaguara",
			"PessoaFisica:85215246840",
			"EstabelecimentoAgropecuario:Casa Boa Esperança",
			"Praga:ExemplariusPragus",
			"Produto:Alface",
			"UnidadeMedida:Quilograma"})
	public void testFluxoSimples() {
		LOGGER.trace("Salva uma nova Pessoa Física.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva um novo Estabelecimento Agropecuário.");
		JSONObject estabelecimentoAgropecuarioCreate = EstabelecimentoAgropecuarioAPITestCase
				.novo(TestUtils.jsonFromFile(EstabelecimentoAgropecuarioAPITestCase.FILE_PATH + "create.json"), Pair.of("pessoaList[0]", pessoaFisicaCreate));

		LOGGER.trace("Salva uma nova Unidade Administrativa para ser vinculada ao profissional.");
		JSONObject unidadeAdministrativaCreate = UnidadeAdministrativaAPITestCase.novo(TestUtils.jsonFromFile(UnidadeAdministrativaAPITestCase.FILE_PATH + "create-coordenadoria.json"));

		LOGGER.trace("Salva uma nova Praga que será vinculada ao Profissional Vegetal.");
		JSONObject pragaCreate = PragaAPITestCase.novo(TestUtils.jsonFromFile(PragaAPITestCase.FILE_PATH + "/create.json"));

		LOGGER.trace("Salva um novo Profissional da Área Vegetal que será vinculado ao Estabelecimento Agroindustrial.");
		JSONObject profissionalVegetalCreate = ProfissionalVegetalAPITestCase.novo(TestUtils.jsonFromFile(ProfissionalVegetalAPITestCase.FILE_PATH + "create.json"),
				Pair.of("pessoaFisica.id", pessoaFisicaCreate.getInt("id")),
				Pair.of("coordenadoriaRegional.id", unidadeAdministrativaCreate.getInt("id")),
				Pair.of("profissionalAreaVegetalPragaList[0].praga", pragaCreate)
		);

		LOGGER.trace("Salva uma nova Unidade de Medida.");
		JSONObject unidadeMedidaCreate = UnidadeMedidaAPITestCase.novo(TestUtils.jsonFromFile(UnidadeMedidaAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Salva um novo Produto de origem vegetal.");
		JSONObject produtoCreate = ProdutoAPITestCase.novo(TestUtils.jsonFromFile(ProdutoAPITestCase.FILE_PATH + "create-vegetal.json"),
				Pair.of("unidadeMedida.id", unidadeMedidaCreate.getInt("id"))
		);

		LOGGER.trace("Finaliza o cadastro do Estabelecimento Agroindustrial POV.");
		JSONObject resultCreate = novo(TestUtils.jsonFromFile(FILE_PATH + "create.json"),
				Pair.of("proprietarioEstabelecimentoAgroindustrialList[0].pessoa.id", pessoaFisicaCreate.getInt("id")),
				Pair.of("produtoList[0].id", produtoCreate.getInt("id")),
				Pair.of("estabelecimentoAgropecuario.id", estabelecimentoAgropecuarioCreate.getInt("id")),
				Pair.of("responsavelTecnico.id", profissionalVegetalCreate.getInt("id"))
		);
		Integer createdId = resultCreate.optInt("id");
		LOGGER.debug("Estabelecimento Agroindustrial criado com id={}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Faz a busca por id e verifica se os dados retornados são os esperados.");
		JSONObject expectedResult = TestUtils.jsonFromFile(FILE_PATH + "create-result.json");
		JSONObject resultGet = get(API_PATH + "/" + createdId, 200, null, JSONObject.class);
		expectedResult.put("id", createdId);
		this.assertJsonContains(resultGet, expectedResult);

		LOGGER.trace("Edita dados do Estabelecimento e verifica se a edição foi feita como esperado.");
		resultGet.put("registroFederal", "MAPA-MG-9876");
		JSONObject resultPut = put(API_PATH + "/" + createdId, 202, resultGet, JSONObject.class);
		expectedResult.put("version", 1);
		expectedResult.put("registroFederal", "MAPA-MG-9876");
		this.assertJsonContains(resultPut, expectedResult);
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida regras de negócio específicas de cada campo.",
			sprint = 12,
			createdAt = "26/02/2026")
	@Clean({"EstabelecimentoAgroIndustrialPOV:MAPA-MG-12345",
			"ProfissionalAreaVegetal:85215246840",
			"UnidadeAdministrativa:Coordenadoria Regional Itaguara",
			"PessoaFisica:85215246840",
			"EstabelecimentoAgropecuario:Casa Boa Esperança",
			"Praga:ExemplariusPragus",
			"Produto:Alface",
			"UnidadeMedida:Quilograma"})
	public void testCampos() {
		LOGGER.trace("Salva uma nova Pessoa Física que será vinculada à Pessoa Jurídica.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva um novo Estabelecimento Agropecuário.");
		JSONObject estabelecimentoAgropecuarioCreate = EstabelecimentoAgropecuarioAPITestCase
				.novo(TestUtils.jsonFromFile(EstabelecimentoAgropecuarioAPITestCase.FILE_PATH + "create.json"),
						Pair.of("pessoaList[0]", pessoaFisicaCreate)
				);

		LOGGER.trace("Salva uma nova Unidade Administrativa para ser vinculada ao profissional.");
		JSONObject unidadeAdministrativaCreate = UnidadeAdministrativaAPITestCase.novo(TestUtils.jsonFromFile(UnidadeAdministrativaAPITestCase.FILE_PATH + "create-coordenadoria.json"));

		LOGGER.trace("Salva uma nova Praga que será vinculada ao Profissional Vegetal.");
		JSONObject pragaCreate = PragaAPITestCase.novo(TestUtils.jsonFromFile(PragaAPITestCase.FILE_PATH + "/create.json"));

		LOGGER.trace("Salva um novo Profissional da Área Vegetal que será vinculado ao Estabelecimento Agroindustrial.");
		JSONObject profissionalVegetalCreate = ProfissionalVegetalAPITestCase.novo(TestUtils.jsonFromFile(ProfissionalVegetalAPITestCase.FILE_PATH + "create.json"),
				Pair.of("pessoaFisica.id", pessoaFisicaCreate.getInt("id")),
				Pair.of("coordenadoriaRegional.id", unidadeAdministrativaCreate.getInt("id")),
				Pair.of("profissionalAreaVegetalPragaList[0].praga", pragaCreate)
		);

		LOGGER.trace("Salva uma nova Unidade de Medida.");
		JSONObject unidadeMedidaCreate = UnidadeMedidaAPITestCase.novo(TestUtils.jsonFromFile(UnidadeMedidaAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Salva um novo Produto de origem vegetal.");
		JSONObject produtoCreate = ProdutoAPITestCase.novo(TestUtils.jsonFromFile(ProdutoAPITestCase.FILE_PATH + "create-vegetal.json"),
				Pair.of("unidadeMedida.id", unidadeMedidaCreate.getInt("id"))
		);

		LOGGER.trace("Finaliza o cadastro do Estabelecimento Agroindustrial POV.");
		JSONObject estabelecimentoAgroindustrialPOV = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		estabelecimentoAgroindustrialPOV.put("localizadoEstabelecimentoAgropecuarioCadastradoIma", false);
		estabelecimentoAgroindustrialPOV.put("possuiIsencaoInscricaoEstadual", true);
		JSONObject resultCreate = novo(estabelecimentoAgroindustrialPOV,
				Pair.of("proprietarioEstabelecimentoAgroindustrialList[0].pessoa.id", pessoaFisicaCreate.getInt("id")),
				Pair.of("produtoList[0].id", produtoCreate.getInt("id")),
				Pair.of("estabelecimentoAgropecuario.id", estabelecimentoAgropecuarioCreate.getInt("id")),
				Pair.of("responsavelTecnico.id", profissionalVegetalCreate.getInt("id"))
		);
		Integer createdId = resultCreate.optInt("id");
		LOGGER.debug("Estabelecimento Agroindustrial criado com id={}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Verifica se o Estabelecimento Agropecuário é null caso o campo 'localizadoEstabelecimentoAgropecuarioCadastradoIma' seja enviado como false.");
		assertEquals(JSONObject.NULL, resultCreate.get("estabelecimentoAgropecuario"));

		LOGGER.trace("Verifica se o Número de Inscrição Estadual é null caso o campo 'possuiIsencaoInscricaoEstadual' seja enviado como true.");
		assertEquals(JSONObject.NULL, resultCreate.get("inscricaoEstadual"));

		LOGGER.trace("Tenta remover o proprietário na edição e espera que retorne erro.");
		JSONObject proprietarioRemovido = (JSONObject) resultCreate.getJSONArray("proprietarioEstabelecimentoAgroindustrialList").getJSONObject(0).remove("pessoa");
		String errorMessage = put(API_PATH + "/" + createdId, 400, resultCreate, JSONObject.class).getJSONArray("errors").getJSONObject(0).getString("message");
		this.assertContainsOrER(errorMessage, "É obrigatório informar a Pessoa");
		resultCreate.getJSONArray("proprietarioEstabelecimentoAgroindustrialList").getJSONObject(0).put("pessoa", proprietarioRemovido);

		LOGGER.trace("Tenta remover o produto na edição e espera que retorne erro.");
		resultCreate.getJSONArray("produtoList").remove(0);
		errorMessage = put(API_PATH + "/" + createdId, 400, resultCreate, JSONObject.class).getJSONArray("errors").getJSONObject(0).getString("message");
		this.assertContainsOrER(errorMessage, "É obrigatório informar ao menos um produto do estabelecimento agroindustrial");
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida restrições de vínculo entre o Estabelecimento Agroindustrial POV e suas entidades relacionadas.",
			sprint = 12,
			cards = {4409},
			createdAt = "26/02/2026")
	@Clean({"EstabelecimentoAgroIndustrialPOV:MAPA-MG-12345",
			"ProfissionalAreaVegetal:85215246840",
			"UnidadeAdministrativa:Coordenadoria Regional Itaguara",
			"PessoaFisica:85215246840",
			"EstabelecimentoAgropecuario:Casa Boa Esperança",
			"Praga:ExemplariusPragus",
			"Produto:Alface",
			"UnidadeMedida:Quilograma"})
	public void testVinculosEntidades() {
		LOGGER.trace("Salva uma nova Pessoa Física que será vinculada à Pessoa Jurídica.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva um novo Estabelecimento Agropecuário.");
		JSONObject estabelecimentoAgropecuarioCreate = EstabelecimentoAgropecuarioAPITestCase
				.novo(TestUtils.jsonFromFile(EstabelecimentoAgropecuarioAPITestCase.FILE_PATH + "create.json"), Pair.of("pessoaList[0]", pessoaFisicaCreate));

		LOGGER.trace("Salva uma nova Unidade Administrativa para ser vinculada ao profissional.");
		JSONObject unidadeAdministrativaCreate = UnidadeAdministrativaAPITestCase.novo(TestUtils.jsonFromFile(UnidadeAdministrativaAPITestCase.FILE_PATH + "create-coordenadoria.json"));

		LOGGER.trace("Salva uma nova Praga que será vinculada ao Profissional Vegetal.");
		JSONObject pragaCreate = PragaAPITestCase.novo(TestUtils.jsonFromFile(PragaAPITestCase.FILE_PATH + "/create.json"));

		LOGGER.trace("Salva um novo Profissional da Área Vegetal que será vinculado ao Estabelecimento Agroindustrial.");
		JSONObject profissionalVegetalCreate = ProfissionalVegetalAPITestCase.novo(TestUtils.jsonFromFile(ProfissionalVegetalAPITestCase.FILE_PATH + "create.json"),
				Pair.of("pessoaFisica.id", pessoaFisicaCreate.getInt("id")),
				Pair.of("coordenadoriaRegional.id", unidadeAdministrativaCreate.getInt("id")),
				Pair.of("profissionalAreaVegetalPragaList[0].praga", pragaCreate)
		);

		LOGGER.trace("Salva uma nova Unidade de Medida.");
		JSONObject unidadeMedidaCreate = UnidadeMedidaAPITestCase.novo(TestUtils.jsonFromFile(UnidadeMedidaAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Salva um novo Produto de origem vegetal.");
		JSONObject produtoCreate = ProdutoAPITestCase.novo(TestUtils.jsonFromFile(ProdutoAPITestCase.FILE_PATH + "create-vegetal.json"),
				Pair.of("unidadeMedida.id", unidadeMedidaCreate.getInt("id"))
		);

		LOGGER.trace("Finaliza o cadastro do Estabelecimento Agroindustrial POV.");
		JSONObject resultCreate = novo(TestUtils.jsonFromFile(FILE_PATH + "create.json"),
				Pair.of("proprietarioEstabelecimentoAgroindustrialList[0].pessoa.id", pessoaFisicaCreate.getInt("id")),
				Pair.of("produtoList[0].id", produtoCreate.getInt("id")),
				Pair.of("estabelecimentoAgropecuario.id", estabelecimentoAgropecuarioCreate.getInt("id")),
				Pair.of("responsavelTecnico.id", profissionalVegetalCreate.getInt("id"))
		);
		Integer createdId = resultCreate.optInt("id");
		LOGGER.debug("Estabelecimento Agroindustrial criado com id={}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Tenta inativar um Produto vinculado à Agroindústria e espera que retorne erro.");
		produtoCreate.put("status", "INATIVO");
		String erroMessage = put(ProdutoAPITestCase.API_PATH + "/" + produtoCreate.getInt("id"), 409, produtoCreate, JSONObject.class).getString("message");
		this.assertContainsOrER(erroMessage, "Não é possível inativar o Produto. Ele está associado a um ou mais Estabelecimentos Agroindustriais Produto Origem Vegetal que se encontram ATIVOS");

		LOGGER.trace("Tenta inativar um Profissional de Área Vegetal vinculado à Agroindústria e espera que retorne erro.");
		profissionalVegetalCreate.put("status", "INATIVO");
		erroMessage = put(ProfissionalVegetalAPITestCase.API_PATH + "/" + profissionalVegetalCreate.getInt("id"), 409, profissionalVegetalCreate, JSONObject.class).getString("message");
		this.assertContainsOrER(erroMessage, "Não é possivel inativar o Profissional, pois existem Estabelecimentos Agroindustriais Produto Origem Vegetal ativos vinculados a ele");

		LOGGER.trace("Tenta inativar um Estabelecimento Agropecuário vinculado à Agroindústria e espera que retorne erro.");
		estabelecimentoAgropecuarioCreate.put("status", "INATIVO");
		erroMessage = put(EstabelecimentoAgropecuarioAPITestCase.API_PATH + "/" + estabelecimentoAgropecuarioCreate.getInt("id"),
				409, estabelecimentoAgropecuarioCreate, JSONObject.class).getString("message");
		this.assertContainsOrER(erroMessage, "Não é possível inativar o Estabelecimento Agropecuário. Ele está associado a um ou mais Estabelecimentos Agroindustriais Produto Origem Vegetal que se encontram ATIVOS");
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida a restrição de que o Estabelecimento Agroindustrial POV pode conter apenas produtos de origem vegetal.",
			sprint = 12,
			createdAt = "26/02/2026")
	@Clean({"EstabelecimentoAgroIndustrialPOV:MAPA-MG-12345",
			"ProfissionalAreaVegetal:85215246840",
			"UnidadeAdministrativa:Coordenadoria Regional Itaguara",
			"PessoaFisica:85215246840",
			"EstabelecimentoAgropecuario:Casa Boa Esperança",
			"Praga:ExemplariusPragus",
			"Produto:Cachaça",
			"UnidadeMedida:Quilograma"})
	public void testValidacaoProduto() {
		LOGGER.trace("Salva uma nova Pessoa Física que será vinculada à Pessoa Jurídica.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva um novo Estabelecimento Agropecuário.");
		JSONObject estabelecimentoAgropecuarioCreate = EstabelecimentoAgropecuarioAPITestCase.novo(TestUtils.jsonFromFile(EstabelecimentoAgropecuarioAPITestCase.FILE_PATH + "create.json"),
						Pair.of("pessoaList[0]", pessoaFisicaCreate)
		);

		LOGGER.trace("Salva uma nova Unidade Administrativa para ser vinculada ao profissional.");
		JSONObject unidadeAdministrativaCreate = UnidadeAdministrativaAPITestCase.novo(TestUtils.jsonFromFile(UnidadeAdministrativaAPITestCase.FILE_PATH + "create-coordenadoria.json"));

		LOGGER.trace("Salva uma nova Praga que será vinculada ao Profissional Vegetal.");
		JSONObject pragaCreate = PragaAPITestCase.novo(TestUtils.jsonFromFile(PragaAPITestCase.FILE_PATH + "/create.json"));

		LOGGER.trace("Salva um novo Profissional da Área Vegetal que será vinculado ao Estabelecimento Agroindustrial.");
		JSONObject profissionalVegetalCreate = ProfissionalVegetalAPITestCase.novo(TestUtils.jsonFromFile(ProfissionalVegetalAPITestCase.FILE_PATH + "create.json"),
				Pair.of("pessoaFisica.id", pessoaFisicaCreate.getInt("id")),
				Pair.of("coordenadoriaRegional.id", unidadeAdministrativaCreate.getInt("id")),
				Pair.of("profissionalAreaVegetalPragaList[0].praga", pragaCreate)
		);

		LOGGER.trace("Salva uma nova Unidade de Medida.");
		JSONObject unidadeMedidaCreate = UnidadeMedidaAPITestCase.novo(TestUtils.jsonFromFile(UnidadeMedidaAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Salva um novo Produto de origem animal.");
		JSONObject produtoCreate = ProdutoAPITestCase.novo(TestUtils.jsonFromFile(ProdutoAPITestCase.FILE_PATH + "create.json"),
				Pair.of("unidadeMedida.id", unidadeMedidaCreate.getInt("id"))
		);

		LOGGER.trace("Tenta realizar o cadastro e espera que retorne erro.");
		JSONObject estabelecimentoAgroindustrialPOV = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		estabelecimentoAgroindustrialPOV.put("estabelecimentoAgropecuario",estabelecimentoAgropecuarioCreate);
		estabelecimentoAgroindustrialPOV.getJSONArray("produtoList").getJSONObject(0).put("id", produtoCreate.getInt("id"));
		estabelecimentoAgroindustrialPOV.getJSONArray("proprietarioEstabelecimentoAgroindustrialList").getJSONObject(0).put("pessoa", pessoaFisicaCreate);
		estabelecimentoAgroindustrialPOV.put("responsavelTecnico", profissionalVegetalCreate);
		String errorMessage = post(API_PATH, 409, estabelecimentoAgroindustrialPOV, JSONObject.class).getString("message");
		this.assertContainsOrER(errorMessage, String.format("Os seguintes produtos não são de origem vegetal: %s", produtoCreate.getString("nome")));
	}
}
