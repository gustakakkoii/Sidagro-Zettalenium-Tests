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

public class ProfissionalAnimalAPITestCase  extends IMAAPITestCase {
	private static final Logger LOGGER = LogManager.getLogger(ProfissionalAnimalAPITestCase.class);

	protected final static String API_PATH = "/profissionalareaanimal";
	public final static String FILE_PATH = "profissionalareaanimal/";

	@SafeVarargs
	public static JSONObject novo(JSONObject profissionalAnimal, Pair<String,Object>... others) {
		LOGGER.trace("Caso 'others' seja diferente de null, sobrescreve o JSON.");
		TestUtils.applyOverrides(profissionalAnimal, others);

		LOGGER.trace("Salva um novo Profissional da Área Animal.");
		return post(API_PATH, 201, profissionalAnimal, JSONObject.class);
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Verifica se a busca por id retorna os mesmo resultados da busca por todos.",
			sprint = 9,
			createdAt = "28/11/2025")
	@CleanIgnored
	public void testFluxoFindAllAndCheck() {
		LOGGER.trace("Busca todos os profissionais da área animal de uma só vez e depois busca um a um. Deve vir os mesmos dados.");
		super.testFluxoFindAllAndCheck(API_PATH, Optional.of("content"));
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Valida o fluxo básico de criação, consulta e edição de um profissional da área animal.",
			sprint = 9,
			createdAt = "28/11/2025",
			cards = {2996})
	@Clean({"ProfissionalAreaAnimal:85215246840",
			"PessoaFisica:85215246840"})
	public void testFluxoSimples() {
		LOGGER.trace("Salva uma nova Pessoa Física para ser vinculada ao Profissional.");
		JSONObject pessoa = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva um novo Profissional da área animal.");
		JSONObject resultCreate = novo(TestUtils.jsonFromFile(FILE_PATH + "create.json"),
				Pair.of("pessoaFisica.id", pessoa.getInt("id"))
		);
		Integer createdId = resultCreate.optInt("id");

		LOGGER.debug("Created Id: {}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Busca e verifica os dados.");
		JSONObject expectedResult = TestUtils.jsonFromFile(FILE_PATH + "create-result.json");
		expectedResult.put("id", createdId);
		JSONObject resultGet = get(API_PATH + "/" + createdId, 200, null, JSONObject.class);
		this.assertJsonContains(resultGet, expectedResult);

		LOGGER.trace("Edita dados do profissional da área animal e verifica se a edição foi feita como esperado.");
		resultGet.put("status", "INATIVO");
		JSONObject resultPut = put(API_PATH + "/" + createdId, 202, resultGet, JSONObject.class);
		expectedResult.put("version", 1);
		expectedResult.put("status", "INATIVO");
		this.assertJsonContains(resultPut, expectedResult);
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Valida se o sistema impede o cadastro de profissional da área animal sem pessoa física ou sem formação profissional, retornando as mensagens de erro esperadas em ambos os cenários.",
			sprint = 9,
			createdAt = "28/11/2025")
	@Clean({"ProfissionalAreaAnimal:09668406079",
			"PessoaFisica:09668406079"})
	public void testCamposObrigatorios() {
		LOGGER.trace("Tenta salvar um Profissional da área animal sem pessoa física e espera que retorne erro.");
		JSONObject profissionalAnimal = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		profissionalAnimal.remove("pessoaFisica");
		String errorMessage = post(API_PATH, 400,  profissionalAnimal, JSONObject.class).getJSONArray("errors").getJSONObject(0).getString("message");
		assertContainsOrER(errorMessage,"Pessoa Física é obrigatória");

		LOGGER.trace("Vincula uma Pessoa ao profissional.");
		JSONObject pessoa = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create.json"));
		profissionalAnimal.put("pessoaFisica", pessoa);

		LOGGER.trace("Tenta fazer o cadastro sem formação profissional e espera que retorna erro.");
		profissionalAnimal.remove("formacaoProfissional");
		errorMessage = post(API_PATH, 400,  profissionalAnimal, JSONObject.class).getJSONArray("errors").getJSONObject(0).getString("message");
		assertContainsOrER(errorMessage, "Formação Profissional é obrigatória");
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Verifica a regra que impede inativar uma pessoa vinculada a um profissional ativo, permitindo a inativação somente após o profissional também ser desativado.",
			sprint = 9,
			createdAt = "28/11/2025",
			cards = {2908, 2996})
	@Clean({"ProfissionalAreaAnimal:09668406079",
			"PessoaFisica:09668406079"})
	public void testValidacaoVinculoPessoaProfissional() {
		LOGGER.trace("Salva uma nova Pessoa Física para ser vinculada ao Profissional.");
		JSONObject pessoa = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Salva um novo profissional da área animal.");
		JSONObject profissionalAnimal = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		JSONObject resultCreate = novo(profissionalAnimal,
				Pair.of("pessoaFisica.id", pessoa.getInt("id"))
		);
		Integer createdId = resultCreate.optInt("id");

		LOGGER.debug("Created Id: {}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Faz a busca pela pessoa vinculada ao profissional.");
		Integer pessoaId = resultCreate.getJSONObject("pessoaFisica").optInt("id");
		assertNotNull(pessoaId);
		JSONObject pessoaFisica = get(PessoaFisicaAPITestCase.API_PATH + "/" + pessoaId, 200, null, JSONObject.class);
		assertEquals(pessoaFisica.get("id"), pessoaId);

		LOGGER.trace("Tenta desativar a pessoa e espera erro.");
		pessoaFisica.put("status","INATIVO");
		String errorMessage = put(PessoaFisicaAPITestCase.API_PATH + "/" + pessoaId, 409, pessoaFisica, JSONObject.class).getString("message");
		this.assertContainsOrER(errorMessage,"Não é possível inativar a Pessoa Física, pois ela está vinculada a um Profissional de Área Animal ATIVO");

		LOGGER.trace("Desativa o profissional da área animal.");
		profissionalAnimal= get(API_PATH + "/" + createdId, 200, null, JSONObject.class);
		profissionalAnimal.put("status","INATIVO");
		put(API_PATH + "/" + createdId, 202, profissionalAnimal, JSONObject.class);

		LOGGER.trace("Desativa a pessoa, dessa vez, esperando sucesso.");
		assertNotNull(put(PessoaFisicaAPITestCase.API_PATH + "/" + pessoaId, 200, pessoaFisica, JSONObject.class));
	}

