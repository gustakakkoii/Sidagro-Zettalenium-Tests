package br.ima.test.api.cases;

import static br.zettalenium.test.core.BasicRest.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Optional;

import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONObject;
import org.testng.annotations.Test;

import br.ima.test.api.IMAAPITestCase;
import br.zettalenium.test.core.TestUtils;
import br.zettalenium.test.core.db.Clean;
import br.zettalenium.test.core.db.CleanIgnored;
import br.zettalenium.test.core.documentation.ZettaTest;

public class RecintoEventosPecuariosAPITestCase extends IMAAPITestCase {
	private static final Logger LOGGER = LogManager.getLogger(RecintoEventosPecuariosAPITestCase.class);

	protected final static String API_PATH = "/recintoeventopecuario";
	public final static String FILE_PATH = "recintoeventospecuarios/";

	@SafeVarargs
	public static JSONObject novo(JSONObject recintoEventosPecuarios, Pair<String,Object>... others) {
		LOGGER.trace("Caso 'others' seja diferente de null, sobrescreve o JSON.");
		TestUtils.applyOverrides(recintoEventosPecuarios, others);

		LOGGER.trace("Salva um novo Recinto de Eventos Pecuários.");
		return post(API_PATH, 201, recintoEventosPecuarios, JSONObject.class);
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Verifica se a busca por id retorna os mesmos resultados da busca por todos.",
			sprint = 10,
			createdAt = "12/12/2025")
	@CleanIgnored
	public void testFluxoFindAllAndCheck() {
		LOGGER.trace("Busca todos os recintos de eventos pecuários de uma só vez e depois busca um a um. Deve vir os mesmos dados.");
		super.testFluxoFindAllAndCheck(API_PATH, Optional.of("content"));
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Valida o fluxo básico de criação, consulta e edição de um recinto de eventos pecuários.",
			sprint = 10,
			createdAt = "12/12/2025")
	@Clean({"RecintoEventosPecuarios:ExpoLavras Teste API",
			"PessoaFisica:85215246840"})
	public void testFluxoSimples() {
		LOGGER.trace("Salva uma nova pessoa física para ser vinculada ao recinto de eventos.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva um novo recinto de eventos pecuários.");
		JSONObject resultCreate = novo( TestUtils.jsonFromFile(FILE_PATH + "create.json"),
				Pair.of("pessoaList[0].id", pessoaFisicaCreate.getInt("id"))
		);
		Integer createdId = resultCreate.optInt("id");
		LOGGER.debug("Created Id: {}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Busca e verifica os dados.");
		JSONObject expectedResult = TestUtils.jsonFromFile(FILE_PATH + "create-result.json");
		expectedResult.put("id", createdId);
		JSONObject resultGet = get(API_PATH + "/" + createdId, 200, null, JSONObject.class);
		this.assertJsonContains(resultGet, expectedResult);

		LOGGER.trace("Edita dados do recinto de eventos pecuários e verifica se a edição foi feita como esperado.");
		resultGet.put("nome", "Fazenda Mexicana");
		resultGet.put("unidadeMedidaArea", "HECTARES");
		JSONObject resultPut = put(API_PATH + "/" + createdId, 200, resultGet, JSONObject.class);
		expectedResult.put("version", 1);
		expectedResult.put("nome", "Fazenda Mexicana");
		expectedResult.put("unidadeMedidaArea", "HECTARES");
		this.assertJsonContains(resultPut, expectedResult);
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Valida se o sistema impede o cadastro de recinto de eventos pecuários sem proprietários, sem tipo de recinto ou sem endereço, retornando as mensagens de erro esperadas em ambos os cenários.",
			sprint = 10,
			createdAt = "12/12/2025",
			cards ={3192, 3296})
	@Clean({"RecintoEventosPecuarios:ExpoLavras Teste API",
			"PessoaFisica:09668406079"})
	public void testCamposObrigatorios() {
		LOGGER.trace("Tenta salvar um recinto de eventos pecuários sem proprietários e espera que retorne erro.");
		JSONObject recintoEventosPecuarios = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		String errorMessage = post(API_PATH, 400,  recintoEventosPecuarios, JSONObject.class).getJSONArray("errors").getJSONObject(0).getString("message");
		assertContainsOrER(errorMessage,"É necessário informar ao menos uma pessoa responsável pelo recinto");

		LOGGER.trace("Vincula uma pessoa ao recinto de eventos pecuários.");
		JSONArray pessoaList = new JSONArray();
		pessoaList.put(PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create.json")));
		recintoEventosPecuarios.put("pessoaList", pessoaList);

		LOGGER.trace("Tenta fazer o cadastro sem tipo de recinto e espera que retorne erro.");
		recintoEventosPecuarios.remove("tipoRecintoEventoPecuario");
		errorMessage = post(API_PATH, 400, recintoEventosPecuarios, JSONObject.class).getJSONArray("errors").getJSONObject(0).getString("message");
		assertContainsOrER(errorMessage, "O tipo do recinto é obrigatório");

		LOGGER.trace("Adiciona um tipo de recinto de eventos pecuários.");
		recintoEventosPecuarios.put("tipoRecintoEventoPecuario", "PARQUE_EXPOSICAO");

		LOGGER.trace("Tenta fazer o cadastro sem endereço e espera que retorne erro.");
		recintoEventosPecuarios.remove("endereco");
		errorMessage = post(API_PATH, 400, recintoEventosPecuarios, JSONObject.class).getJSONArray("errors").getJSONObject(0).getString("message");
		assertContainsOrER(errorMessage, "O endereço do recinto é obrigatório");
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Verifica se o sistema exige o preenchimento do campo complemento quando o tipoRecintoEventoPecuario é 'OUTRO' e permite a criação em todos os outros casos, retornando as mensagens esperadas em ambos os cenários.",
			sprint = 10,
			createdAt = "12/12/2025")
	@Clean({"RecintoEventosPecuarios:ExpoLavras Teste API",
			"PessoaFisica:09668406079"})
	public void testCampoComplementoCondicional() {
		LOGGER.trace("Tenta salvar um recinto de eventos pecuários com tipo 'OUTRO' sem complemento e espera que retorne erro.");
		JSONObject recintoEventosPecuarios = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		JSONArray pessoaList = new JSONArray();
		pessoaList.put(PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create.json")));
		recintoEventosPecuarios.put("pessoaList", pessoaList);
		recintoEventosPecuarios.put("tipoRecintoEventoPecuario", "OUTRO");
		String errorMessage = post(API_PATH, 409, recintoEventosPecuarios, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, "Quando o tipo do recinto de evento pecuário for 'OUTRO', o campo 'complemento' deve ser preenchido.");

		LOGGER.trace("Tenta salvar um recinto de eventos pecuários com tipo 'OUTRO' e complemento preenchido, esperando sucesso.");
		recintoEventosPecuarios.put("complemento", "Descrição específica necessária.");
		post(API_PATH, 201, recintoEventosPecuarios, JSONObject.class);

		LOGGER.trace("Tenta salvar um recinto de eventos pecuários com tipo diferente de 'OUTRO' sem complemento, esperando sucesso.");
		recintoEventosPecuarios.put("tipoRecintoEventoPecuario", "TATERSAL_LEILOES");
		recintoEventosPecuarios.remove("complemento");
		post(API_PATH, 201, recintoEventosPecuarios, JSONObject.class);
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Verifica se o sistema  impede a edição de estado e municipio no endereço, retornando as mensagens de erro esperadas.",
			sprint = 10,
			cards = {3181},
			createdAt = "12/12/2025")
	@Clean({"RecintoEventosPecuarios:ExpoLavras Teste API",
			"PessoaFisica:85215246840"})
	public void testEdicaoEndereco() {
		LOGGER.trace("Salva uma nova pessoa física para ser vinculada ao recinto de eventos.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva um novo recinto de eventos pecuários.");
		JSONObject resultCreate = novo( TestUtils.jsonFromFile(FILE_PATH + "create.json"),
				Pair.of("pessoaList[0].id", pessoaFisicaCreate.getInt("id"))
		);
		Integer createdId = resultCreate.optInt("id");
		assertNotNull(createdId);

		LOGGER.trace("Edita o endereço do recinto de eventos pecuários e verifica se a edição foi feita como esperado.");
		JSONObject novoendereco = TestUtils.jsonFromFile(EnderecoAPITestCase.FILE_PATH + "create-endereco-edit.json");
		resultCreate.put("endereco", novoendereco);
		String errorMessage = put(API_PATH + "/" + createdId, 409, resultCreate, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, "Não é permitido alterar o endereço do Recinto de Evento Pecuário.");
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Verifica a regra que impede inativar uma pessoa vinculada a um recinto de eventos pecuários ativo, permitindo a inativação somente após o recinto também ser desativado.",
			sprint = 10,
			createdAt = "13/12/2025",
			cards = {3199})
	@Clean({"RecintoEventosPecuarios:ExpoLavras Teste API",
			"PessoaFisica:85215246840"})
	public void testValidacaoVinculoPessoaRecinto() {
		LOGGER.trace("Salva uma nova pessoa física para ser vinculada ao recinto de eventos.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva um novo recinto de eventos pecuários.");
		JSONObject resultCreate = novo( TestUtils.jsonFromFile(FILE_PATH + "create.json"),
				Pair.of("pessoaList[0].id", pessoaFisicaCreate.getInt("id"))
		);
		Integer createdId = resultCreate.optInt("id");
		assertNotNull(createdId);

		LOGGER.trace("Faz a busca pela pessoa vinculada ao recinto.");
		Integer pessoaId = resultCreate.getJSONArray("pessoaList").getJSONObject(0).getInt("id");
		assertNotNull(pessoaId);
		JSONObject pessoaFisica = get(PessoaFisicaAPITestCase.API_PATH + "/" + pessoaId, 200, null, JSONObject.class);
		assertEquals(pessoaFisica.get("id"), pessoaId);

		LOGGER.trace("Tenta desativar a pessoa e espera erro.");
		pessoaFisica.put("status","INATIVO");
		String errorMessage = put(PessoaFisicaAPITestCase.API_PATH + "/" + pessoaId, 409, pessoaFisica, JSONObject.class).getString("message");
		this.assertContainsOrER(errorMessage,"Não é possível inativar a Pessoa Física. Ela está associada a um ou mais Recintos de Eventos Pecuários que se encontram ATIVOS");

		LOGGER.trace("Desativa o recinto de eventos pecuários.");
		resultCreate= get(API_PATH + "/" + createdId, 200, null, JSONObject.class);
		resultCreate.put("status","INATIVO");
		put(API_PATH + "/" + createdId, 200, resultCreate, JSONObject.class);

		LOGGER.trace("Desativa a pessoa, dessa vez, esperando sucesso.");
		assertNotNull(put(PessoaFisicaAPITestCase.API_PATH + "/" + pessoaId, 200, pessoaFisica, JSONObject.class));
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Verifica o limite de caracteres dos campos nome e complemento.",
			sprint = 10,
			createdAt = "13/12/2025",
			cards = {3200})
	@Clean({"RecintoEventosPecuarios:ExpoLavras Teste API",
			"PessoaFisica:09668406079"})
	public void testTamanhoMaximoCampos() {
		LOGGER.trace("Tenta salvar um novo recinto de eventos pecuários com nome acima de 255 caracteres e espera erro.");
		JSONObject recinto = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		recinto.put("nome", TestUtils.randomString(256));

		LOGGER.trace("Salva uma nova pessoa para ser vinculada ao recinto.");
		JSONArray pessoaList = new JSONArray();
		pessoaList.put(PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create.json")));

		LOGGER.trace("Salva um novo recinto de eventos pecuários.");
		recinto.put("pessoaList", pessoaList);
		String errorMessage = post(API_PATH, 400, recinto, JSONObject.class).getJSONArray("errors").getJSONObject(0).getString("message");
		assertContainsOrER(errorMessage, "O nome do recinto deve ter no máximo 255 caracteres");

		LOGGER.trace("Tenta criar com exatamente 255 caracteres e espera sucesso.");
		recinto.put("nome",TestUtils.randomString(255));
		Integer idRecinto =  post(API_PATH, 201, recinto, JSONObject.class).getInt("id");
		assertNotNull(idRecinto);

		LOGGER.trace("Tenta salvar o recinto de eventos pecuários com complemento acima de 255 caracteres e espera erro.");
		recinto.put("nome", "ExpoLavras Teste API");
		recinto.put("tipoRecintoEventoPecuario", "OUTRO");
		recinto.put("complemento", TestUtils.randomString(256));
		errorMessage = post(API_PATH, 400, recinto, JSONObject.class).getJSONArray("errors").getJSONObject(0).getString("message");
		assertContainsOrER(errorMessage, "O complemento deve ter no máximo 255 caracteres");

		LOGGER.trace("Tenta criar com exatamente 255 caracteres e espera sucesso.");
		recinto.put("complemento", TestUtils.randomString(255));
		recinto.put("id", idRecinto);
		put(API_PATH + "/" + idRecinto, 200, recinto, JSONObject.class);
	}
}
