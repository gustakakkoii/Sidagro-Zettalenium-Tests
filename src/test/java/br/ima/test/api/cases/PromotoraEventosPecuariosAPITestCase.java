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

public class PromotoraEventosPecuariosAPITestCase extends IMAAPITestCase {
	private static final Logger LOGGER = LogManager.getLogger(PromotoraEventosPecuariosAPITestCase.class);

	public static final String FILE_PATH = "promotoraeventospecuarios/";
	protected static final String API_PATH = "/promotoraeventospecuarios";

	@SafeVarargs
	public static JSONObject novo(JSONObject promotoraEventosPecuarios, Pair<String,Object>... others) {
		LOGGER.trace("Caso 'others' seja diferente de null, sobrescreve o JSON.");
		TestUtils.applyOverrides(promotoraEventosPecuarios, others);

		LOGGER.trace("Salva uma nova Promotora de Eventos Pecuários.");
		return post(API_PATH, 201, promotoraEventosPecuarios, JSONObject.class);
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Verifica se a busca por id retorna os mesmo resultados da busca por todos.",
			sprint = 10,
			createdAt = "17/12/2025")
	@CleanIgnored
	public void testFluxoFindAllAndCheck() {
		LOGGER.trace("Busca todas as promotoras de eventos de uma só vez e depois busca uma a uma. Deve vir os mesmos dados.");
		super.testFluxoFindAllAndCheck(API_PATH, Optional.of("content"));
	}


	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinícius Pereira",
			description = "Valida o fluxo de criação, visualização e edição de uma promotora de eventos pecuários.",
			createdAt = "16/12/2025",
			sprint = 10)
	@Clean({"PromotoraEventosPecuarios:91900830000120",
			"PessoaFisica:85215246840",
			"PessoaJuridica:91900830000120"})
	public void testFluxoSimples() {
		LOGGER.trace("Salva uma nova pessoa física para ser vinculada à pessoa jurídica");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva uma nova Pessoa Jurídica");
		JSONObject pessoaJuridicaCreate = PessoaJuridicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pj1.json"),
				Pair.of("representanteLegalList[0].pessoaFisica.id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Cria a promotora de eventos pecuários já vinculada à Pessoa Jurídica proprietária.");
		JSONObject resultCreate = novo(TestUtils.jsonFromFile(FILE_PATH + "create.json"),
				Pair.of("proprietario.id", pessoaJuridicaCreate.getInt("id"))
		);
		Integer createdId = resultCreate.optInt("id");
		assertNotNull(createdId);

		LOGGER.trace("Busca a promotora criada e confere os dados retornados.");
		JSONObject expectedResult = TestUtils.jsonFromFile(FILE_PATH + "create-result.json");
		expectedResult.put("id", createdId);
		this.assertJsonContains(get(API_PATH + "/" + createdId, 200, null, JSONObject.class), expectedResult);

		LOGGER.trace("Edita o campo 'observacoes' da promotora e verifica se a atualização foi aplicada.");
		resultCreate.put("observacoes", "Promotora atualizada via teste automatizado");
		JSONObject resultPut = put(API_PATH + "/" + createdId, 202, resultCreate, JSONObject.class);

		expectedResult.put("version", 1);
		expectedResult.put("observacoes", "Promotora atualizada via teste automatizado");
		this.assertJsonContains(resultPut, expectedResult);
	}


	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinícius Pereira",
			description = "Valida que não é possível cadastrar uma promotora de eventos pecuários duplicada, esperando erro de registro.",
			createdAt = "17/12/2025",
			sprint = 10)
	@Clean({"PromotoraEventosPecuarios:91900830000120",
			"PessoaFisica:85215246840",
			"PessoaJuridica:91900830000120"})
	public void testRegistroDuplicado() {
		LOGGER.trace("Salva uma nova pessoa física para ser vinculada à pessoa jurídica");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva uma nova Pessoa Jurídica");
		JSONObject pessoaJuridicaCreate = PessoaJuridicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pj1.json"),
				Pair.of("representanteLegalList[0].pessoaFisica.id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Cria a promotora de eventos pecuários já vinculada à Pessoa Jurídica proprietária.");
		JSONObject resultCreate = novo(TestUtils.jsonFromFile(FILE_PATH + "create.json"),
				Pair.of("proprietario.id", pessoaJuridicaCreate.getInt("id"))
		);
		Integer createdId = resultCreate.optInt("id");

		LOGGER.debug("Promotora criada com ID: {}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Tenta salvar a mesma promotora novamente e espera erro de registro duplicado.");
		resultCreate.remove("id");
		post(API_PATH, 409, resultCreate, JSONObject.class);
	}


	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinícius Pereira",
			description = "Valida que não é possível criar uma promotora de eventos pecuários sem proprietário vinculado.",
			createdAt = "17/12/2025",
			sprint = 10)
	@Clean({"PromotoraEventosPecuarios:27692911000183",
			"PessoaFisica:09668406079",
			"PessoaJuridica:27692911000183"})
	public void testProprietarioObrigatorio() {
		LOGGER.trace("Carrega JSON de Promotora e remove o proprietário para testar regra de obrigatoriedade.");
		JSONObject promotora = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		promotora.remove("proprietario");

		LOGGER.trace("Tenta criar a promotora sem proprietário, e valida se o backend retornou a mensagem de erro esperada.");
		String errorMessage = post(API_PATH, 400, promotora, JSONObject.class).getJSONArray("errors").getJSONObject(0).getString("message");
		assertContainsOrER(errorMessage, "Promotora de Eventos Pecuários deve ter um proprietário relacionado");
	}
}