	@Test
	@ZettaTest(
			qaAnalyst = "Maria Vitória Sousa",
			description = "Verifica o limite de caracteres dos campos CRMV-MG e Número do Conselho",
			createdAt = "28/11/2025",
			sprint = 9)
	@Clean({"ProfissionalAreaAnimal:09668406079",
			"PessoaFisica:09668406079"})
	public void testTamanhoMaximoCampos() {
		LOGGER.trace("Tenta salvar um profissional da área animal com CRMV-MG acima de 30 caracteres.");
		JSONObject profissionalAnimal = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		JSONObject pessoaFisica = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create.json"));
		profissionalAnimal.put("pessoaFisica", pessoaFisica);
		profissionalAnimal.put("numeroRegistroProfissional", TestUtils.randomString(31));
		String errorMessage = post(API_PATH, 400, profissionalAnimal, JSONObject.class).getJSONArray("errors").getJSONObject(0).getString("message");
		assertContainsOrER(errorMessage, "Número de Registro Profissional deve ter no máximo 30 caracteres");

		LOGGER.trace("Tenta criar com exatamente 30 caracteres (deve funcionar).");
		profissionalAnimal.put("numeroRegistroProfissional",TestUtils.randomString(30));
		post(API_PATH, 201, profissionalAnimal, JSONObject.class);
	}

	@Test
	@ZettaTest(
			qaAnalyst = "Maria Vitória Sousa",
			description = "Valida que o sistema impede o cadastro duplicado de um profissional da área animal, verificando se retorna a mensagem correta de erro.",
			createdAt = "01/12/2025",
			sprint = 9)
	@Clean({"ProfissionalAreaAnimal:09668406079",
			"PessoaFisica:09668406079"})
	public void testRegistroDuplicado() {
		LOGGER.trace("Salva uma nova Pessoa Física para ser vinculada ao Profissional.");
		JSONObject pessoa = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Salva um novo profissional da área animal.");
		JSONObject profissionalAnimal = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		novo(profissionalAnimal, Pair.of("pessoaFisica.id", pessoa.getInt("id")));

		LOGGER.trace("Tenta salvar o mesmo profissional e espera erro de registro duplicado.");
		String errorMessage = post(API_PATH, 409, profissionalAnimal, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, "Já existe um cadastro de profissional da área animal para a pessoa física selecionada");
	}
}
