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

public class FormularioSolicitacaoServicoAPITestCase extends IMAAPITestCase {
	private static final Logger LOGGER = LogManager.getLogger(FormularioSolicitacaoServicoAPITestCase.class);

	public final static String API_PATH = "/formulariosolicitacaoservico";
	public final static String FILE_PATH = "formulariosolicitacaoservico/";

	@SafeVarargs
	public static JSONObject novo(JSONObject formularioSolicitacaoServico, Pair<String,Object>... others) {
		LOGGER.trace("Caso 'others' seja diferente de null, sobrescreve o JSON.");
		TestUtils.applyOverrides(formularioSolicitacaoServico, others);

		LOGGER.trace("Salva um novo Formulário de Solicitação de Serviço.");
		return post(API_PATH, 201, formularioSolicitacaoServico, JSONObject.class);
	}

	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinicius Pereira e Maria Vitória Sousa",
			description = "Metodo que busca todos e confere se o busca individual retorna os mesmos resultados",
			createdAt = "05/09/2025",
			sprint = 5)
	@CleanIgnored
	public void testFluxoFindAllAndCheck() {
		LOGGER.trace("Busca todos os formulários de solicitação de serviço de uma só vez e depois busca um a um. Deve vir os mesmos dados");
		super.testFluxoFindAllAndCheck(API_PATH, Optional.of("content"));
	}

	@Test
	@ZettaTest(
			qaAnalyst = "Marcos Vinicius Pereira e Maria Vitória Sousa",
			description = "Valida o fluxo básico de criação, consulta e edição de um formulário de solicitação de serviço, garantindo que os dados sejam salvos e atualizados corretamente.",
			createdAt = "05/09/2025",
			sprint = 5,
			cards = {1653,1448,1534})
	@Clean({"FormularioSolicitacaoServico:EmissaoCertidaoAtualizada"})
	public void testFluxoSimples() {
		LOGGER.trace("Salva um novo formulário de solicitação de serviço");
		JSONObject formularioSolicitacaoServico = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		JSONObject resultCreate = post(API_PATH, 201, formularioSolicitacaoServico, JSONObject.class);
		Integer createdId = resultCreate.optInt("id");
		LOGGER.debug("Created Id: {}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Busca e verifica os dados");
		JSONObject expectedResult = TestUtils.jsonFromFile(FILE_PATH + "create-result.json");
		expectedResult.put("id", createdId);
		this.assertJsonContains(get(API_PATH + "/" + createdId, 200, null, JSONObject.class), expectedResult);

		LOGGER.trace("Edita dados do formulário de solicitação de serviço e verifica se a edição foi feita como esperado.");
		resultCreate.put("nomeServico", "EmissaoCertidaoAtualizada");
		JSONObject resultPut = put(API_PATH + "/" + createdId, 200, resultCreate, JSONObject.class);
		expectedResult.put("version", 1);
		expectedResult.put("nomeServico", "EmissaoCertidaoAtualizada");
		this.assertJsonContains(resultPut, expectedResult);
	}

	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinicius Pereira e Maria Vitória Sousa",
			description = "Valida que não é possível cadastrar o mesmo formulário de serviço mais de uma vez.",
			createdAt = "08/09/2025",
			sprint = 5,
			cards = {1653, 1640})
	@Clean({"FormularioSolicitacaoServico:EmissaoCertidao"})
	public void testFormularioServicoDuplicado() {
		LOGGER.trace("Salva um novo formulário de solicitação de serviço");
		JSONObject formularioSolicitacaoServico = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		post(API_PATH, 201, formularioSolicitacaoServico, JSONObject.class);

		LOGGER.trace("Tenta salvar o mesmo formulario novamente e espera erro de registro duplicado");
		post(API_PATH, 409, formularioSolicitacaoServico, JSONObject.class);
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Tenta editar um formulário e espera que ele não seja editado",
			createdAt = "09/09/2025",
			sprint = 5,
			cards = {1449} )
	@Clean({"FormularioSolicitacaoServico:EmissaoCertidao"})
	public void testBloquearEdicao() {
		LOGGER.trace("Salva um novo formulário de solicitação de serviço");
		JSONObject formularioSolicitacaoServico = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		JSONObject resultCreate = post(API_PATH, 201, formularioSolicitacaoServico, JSONObject.class);
		Integer createdId = resultCreate.optInt("id");
		assertNotNull(createdId);

		LOGGER.trace("Faz a edição do formulário e espera que o campo não seja editado");
		resultCreate.getJSONArray("documentoList").getJSONObject(0).put("nomeDocumento", "NovoNomeDocumento");
		JSONObject resultPut = put(API_PATH + "/" + createdId, 200, resultCreate, JSONObject.class);

		JSONObject expectedResultPut = TestUtils.jsonFromFile(FILE_PATH + "create-result.json");
		expectedResultPut.put("version", 1);
		this.assertJsonContains(resultPut, expectedResultPut);
	}
}