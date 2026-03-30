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

public class UsuarioAPITestCase extends IMAAPITestCase {
	private static final Logger LOGGER = LogManager.getLogger(UsuarioAPITestCase.class);

	protected final static String API_PATH = "/usuario";
	protected final static String FILE_PATH = "usuario/";

	@SafeVarargs
	public static JSONObject novo(JSONObject usuario, Pair<String,Object>... others) {
		LOGGER.trace("Caso 'others' seja diferente de null, sobrescreve o JSON.");
		TestUtils.applyOverrides(usuario, others);

		LOGGER.trace("Salva um novo Usuário.");
		return post(API_PATH, 201, usuario, JSONObject.class);
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Método que busca todos e confere se a busca individual retorna os mesmos resultados",
			sprint = 7,
			createdAt = "03/11/2025")
	@CleanIgnored
	public void testFluxoFindAllAndCheck() {
		LOGGER.trace("Busca todos os usuários de uma só vez e depois busca uma a uma. Deve vir os mesmos dados");
		super.testFluxoFindAllAndCheck(API_PATH, Optional.of("content"));
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida o fluxo completo de criação, consulta e edição de um usuário, garantindo que os dados sejam persistidos e atualizados corretamente na API.",
			createdAt = "03/11/2025",
			sprint = 7,
			cards = {2276, 2340, 2473})
	@Clean({"Usuario:78866141003"})
	public void testFluxoSimples() {
		LOGGER.trace("Salva um novo usuário");
		JSONObject resultCreate = novo(TestUtils.jsonFromFile(FILE_PATH + "create.json"));
		Integer createadId = resultCreate.optInt("id");
		LOGGER.debug("Created Id: {}", createadId);
		assertNotNull(createadId);

		LOGGER.trace("Busca e verifica os dados");
		JSONObject expectedResult = TestUtils.jsonFromFile(FILE_PATH + "create-result.json");
		expectedResult.put("id", createadId);
		this.assertJsonContains(get(API_PATH + "/" + createadId, 200, null, JSONObject.class), expectedResult);

		LOGGER.trace("Edita dados do usuário e verifica se a edição foi feita como esperado.");
		resultCreate.put("nome", "Ayrton Senna");
		JSONObject resultPut = put(API_PATH + "/" + createadId, 202, resultCreate, JSONObject.class);
		expectedResult.put("version", 1);
		expectedResult.put("nome", "Ayrton Senna");
		this.assertJsonContains(resultPut, expectedResult);
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida se o sistema impede o cadastro de usuários duplicados, retornando erro quando CPF ou email já existem.",
			createdAt = "14/07/2025",
			sprint = 7)
	@Clean({"Usuario:78866141003"})
	public void testRegistroDuplicado() {
		LOGGER.trace("Salva um novo usuário");
		JSONObject usuario = novo(TestUtils.jsonFromFile(FILE_PATH + "create.json"));

		LOGGER.trace("Tenta salvar o mesmo usuário e espera erro de registro duplicado.");
		String errorMessage = post(API_PATH, 409, usuario, JSONObject.class).getString("message");
		this.assertContainsOrER(errorMessage, "Usuário com CPF ou email já cadastrados");
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida se o sistema rejeita CPF e e-mails inválidos, permitindo cadastro apenas quando os campos estão corretos.",
			createdAt = "05/11/2025",
			sprint = 7)
	@Clean({"Usuario:78866141003"})
	public void testCamposInvalidos() {
		LOGGER.trace("Tenta salvar um usuário com CPF inválido e espera que retorne erro");
		JSONObject usuario = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		usuario.put("cpf", "123456789");
		String errorMessage = post(API_PATH, 400, usuario, JSONObject.class).getJSONArray("errors").getJSONObject(0).getString("message");
		this.assertContainsOrER(errorMessage, "CPF informado deve ser válido");

		LOGGER.trace("Ajusta o cpf e tenta cadastrar com email inválido");
		usuario.put("cpf", "78866141003");
		usuario.put("email", "emailinvalido@.com");
		errorMessage = post(API_PATH, 400, usuario, JSONObject.class).getJSONArray("errors").getJSONObject(0).getString("message");
		this.assertContainsOrER(errorMessage, "E-mail informado deve ser válido");

		LOGGER.trace("Ajusta o email e finaliza o cadastro");
		usuario.put("email", "email@gmail.com");
		assertNotNull(novo(usuario));
	}
}
