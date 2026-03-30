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

public class PessoaJuridicaAPITestCase extends IMAAPITestCase {
	private static final Logger LOGGER = LogManager.getLogger(PessoaJuridicaAPITestCase.class);
	public final static String API_PATH = "/pessoajuridica";
	public final static String FILE_PATH = "pessoajuridica/";

	@SafeVarargs
	public static JSONObject novo(JSONObject pessoaJuridica, Pair<String,Object>... others) {
		LOGGER.trace("Caso 'others' seja diferente de null, sobrescreve o JSON.");
		TestUtils.applyOverrides(pessoaJuridica, others);

		LOGGER.trace("Salva uma nova Pessoa Jurídica.");
		return post(API_PATH, 201, pessoaJuridica, JSONObject.class);
	}

	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinicius Pereira",
			description = "Método que busca todos e confere se a busca individual retorna os mesmos resultados",
			createdAt = "23/10/2025",
			sprint = 7)
	@CleanIgnored
	public void testFluxoFindAllAndCheck() {
		LOGGER.trace("Busca todas as pessoas juridicas de uma só vez e depois busca uma a uma. Deve vir os mesmos dados");
		super.testFluxoFindAllAndCheck(API_PATH, Optional.of("content"));
	}

	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinicius Pereira",
			description = "Valida o fluxo completo de criação, consulta e edição de uma Pessoa Jurídica, assegurando que as informações sejam salvas e atualizadas corretamente.",
			createdAt = "23/10/2025",
			sprint = 7)
	@Clean({"PessoaFisica:85215246840",
			"PessoaJuridica:27692911000183"})
	public void testFluxoSimples() {
		LOGGER.trace("Salva uma nova pessoa física para ser vinculada à pessoa jurídica");
		JSONObject createPessoaFisica = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva uma nova Pessoa Jurídica");
		JSONObject resultCreate = novo(TestUtils.jsonFromFile(FILE_PATH + "create.json"),
				Pair.of("representanteLegalList[0].pessoaFisica.id", createPessoaFisica.getInt("id"))
		);
		Integer createadId = resultCreate.optInt("id");

		LOGGER.debug("Created Id: {}", createadId);
		assertNotNull(createadId);

		LOGGER.trace("Busca e verifica os dados");
		JSONObject expectedResult = TestUtils.jsonFromFile(FILE_PATH + "create-result.json");
		expectedResult.put("id", createadId);
		this.assertJsonContains(get(API_PATH + "/" + createadId, 200, null, JSONObject.class), expectedResult);

		LOGGER.trace("Edita dados da Pessoa Jurídica e verifica se a edição foi feita como esperado");
		resultCreate.put("nomeFantasia", "AlteracaoNomeFantasia");
		JSONObject resultPut = put(API_PATH + "/" + createadId, 200, resultCreate, JSONObject.class);
		expectedResult.put("version", 1);
		expectedResult.put("nomeFantasia", "AlteracaoNomeFantasia");
		this.assertJsonContains(resultPut, expectedResult);
	}

	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinicius Pereira",
			description = "Valida que não é possível cadastrar uma pessoa jurídica duplicada, esperando erro de registro.",
			createdAt = "23/10/2025",
			sprint = 7)
	@Clean({"PessoaFisica:85215246840",
			"PessoaJuridica:27692911000183"})
	public void testRegistroDuplicado() {
		LOGGER.trace("Salva uma nova pessoa física para ser vinculada à pessoa jurídica");
		JSONObject createPessoaFisica = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva uma nova Pessoa Jurídica");
		JSONObject resultCreate = novo(TestUtils.jsonFromFile(FILE_PATH + "create.json"), Pair.of("representanteLegalList[0].pessoaFisica", createPessoaFisica));
		Integer createadId = resultCreate.optInt("id");

		LOGGER.debug("Created Id: {}", createadId);
		assertNotNull(createadId);

		LOGGER.trace("Tenta salvar a mesma pessoa juridica novamente e espera erro de registro duplicado.");
		resultCreate.remove("id");
		post(API_PATH, 409, resultCreate, JSONObject.class);
	}

	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinicius Pereira",
			description = "Valida que não é possível criar uma Pessoa Jurídica com CNPJ inválido e verifica a mensagem de erro retornada.",
			createdAt = "24/10/2025",
			sprint = 7,
			cards = {2150})
	@Clean({"PessoaFisica:85215246840",
			"PessoaJuridica:00000000000000"})
	public void testCNPJInvalido() {
		LOGGER.trace("Salva uma nova pessoa física para ser vinculada à pessoa jurídica");
		JSONObject createPessoaFisica = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));
		Integer pessoaFisicaId = createPessoaFisica.optInt("id");
		assertNotNull(pessoaFisicaId);

		LOGGER.trace("Tenta criar uma Pessoa Jurídica com CNPJ inválido");
		JSONObject pessoaJuridica = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		pessoaJuridica.getJSONArray("representanteLegalList").getJSONObject(0).getJSONObject("pessoaFisica").put("id", pessoaFisicaId);
		pessoaJuridica.put("cnpj", "00000000000000");

		LOGGER.trace("Valida se a mensagem de erro retornada é a esperada");
		String errorMessage = post(API_PATH, 400, pessoaJuridica, JSONObject.class).getJSONArray("errors").getJSONObject(0).getString("message");
		assertContainsOrER(errorMessage, "CNPJ deve ser válido");
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Verifica a obrigatoriedade de pelo menos um Representante Legal vinculado à Pessoa Jurídica",
			createdAt = "04/11/2025",
			sprint = 7,
			cards = {2159})
	@Clean({"PessoaFisica:09668406079",
			"PessoaJuridica:27692911000183"})
	public void testRepresentanteInvalido() {
		LOGGER.trace("Tenta criar uma Pessoa Jurídica sem representante legal e espera que retorne erro");
		JSONObject pessoajuridica = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		pessoajuridica.remove("representanteLegalList");

		LOGGER.trace("Valida se a mensagem de erro retornada é a esperada");
		String errorMessage = post(API_PATH, 409, pessoajuridica, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, "Pessoa Jurídica deve possuir ao menos um representante");
	}
}