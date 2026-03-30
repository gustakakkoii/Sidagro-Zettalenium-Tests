package br.ima.test.api.cases;

import static br.zettalenium.test.core.BasicRest.*;
import static org.junit.jupiter.api.Assertions.*;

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

public class ProdutoAPITestCase extends IMAAPITestCase {
	private static final Logger LOGGER = LogManager.getLogger(ProdutoAPITestCase.class);

	public final static String API_PATH = "/produto";
	public final static String FILE_PATH = "produto/";

	@SafeVarargs
	public static JSONObject novo(JSONObject produto, Pair<String,Object>... others) {
		LOGGER.trace("Caso 'others' seja diferente de null, sobrescreve o JSON.");
		TestUtils.applyOverrides(produto, others);

		LOGGER.trace("Salva um novo produto.");
		return post(API_PATH, 201, produto, JSONObject.class);
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Método que busca todos e confere se o busca individual retorna os mesmos resultados",
			createdAt = "07/07/2025")
	@CleanIgnored
	public void testFluxoFindAllAndCheck() {
		LOGGER.trace("Busca todas os produtos de uma só vez e depois busca um a um. Deve vir os mesmos dados");
		super.testFluxoFindAllAndCheck(API_PATH, Optional.of("content"));
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Testa o fluxo básico de criação, consulta e edição de um produto, validando se os dados retornados após cada operação estão corretos.",
			createdAt = "07/07/2025",
			sprint = 4,
			cards = {630, 628, 799, 807})
	@Clean({"Produto:Cachaça",
			"UnidadeMedida:Quilograma"})
	public void testFluxoSimples() {
		LOGGER.trace("Salva uma nova unidade de medida que será vinculada ao produto.");
		JSONObject resultUnidadeMedida = UnidadeMedidaAPITestCase.novo(TestUtils.jsonFromFile(UnidadeMedidaAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Salva um novo produto");
		JSONObject resultCreate = novo(TestUtils.jsonFromFile(FILE_PATH + "create.json"),
				Pair.of("unidadeMedida.id", resultUnidadeMedida.getInt("id"))
		);
		Integer createdId = resultCreate.optInt("id");
		LOGGER.debug("Created Id: {}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Busca e verifica os dados");
		JSONObject expectedResult = TestUtils.jsonFromFile(FILE_PATH + "create-result.json");
		expectedResult.put("id", createdId);
		expectedResult.getJSONObject("unidadeMedida").put("id", resultCreate.getJSONObject("unidadeMedida").get("id"));
		this.assertJsonContains(get(API_PATH + "/" + createdId, 200, null, JSONObject.class), expectedResult);

		LOGGER.trace("Edita dados do produto e verifica se a edição foi feita como esperado.");
		resultCreate.put("status", "INATIVO");
		JSONObject resultPut = put(API_PATH + "/" + createdId, 202, resultCreate, JSONObject.class);
		expectedResult.put("version", 1);
		expectedResult.put("status", "INATIVO");
		this.assertJsonContains(resultPut, expectedResult);
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Verifica se o sistema impede a criação duplicada de um produto, retornando erro 409 ao tentar cadastrar o mesmo registro novamente.",
			createdAt = "07/07/2025",
			sprint = 4,
			cards = {797})
	@Clean({"Produto:Cachaça",
			"UnidadeMedida:Quilograma"})
	public void testCriacaoDuplicada() {
		LOGGER.trace("Salva uma nova unidade de medida que será vinculada ao produto.");
		JSONObject resultUnidadeMedida = UnidadeMedidaAPITestCase.novo(TestUtils.jsonFromFile(UnidadeMedidaAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Salva um novo produto");
		JSONObject resultCreate = novo(TestUtils.jsonFromFile(FILE_PATH + "create.json"),
				Pair.of("unidadeMedida.id", resultUnidadeMedida.getInt("id"))
		);
		Integer createdId = resultCreate.optInt("id");
		assertNotNull(createdId);
		LOGGER.debug("Produto criado com ID: {}", createdId);

		LOGGER.trace("Tenta criar o mesmo produto novamente e espera erro de duplicidade (409)");
		resultCreate.remove("id");
		post(API_PATH, 409, resultCreate, JSONObject.class);
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Verifica a validação dos campos areaAtuacaoList e classificacaoProdutivaList ao criar produtos, impedindo cadastro nulo para categoria animal e permitindo valores nulos para categoria vegetal.",
			createdAt = "14/01/2026",
			sprint = 11,
			cards = {3588, 3589},
			notes = "Atualmente o teste não vai passar pois está sendo possível cadastrar valores nulos nos campos 'areaAtuacaoList'" +
					" e 'classificacaoProdutivaList' quando a categoria agro é animal")
	@Clean({"Produto:Cachaça",
			"UnidadeMedida:Quilograma"})
	public void testNovosCampos() {
		LOGGER.trace("Salva uma nova unidade de medida para ser vinculada ao produto.");
		JSONObject resultUnidadeMedida = UnidadeMedidaAPITestCase.novo(TestUtils.jsonFromFile(UnidadeMedidaAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Tenta criar um produto de 'categoriaAgro' animal sem o campo 'areaAtuacaoList' e espera que retorne erro.");
		JSONObject produto = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		produto.put("unidadeMedida", resultUnidadeMedida);
		produto.getJSONArray("areaAtuacaoList").clear();
		String errorMessage = post(ProdutoAPITestCase.API_PATH, 409, produto, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, "Um produto do tipo animal deve de possuir uma área de atuação associada");

		LOGGER.trace("Tenta criar um produto de 'categoriaAgro' animal sem o campo 'classificacaoProdutivaList' e espera que retorne erro.");
		produto.getJSONArray("areaAtuacaoList").put(new JSONObject().put("id", 1));
		produto.getJSONArray("classificacaoProdutivaList").clear();
		errorMessage = post(ProdutoAPITestCase.API_PATH, 409, produto, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, "Um produto do tipo animal deve de possuir uma classificação produtiva associada");

		LOGGER.trace("Cria um novo produto com 'categoriaAgro' vegetal e verifica se os campos 'areaAtuacaoList' e 'classificacaoProdutivaList' estão vindo nulos.");
		produto = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		produto.put("unidadeMedida", resultUnidadeMedida);
		produto.getJSONObject("categoriaAgro").put("id", 2);
		JSONObject resultCreate = post(ProdutoAPITestCase.API_PATH, 201, produto, JSONObject.class);
		assertEquals(JSONObject.NULL, resultCreate.get("areaAtuacaoList"));
		assertEquals(JSONObject.NULL, resultCreate.get("classificacaoProdutivaList"));
	}
}
