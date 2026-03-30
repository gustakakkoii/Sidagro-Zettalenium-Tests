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

public class PapelAPITestCase extends IMAAPITestCase {
	private static final Logger LOGGER = LogManager.getLogger(PapelAPITestCase.class);

	public final static String API_PATH = "/papel";
	public final static String FILE_PATH = "papel/";

	@SafeVarargs
	public static JSONObject novo(JSONObject papel, Pair<String,Object>... others) {
		LOGGER.trace("Caso 'others' seja diferente de null, sobrescreve o JSON.");
		TestUtils.applyOverrides(papel, others);

		LOGGER.trace("Salva um novo Papel");
		return post(API_PATH, 201, papel, JSONObject.class);
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Verifica a consistência dos dados quando todos os papéis são buscados e comparados individualmente e espera que os resultados sejam iguais.",
			createdAt = "24/11/2025",
			sprint = 8)
	@CleanIgnored
	public void testFluxoFindAllAndCheck() {
		LOGGER.trace("Busca todos os papeis de uma só vez e depois busca um a um. Deve vir os mesmos dados.");
		super.testFluxoFindAllAndCheck(API_PATH, Optional.of("content"));
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Verifica o fluxo de criação, consulta e edição quando um papel é manipulado e espera que os dados sejam salvos e atualizados corretamente.",
			createdAt = "24/11/2025",
			sprint = 8,
			cards = {2626})
	@Clean({"Papel:Funcionário IMA - Veterinário"})
	public void testFluxoSimples() {
		LOGGER.trace ("Salva um novo papel.");
		JSONObject papel = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		JSONObject resultCreate = post(API_PATH, 201, papel, JSONObject.class);
		Integer createdId = resultCreate.optInt("id");
		LOGGER.debug("Created Id: {}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Busca e verifica os dados.");
		JSONObject expectedResult = TestUtils.jsonFromFile(FILE_PATH + "create-result.json");
		expectedResult.put("id", createdId);
		JSONObject resultGet = get(API_PATH + "/" + createdId, 200, null, JSONObject.class);
		this.assertJsonContains(resultGet, expectedResult);

		LOGGER.trace("Edita dados do papel e verifica se a edição foi feita como esperado.");
		JSONObject papelEdit = TestUtils.jsonFromFile(FILE_PATH + "edit.json");
		papelEdit.put("id", createdId);
		JSONObject resultPut = put(API_PATH + "/" + createdId, 202, papelEdit, JSONObject.class);
		expectedResult.put("version", 1);
		expectedResult.put("status", "INATIVO");
		this.assertJsonContains(resultPut, expectedResult);
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Verifica a validação de duplicidade quando o mesmo papel é cadastrado novamente e espera que o sistema retorne erro.",
			createdAt = "24/11/2025",
			sprint = 8,
			cards = {2626})
	@Clean({"Papel:Funcionário IMA - Veterinário"})
	public void testRegistroDuplicado() {
		LOGGER.trace ("Salva um novo papel.");
		JSONObject papel = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		post(API_PATH, 201, papel, JSONObject.class);

		LOGGER.trace("Tenta salvar o mesmo papel e espera erro de registro duplicado.");
		String errorMessage = post(API_PATH, 409, papel, JSONObject.class). getString("message");
		LOGGER.debug("Mensagem de erro recebida: {}", errorMessage);
		assertContainsOrER(errorMessage, String.format("Já existe um papel com o nome: %s", papel.getString("nome")));
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Verifica a restrição de tipo quando um papel é cadastrado como BASE e espera que o sistema impeça a operação.",
			createdAt = "24/11/2025",
			sprint = 8)
	@Clean({"Papel:Funcionário IMA - Veterinário"})
	public void testPapelBase() {
		LOGGER.trace("Tenta cadastrar um papel do tipo base.");
		JSONObject papel = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		papel.put("tipoPapel", "BASE");
		JSONObject resultCreate = post(API_PATH, 201, papel, JSONObject.class);
		assertContainsOrER(resultCreate.getString("tipoPapel"), "COMPLEMENTAR");
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Verifica a validação de tipo quando a edição tenta alterar um papel para BASE e espera que o sistema rejeite a alteração.",
			createdAt = "26/11/2025",
			sprint = 8,
			cards = {2788})
	@Clean({"Papel:Funcionário IMA - Veterinário"})
	public void testEditPapelBase() {
		LOGGER.trace("Salva um novo papel do tipo complementar.");
		JSONObject papel = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		JSONObject resultCreate = post(API_PATH, 201, papel, JSONObject.class);

		Integer createdId = resultCreate.getInt("id");
		assertNotNull(createdId);

		LOGGER.trace("Tenta editar o tipo do papel para base.");
		JSONObject papelEdit = TestUtils.jsonFromFile(FILE_PATH + "edit.json");
		papelEdit.put("id", createdId);
		JSONObject resultPut = put(API_PATH + "/" + createdId, 202, papelEdit, JSONObject.class);
		assertContainsOrER(resultPut.getString("tipoPapel"), "COMPLEMENTAR");
	}
}
