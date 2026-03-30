package br.ima.test.api.cases;

import br.ima.test.api.IMAAPITestCase;
import br.zettalenium.test.core.TestUtils;
import br.zettalenium.test.core.db.Clean;
import br.zettalenium.test.core.db.CleanIgnored;
import br.zettalenium.test.core.documentation.ZettaTest;
import org.apache.commons.lang3.tuple.Pair;
import org.json.JSONObject;
import org.testng.annotations.Test;

import java.util.Optional;

import static br.zettalenium.test.core.BasicRest.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class CertificadoraSisbovAPITestCase extends IMAAPITestCase {
	protected final static String API_PATH = "/certificadorasisbov";
	protected final static String FILE_PATH = "certificadorasisbov/";

	@SafeVarargs
	public static JSONObject novo(JSONObject certificadoraSisbov, Pair<String, Object>... others) {
		LOGGER.trace("Caso 'others' seja diferente de null, sobrescreve o JSON.");
		TestUtils.applyOverrides(certificadoraSisbov, others);

		LOGGER.trace("Salva uma nova Certificadora Sisbov.");
		return post(API_PATH, 201, certificadoraSisbov, JSONObject.class);
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Verifica se a busca de uma certificadora específica retorna os mesmos registros presentes na listagem completa.",
			sprint = 9,
			createdAt = "02/12/2025")
	@CleanIgnored
	public void testFluxoFindAllAndCheck() {
		LOGGER.trace("Verifica se a busca individual e a busca por todas as certificadoras possuem os mesmos registros.");
		super.testFluxoFindAllAndCheck(API_PATH, Optional.of("content"));
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Verifica o fluxo completo de criação, consulta e edição de uma Certificadora Sisbov, assegurando que os dados sejam retornados corretamente e que as alterações sejam persistidas com sucesso.",
			sprint = 9,
			cards = {2952, 2983, 3093, 3223, 3298},
			createdAt = "02/12/2025")
	@Clean({"CertificadoraSisbov:91900830000120",
			"ProfissionalAreaAnimal:85215246840",
			"PessoaFisica:85215246840",
			"PessoaJuridica:91900830000120"})
	public void testFluxoSimples() {
		LOGGER.trace("Salva uma nova Pessoa Física para ser vinculada à pessoa jurídica");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva uma nova Pessoa Jurídica");
		JSONObject pessoaJuridicaCreate = PessoaJuridicaAPITestCase.novo(
				TestUtils.jsonFromFile(SHARED_JSON_PATH + "pj1.json"),
				Pair.of("representanteLegalList[0].pessoaFisica.id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Salva um novo Profissional de Área Animal.");
		JSONObject profissionalAnimalCreate = ProfissionalAnimalAPITestCase.novo(
				TestUtils.jsonFromFile(ProfissionalAnimalAPITestCase.FILE_PATH + "create.json"),
				Pair.of("pessoaFisica.id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Salva uma nova Certificadora Sisbov.");
		JSONObject resultCreate = novo(TestUtils.jsonFromFile(FILE_PATH + "create.json"),
				Pair.of("pessoaJuridica.id", pessoaJuridicaCreate.getInt("id")),
				Pair.of("profissionalAreaAnimal.id", profissionalAnimalCreate.getInt("id"))
		);
		Integer createdId = resultCreate.optInt("id");

		LOGGER.debug("Created Id: {}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Busca e verifica os dados.");
		JSONObject expectedResult = TestUtils.jsonFromFile(FILE_PATH + "create-result.json");
		expectedResult.put("id", createdId);
		expectedResult.getJSONObject("pessoaJuridica").put("id", resultCreate.getJSONObject("pessoaJuridica").get("id"));
		JSONObject resultGet = get(API_PATH + "/" + createdId, 200, null, JSONObject.class);
		this.assertJsonContains(resultGet, expectedResult);

		LOGGER.trace("Edita dados da Certificadora e verifica se a edição foi feita como esperado.");
		resultGet.put("nome", "Edicao Testes Automatizados");
		resultGet.put("credenciamento", "CRE-2025-4489");
		JSONObject resultPut = put(API_PATH + "/" + createdId, 202, resultGet, JSONObject.class);
		expectedResult.put("version", 1);
		expectedResult.put("nome", "Edicao Testes Automatizados");
		expectedResult.put("credenciamento", "CRE-2025-4489");
		this.assertJsonContains(resultPut, expectedResult);
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida o comportamento do campo 'possui certificadora escritório', garantindo erro quando marcado sem vínculo e sucesso quando informado com certificadora válida.",
			sprint = 9,
			createdAt = "02/12/2025",
			cards = {3010, 3028})
	@Clean({"CertificadoraSisbov:12463570000105",
			"CertificadoraSisbov:91900830000120",
			"ProfissionalAreaAnimal:85215246840",
			"PessoaFisica:85215246840",
			"PessoaFisica:20111389062",
			"PessoaJuridica:12463570000105",
			"PessoaJuridica:91900830000120"})
	public void testPossuiCertificadoraEscritorio() {
		LOGGER.trace("Tenta salvar uma nova Certificadora Sisbov com o campo 'possuiCertificadoraEscritorio' marcado, porém sem o vínculo com o escritório, e espera que o sistema retorne um erro.");
		JSONObject certificadoraSisbov = TestUtils.jsonFromFile(FILE_PATH + "create.json").put("possuiCertificadoraEscritorio", true);
		post(API_PATH, 400, certificadoraSisbov, JSONObject.class);

		LOGGER.trace("Salva uma nova Pessoa Física para ser vinculada à pessoa jurídica");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva uma nova Pessoa Jurídica");
		JSONObject pessoaJuridicaCreate = PessoaJuridicaAPITestCase.novo(
				TestUtils.jsonFromFile(SHARED_JSON_PATH + "pj1.json"),
				Pair.of("representanteLegalList[0].pessoaFisica.id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Salva um novo Profissional de Área Animal.");
		JSONObject profissionalAnimalCreate = ProfissionalAnimalAPITestCase.novo(
				TestUtils.jsonFromFile(ProfissionalAnimalAPITestCase.FILE_PATH + "create.json"),
				Pair.of("pessoaFisica.id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Salva uma nova Certificadora Sisbov que será vinculada como escritório.");
		JSONObject certificadoraEscritorioCreate = novo(
				TestUtils.jsonFromFile(FILE_PATH + "create-certificadora-escritorio.json"),
				Pair.of("pessoaJuridica.id", pessoaJuridicaCreate.getInt("id")),
				Pair.of("profissionalAreaAnimal.id", profissionalAnimalCreate.getInt("id"))
		);
		Integer createdId = certificadoraEscritorioCreate.optInt("id");
		assertNotNull(createdId);

		LOGGER.trace("Salva uma nova Pessoa Jurídica para ser vinculada à segunda Certificadora.");
		JSONObject pessoaFisica = TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create-representante.json");
		pessoaFisica.remove("representanteLegalList");
		JSONObject pessoaJuridicaResult = PessoaJuridicaAPITestCase.novo(
				TestUtils.jsonFromFile(PessoaJuridicaAPITestCase.FILE_PATH + "create-pj-certificadora.json"),
				Pair.of("representanteLegalList[0].pessoaFisica.id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Cadastra a segunda Certificadora vinculada à primeira.");
		certificadoraSisbov = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		certificadoraSisbov.put("profissionalAnimal", certificadoraEscritorioCreate.getJSONObject("profissionalAreaAnimal"));
		certificadoraSisbov.put("certificadoraEscritorio", certificadoraEscritorioCreate);
		certificadoraSisbov.put("pessoaJuridica", pessoaJuridicaResult);
		assertNotNull(post(API_PATH, 201, certificadoraSisbov, JSONObject.class));
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Verifica a validação dos vínculos ao tentar inativar a Pessoa Jurídica associada a uma Certificadora Sisbov, garantindo que o sistema impeça a operação enquanto houver dependência ativa.",
			sprint = 9,
			cards = {2941, 2952, 2980, 3003, 3005},
			createdAt = "03/12/2025")
	@Clean({"CertificadoraSisbov:91900830000120", "ProfissionalAreaAnimal:85215246840", "PessoaFisica:85215246840",
			"PessoaJuridica:91900830000120"})
	public void testValidacaoVinculos() {
		LOGGER.trace("Salva uma nova Pessoa Física para ser vinculada à pessoa jurídica");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva uma nova Pessoa Jurídica");
		JSONObject pessoaJuridicaCreate = PessoaJuridicaAPITestCase.novo(
				TestUtils.jsonFromFile(SHARED_JSON_PATH + "pj1.json"),
				Pair.of("representanteLegalList[0].pessoaFisica.id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Salva um novo Profissional de Área Animal.");
		JSONObject profissionalAnimalCreate = ProfissionalAnimalAPITestCase.novo(
				TestUtils.jsonFromFile(ProfissionalAnimalAPITestCase.FILE_PATH + "create.json"),
				Pair.of("pessoaFisica.id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Salva uma nova Certificadora Sisbov.");
		JSONObject resultCreate = novo(TestUtils.jsonFromFile(FILE_PATH + "create.json"),
				Pair.of("pessoaJuridica.id", pessoaJuridicaCreate.getInt("id")),
				Pair.of("profissionalAreaAnimal.id", profissionalAnimalCreate.getInt("id"))
		);
		Integer createdId = resultCreate.optInt("id");

		LOGGER.debug("Created Id: {}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Tenta inativar a Pessoa Jurídica vinculada à Certificadora e espera que retorne erro.");
		int pessoaJuridicaId = resultCreate.getJSONObject("pessoaJuridica").getInt("id");
		JSONObject pessoaJuridica = get(PessoaJuridicaAPITestCase.API_PATH + "/" + pessoaJuridicaId, 200, null, JSONObject.class).put("status", "INATIVO");
		String errorMessage = put(PessoaJuridicaAPITestCase.API_PATH + "/" + pessoaJuridicaId, 409, pessoaJuridica, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage,"Não é possível inativar a Pessoa Jurídica, pois ela está vinculada a uma ou mais Certificadoras Sisbov com status ATIVO");

		LOGGER.trace("Inativa a Certificadora e depois a Pessoa Jurídica, e dessa vez, espera que retorne código 200.");
		JSONObject resultGet = get(API_PATH + "/" + createdId, 200, null, JSONObject.class).put("status", "INATIVO");
		put(API_PATH + "/" + createdId, 202, resultGet, JSONObject.class);
		put(PessoaJuridicaAPITestCase.API_PATH + "/" + pessoaJuridicaId, 200, pessoaJuridica, JSONObject.class);
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Verifica a validação dos campos obrigatórios ao criar uma Certificadora Sisbov, garantindo que o sistema retorne erros apropriados quando campos essenciais estão ausentes.",
			sprint = 9,
			cards = {2952},
			createdAt = "03/12/2025")
	@Clean({"CertificadoraSisbov:27692911000183",
			"ProfissionalAreaAnimal:09668406079",
			"PessoaFisica:85215246840",
			"PessoaJuridica:91900830000120"})
	public void testCamposObrigatorios() {
		LOGGER.trace("Tenta salvar uma Certificadora sem Pessoa Jurídica e espera que retorne erro.");
		JSONObject certificadoraSisbov = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		certificadoraSisbov.getJSONObject("profissionalAreaAnimal").put("id", 1);
		String errorMessage = post(API_PATH, 400, certificadoraSisbov, JSONObject.class).getJSONArray("errors")
				.getJSONObject(0).getString("message");
		assertContainsOrER(errorMessage, "Pessoa Jurídica é obrigatória");

		LOGGER.trace("Salva uma nova Pessoa Física para ser vinculada à pessoa jurídica");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva uma nova Pessoa Jurídica para ser vinculada à Certificadora.");
		JSONObject pessoaJuridicaResult = PessoaJuridicaAPITestCase.novo(
				TestUtils.jsonFromFile(SHARED_JSON_PATH + "pj1.json"),
				Pair.of("representanteLegalList[0].pessoaFisica.id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Tenta salvar uma Certificadora sem o campo 'nome' e espera que retorne erro.");
		certificadoraSisbov.put("pessoaJuridica", pessoaJuridicaResult);
		certificadoraSisbov.remove("nome");
		errorMessage = post(API_PATH, 400, certificadoraSisbov, JSONObject.class).getJSONArray("errors")
				.getJSONObject(0).getString("message");
		assertContainsOrER(errorMessage, "Nome é obrigatório");

		LOGGER.trace("Tenta salvar uma Certificadora sem o campo 'credenciamento' e espera que retorne erro.");
		certificadoraSisbov.remove("credenciamento");
		certificadoraSisbov.put("nome", "Certificadora AgroTech Brasil");
		errorMessage = post(API_PATH, 400, certificadoraSisbov, JSONObject.class).getJSONArray("errors")
				.getJSONObject(0).getString("message");
		assertContainsOrER(errorMessage, "Credenciamento é obrigatório");

		LOGGER.trace("Tenta salvar uma Certificadora sem o campo 'statusCertificadoraSisbov' e espera que retorne erro.");
		certificadoraSisbov.remove("statusCertificadoraSisbov");
		certificadoraSisbov.put("credenciamento", "CRE-2025-4587");
		errorMessage = post(API_PATH, 400, certificadoraSisbov, JSONObject.class).getJSONArray("errors")
				.getJSONObject(0).getString("message");
		assertContainsOrER(errorMessage, "Status da certificadora SISBOV é obrigatório");

		LOGGER.trace("Tenta salvar uma Certificadora sem o campo 'possuiCertificadoraEscritorio' e espera que retorne erro.");
		certificadoraSisbov.remove("possuiCertificadoraEscritorio");
		certificadoraSisbov.put("statusCertificadoraSisbov", "REGULAR");
		errorMessage = post(API_PATH, 400, certificadoraSisbov, JSONObject.class).getJSONArray("errors")
				.getJSONObject(0).getString("message");
		assertContainsOrER(errorMessage, "Campo 'possui certificadora escritório' é obrigatório");
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Verifica se o sistema impede o cadastro de mais de uma Certificadora no mesmo CNPJ.",
			sprint = 9,
			createdAt = "03/12/2025",
			cards = {3104})
	@Clean({"CertificadoraSisbov:91900830000120",
			"ProfissionalAreaAnimal:85215246840",
			"PessoaFisica:85215246840",
			"PessoaJuridica:91900830000120"})
	public void testRegistrosDuplicados() {
		LOGGER.trace("Salva uma nova Pessoa Física para ser vinculada à pessoa jurídica");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva uma nova Pessoa Jurídica");
		JSONObject pessoaJuridicaCreate = PessoaJuridicaAPITestCase.novo(
				TestUtils.jsonFromFile(SHARED_JSON_PATH + "pj1.json"),
				Pair.of("representanteLegalList[0].pessoaFisica.id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Salva um novo Profissional de Área Animal.");
		JSONObject profissionalAnimalCreate = ProfissionalAnimalAPITestCase.novo(
				TestUtils.jsonFromFile(ProfissionalAnimalAPITestCase.FILE_PATH + "create.json"),
				Pair.of("pessoaFisica.id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Salva uma nova Certificadora Sisbov.");
		JSONObject resultCreate = novo(TestUtils.jsonFromFile(FILE_PATH + "create.json"),
				Pair.of("pessoaJuridica.id", pessoaJuridicaCreate.getInt("id")),
				Pair.of("profissionalAreaAnimal.id", profissionalAnimalCreate.getInt("id"))
		);
		Integer createdId = resultCreate.optInt("id");

		LOGGER.debug("Created Id: {}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Tenta salvar uma segunda com os mesmos dados e espera que retorne erro.");
		JSONObject resultGet = get(API_PATH + "/" + createdId, 200, null, JSONObject.class);
		resultGet.remove("id");
		String errorMessage = post(API_PATH, 409, resultGet, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, "Já existe uma Certificadora Sisbov cadastrada para a Pessoa Jurídica");
	}
}
