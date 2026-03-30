package br.ima.test.api.cases;

import static br.zettalenium.test.core.BasicRest.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Arrays;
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

public class PessoaFisicaAPITestCase extends IMAAPITestCase {
	public final static String API_PATH = "/pessoafisica";
	public final static String FILE_PATH = "pessoafisica/";
	private static final Logger LOGGER =  LogManager.getLogger(PessoaFisicaAPITestCase.class);

	@SafeVarargs
	public static JSONObject novo(JSONObject pessoaFisica, Pair<String,Object>... others) {
		LOGGER.trace("Caso 'others' seja diferente de null, sobrescreve o JSON.");
		TestUtils.applyOverrides(pessoaFisica, others);

		LOGGER.trace("Salva uma nova Pessoa Física.");
		return post(API_PATH, 201, pessoaFisica, JSONObject.class);
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Método que cadastra uma nova pessoa física, faz a busca, edita e busca novamente para checar os resultados.",
			createdAt = "23/10/2025",
			sprint = 7)
	@CleanIgnored
	public void testFluxoFindAllAndCheck() {
		LOGGER.trace("Busca todas as pessoas físicas de uma só vez e depois busca uma a uma. Deve vir os mesmos dados");
		super.testFluxoFindAllAndCheck(API_PATH, Optional.of("content"));
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Valida o fluxo básico de criação, consulta e edição de uma pessoa física, garantindo que os dados sejam salvos e atualizados corretamente, incluindo alterações de sexo.",
			createdAt = "23/10/2025",
			sprint = 7,
			cards = {2175, 2253, 2349})
	@Clean({"PessoaFisica:09668406079"})
	public void testFluxoSimples() {
		LOGGER.trace("Salva uma nova pessoa física");
		JSONObject pessoaFisica = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		JSONObject resultCreate = novo(pessoaFisica);
		Integer createdId = resultCreate.optInt("id");

		LOGGER.debug("Created Id: {}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Busca e verifica os dados");
		JSONObject expectedResult = TestUtils.jsonFromFile(FILE_PATH + "create-result.json");
		expectedResult.put("id", createdId);
		this.assertJsonContains(get(API_PATH + "/"+ createdId, 200, null, JSONObject.class), expectedResult);

		LOGGER.trace("Edita dados da pessoa física e verifica se a edição foi feita como esperada");
		JSONObject resultGet = get(API_PATH + "/"+ createdId, 200, null, JSONObject.class);
		resultGet.put("sexo", "MASCULINO");
		JSONObject resultPut = put(API_PATH + "/" + createdId, 200, resultGet, JSONObject.class);
		expectedResult.put("version", 1);
		expectedResult.put("sexo", "MASCULINO");
		this.assertJsonContains(resultPut, expectedResult);
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Valida que o sistema impede o cadastro duplicado de uma pessoa física, verificando se retorna a mensagem correta de erro",
			createdAt = "27/10/2025",
			sprint = 7,
			cards = {2344})
	@Clean({"PessoaFisica:09668406079"})
	public void testRegistroDuplicado() {
		LOGGER.trace("Salva uma nova pessoa física");
		JSONObject pessoaFisica = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		post(API_PATH, 201, pessoaFisica, JSONObject.class);

		LOGGER.trace("Tenta salvar a mesma pessoa física novamente e espera erro de registro duplicado.");
		post(API_PATH, 409, pessoaFisica, JSONObject.class);

		String errorMessage = post(API_PATH, 409, pessoaFisica, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, String.format("Já existe um cadastro de Pessoa Física para o usuário de CPF: %s", pessoaFisica.getJSONObject("usuario").getString("cpf")));
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Valida que o sistema rejeita o cadastro de pessoa física com CPF inválido",
			createdAt = "27/10/2025",
			sprint = 7)
	@Clean({"PessoaFisica:00000000000"})
	public void testCPFInvalido() {
		LOGGER.trace("Cria pessoa física com CPF inválido");
		JSONObject pessoaFisica = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		pessoaFisica.getJSONObject("usuario").put("cpf", "00000000000");

		String errorMessage = post(API_PATH, 400, pessoaFisica, JSONObject.class).getJSONArray("errors").getJSONObject(0).getString("message");
		assertContainsOrER(errorMessage, "CPF informado deve ser válido");
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida que o sistema impede inativar uma pessoa física vinculada a outra, removendo o vínculo apenas após verificar os erros, e depois permite a inativação de ambas.",
			createdAt = "03/11/2025",
			sprint = 7,
			cards = {2269, 2338},
			notes = "O teste não está passando pois o existem 2 erros na funcionalidade, vinculados aos cards acima")
	@Clean({"PessoaFisica:09668406079",
			"PessoaFisica:20111389062"})
	public void testVinculoRepresentanteLegal() {
		LOGGER.trace("Salva uma nova pessoa física");
		JSONObject pessoaFisica = novo(TestUtils.jsonFromFile(FILE_PATH + "create.json"));
		Integer pessoaId = pessoaFisica.optInt("id");
		assertNotNull(pessoaId);

		LOGGER.trace("Salva uma segunda pessoa física vinculada à primeira");
		JSONObject representanteLegal = TestUtils.jsonFromFile(FILE_PATH + "create-representante.json");
		JSONObject representanteCreate = novo(representanteLegal,
				Pair.of("representanteLegalList[0].pessoaFisica.id", pessoaId)
		);
		Integer representanteId = representanteCreate.optInt("id");
		assertNotNull(representanteId);

		LOGGER.trace("Tenta inativar a primeira pessoa e espera que retorne erro");
		JSONObject getPessoaFisica = get(API_PATH + "/"+ pessoaId, 200, null, JSONObject.class);
		getPessoaFisica.put("status", "INATIVO");
		String errorMessage = put(API_PATH + "/" + pessoaId, 409, getPessoaFisica, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, "Não é possível inativar a Pessoa Física, pois ela está vinculada a um ou mais cadastros de Representante Legal");

		LOGGER.trace("Remove o vínculo entre as duas");
		JSONObject getRepresentanteLegal = get(API_PATH + "/" + representanteId, 200, null, JSONObject.class);
		getRepresentanteLegal.getJSONArray("representanteLegalList").remove(0);
		put(API_PATH + "/"+ representanteId, 200, getRepresentanteLegal, JSONObject.class);

		LOGGER.trace("Inativa a primeira pessoa");
		getPessoaFisica = get(API_PATH + "/" + pessoaId, 200, null, JSONObject.class);
		getPessoaFisica.put("status", "INATIVO");
		put(API_PATH + "/" + pessoaId, 200, getPessoaFisica, JSONObject.class);

		LOGGER.trace("Inativa a segunda pessoa");
		getRepresentanteLegal = get(API_PATH + "/" + representanteId, 200, null, JSONObject.class);
		getRepresentanteLegal.put("status", "INATIVO");
		put(API_PATH + "/" + representanteId, 200, getRepresentanteLegal, JSONObject.class);
	}
}
