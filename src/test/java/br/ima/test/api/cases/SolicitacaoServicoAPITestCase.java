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

public class SolicitacaoServicoAPITestCase extends IMAAPITestCase {
	public static final Logger LOGGER = LogManager.getLogger(SolicitacaoServicoAPITestCase.class);

	public final static String API_PATH = "/solicitacaoservico";
	public final static String FILE_PATH = "solicitacaoservico/";

	@SafeVarargs
	public static JSONObject novo(JSONObject solicitacaoServico, Pair<String,Object>... others) {
		LOGGER.trace("Caso 'others' seja diferente de null, sobrescreve o JSON.");
		TestUtils.applyOverrides(solicitacaoServico, others);

		LOGGER.trace("Salva uma nova Solicitação de Serviço.");
		return post(API_PATH, 201, solicitacaoServico, JSONObject.class);
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Metodo que busca todos e confere se o busca individual retorna os mesmos resultados",
			createdAt = "16/09/2025",
			sprint = 5)
	@CleanIgnored
	public void testFluxoFindAllAndCheck() {
		LOGGER.trace("Busca todas as solicitações de serviço de uma só vez e depois busca uma a uma. Deve vir os mesmos dados");
		super.testFluxoFindAllAndCheck(API_PATH, Optional.of("content"));
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida o fluxo de criação, consulta e edição de uma solicitação de serviço, garantindo atualização correta do status de aprovação.",
			createdAt = "16/09/2025",
			sprint = 5,
			cards = {1517,1538,1615})
	@Clean({"FormularioSolicitacaoServico:EmissaoCertidao"})
	public void testFluxoSimples() {
		LOGGER.trace("Cria um novo formulário que será vinculado à solicitação de serviço.");
		JSONObject formularioCreate = FormularioSolicitacaoServicoAPITestCase.novo(TestUtils.jsonFromFile(FormularioSolicitacaoServicoAPITestCase.FILE_PATH + "create.json"));
		JSONArray documentoList = formularioCreate.getJSONArray("documentoList");

		LOGGER.trace("Verifica se o formulário foi criado como o esperado");
		assertNotNull(formularioCreate);
		assertEquals(2, documentoList.length());

		LOGGER.trace("Cria uma nova solicitação de serviço");
		JSONObject resultCreate = novo(TestUtils.jsonFromFile(FILE_PATH + "create.json"),
				Pair.of("formularioSolicitacaoServico", formularioCreate),
				Pair.of("anexoList[0].documentoSolicitacao", documentoList.getJSONObject(0)),
				Pair.of("anexoList[1].documentoSolicitacao", documentoList.getJSONObject(1))
		);
		Integer createdId = resultCreate.optInt("id");
		assertNotNull(createdId);

		LOGGER.trace("Busca e verifica os dados");
		JSONObject expectedResult = TestUtils.jsonFromFile(FILE_PATH + "create-result.json");
		expectedResult.put("id", createdId);
		this.assertJsonContains(get(API_PATH + "/" + createdId, 200, null, JSONObject.class), expectedResult);

		LOGGER.trace("Edita dados da solicitação e verifica se a edição foi feita como esperado.");
		resultCreate.put("statusAprovacao", "AGUARDANDO_CORRECOES");
		JSONObject resultPut = put(API_PATH + "/" + createdId, 200, resultCreate, JSONObject.class);
		expectedResult.put("statusAprovacao", "AGUARDANDO_CORRECOES");
		expectedResult.put("version", 1);
		this.assertJsonContains(resultPut, expectedResult);
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Método que testa a validação de aprovação tácita tentando criar um formulário que não permite aprovação e uma solicitação que permita",
			createdAt = "16/09/2025",
			sprint = 5)
	@Clean({"FormularioSolicitacaoServico:EmissaoCertidao"})
	public void testValidarAprovacao() {
		LOGGER.trace("Cria um novo formulário que não permite a aprovação tácita");
		JSONObject formularioSemAprovacao = FormularioSolicitacaoServicoAPITestCase.novo(TestUtils.jsonFromFile(FormularioSolicitacaoServicoAPITestCase.FILE_PATH + "create.json"));
		JSONArray documentoList = formularioSemAprovacao.getJSONArray("documentoList");

		LOGGER.trace("Verifica se o formulário foi criado como o esperado");
		assertNotNull(formularioSemAprovacao);
		assertEquals(2, documentoList.length());

		LOGGER.trace("Adiciona os documentos do formulário à solicitação");
		JSONObject solicitacaoComAprovacaoTacita = TestUtils.jsonFromFile(FILE_PATH + "create.json").put("aplicarAprovacaoTacita", true);
		solicitacaoComAprovacaoTacita.put("formularioSolicitacaoServico", formularioSemAprovacao);
		solicitacaoComAprovacaoTacita.getJSONArray("anexoList").getJSONObject(0).put("documentoSolicitacao", documentoList.getJSONObject(0));
		solicitacaoComAprovacaoTacita.getJSONArray("anexoList").getJSONObject(1).put("documentoSolicitacao", documentoList.getJSONObject(1));

		LOGGER.trace("Tenta cadastrar uma nova solicitação que permite a aprovação tácita com o formulário que não permite e espera um erro");
		String errorMessage = post(API_PATH, 409, solicitacaoComAprovacaoTacita, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage,"O formulário selecionado não permite aprovação tácita");

		LOGGER.trace("Altera para que a solicitação não permita aprovação tácita e faz o cadastro");
		post(API_PATH, 201, solicitacaoComAprovacaoTacita.put("aplicarAprovacaoTacita", false), JSONObject.class);
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida o fluxo de aprovação de uma solicitação, garantindo alterações de status corretas e retornos de erro para transições inválidas.",
			createdAt = "18/09/2025",
			sprint = 5,
			cards = {1647,1619,1528, 1667})
	@Clean({"FormularioSolicitacaoServico:EmissaoCertidao"})
	public void testFluxoAprovacao() {
		LOGGER.trace("Cria um novo formulário que será vinculado à solicitação de serviço.");
		JSONObject formularioCreate = FormularioSolicitacaoServicoAPITestCase.novo(TestUtils.jsonFromFile(FormularioSolicitacaoServicoAPITestCase.FILE_PATH + "create.json"));
		JSONArray documentoList = formularioCreate.getJSONArray("documentoList");

		LOGGER.trace("Verifica se o formulário foi criado como o esperado");
		assertNotNull(formularioCreate);
		assertEquals(2, documentoList.length());

		LOGGER.trace("Cria uma nova solicitação de serviço");
		JSONObject resultCreate = novo(TestUtils.jsonFromFile(FILE_PATH + "create.json"),
				Pair.of("formularioSolicitacaoServico", formularioCreate),
				Pair.of("anexoList[0].documentoSolicitacao", documentoList.getJSONObject(0)),
				Pair.of("anexoList[1].documentoSolicitacao", documentoList.getJSONObject(1))
		);
		Integer createdId = resultCreate.optInt("id");
		assertNotNull(createdId);

		LOGGER.trace("Verifica se o status inicial é 'AGUARDANDO_ANALISE_INICIAL'");
		assertEquals("AGUARDANDO_ANALISE_INICIAL", resultCreate.optString("statusAprovacao"));

		LOGGER.trace("Tenta alterar o status de 'AGUARDANDO_ANALISE_INICIAL' para 'APROVADO' e espera erro");
		resultCreate.put("statusAprovacao", "APROVADO");
		String errorMessage = put(API_PATH + "/" + createdId, 409, resultCreate, String.class);
		assertContainsOrER(errorMessage, "Somente solicitações com status PENDENTE podem ser aprovadas");

		LOGGER.trace("Altera o status para pendente e verifica o resultado");
		JSONObject expectedResult = TestUtils.jsonFromFile(FILE_PATH + "create-result.json");
		expectedResult.put("statusAprovacao", "PENDENTE");
		expectedResult.put("version", 1);
		resultCreate.put("statusAprovacao", "PENDENTE");
		resultCreate = put(API_PATH + "/" + createdId, 200, resultCreate, JSONObject.class);
		this.assertJsonContains(resultCreate, expectedResult);

		LOGGER.trace("Tenta alterar o status de 'PENDENTE' para 'AGUARDANDO_ANALISE_INICIAL' e espera erro");
		resultCreate = get(API_PATH + "/" + createdId, 200, null, JSONObject.class);
		resultCreate.put("statusAprovacao", "AGUARDANDO_ANALISE_INICIAL");
		errorMessage = put(API_PATH + "/" + createdId, 409, resultCreate, String.class);
		this.assertContainsOrER(errorMessage, "Não é possivel alterar o status para de PENDENTE para AGUARDANDO_ANALISE_INICIAL");

		LOGGER.trace("Altera o status de 'PENDENTE' para 'AGUARDANDO_CORRECOES' e verifica o  resultado");
		resultCreate = get(API_PATH + "/" + createdId, 200, null, JSONObject.class);
		resultCreate.put("statusAprovacao", "AGUARDANDO_CORRECOES");
		resultCreate = put(API_PATH + "/" + createdId, 200, resultCreate, JSONObject.class);
		expectedResult.put("statusAprovacao", "AGUARDANDO_CORRECOES");
		expectedResult.put("version", 2);
		this.assertJsonContains(resultCreate, expectedResult);

		LOGGER.trace("Retorna o status de 'AGUARDANDO_CORRECOES' para 'PENDENTE' e verifica o  resultado");
		resultCreate = get(API_PATH + "/" + createdId, 200, null, JSONObject.class);
		resultCreate.put("statusAprovacao", "PENDENTE");
		resultCreate = put(API_PATH + "/" + createdId, 200, resultCreate, JSONObject.class);
		expectedResult.put("statusAprovacao", "PENDENTE");
		expectedResult.put("version", 3);
		this.assertJsonContains(resultCreate, expectedResult);

		LOGGER.trace("Aprova a solicitação e verifica o resultado");
		resultCreate = get(API_PATH + "/" + createdId, 200, null, JSONObject.class);
		resultCreate.put("statusAprovacao", "APROVADO");
		resultCreate = put(API_PATH + "/" + createdId, 200, resultCreate, JSONObject.class);
		expectedResult.put("statusAprovacao", "APROVADO");
		expectedResult.put("version", 4);
		this.assertJsonContains(resultCreate, expectedResult);

		LOGGER.trace("Tenta alterar o status após a aprovação e espera que retorne uma mensagem de erro");
		resultCreate.put("statusAprovacao", "REPROVADO");
		errorMessage = put(API_PATH + "/" + createdId, 409, resultCreate, String.class);
		this.assertContainsOrER(errorMessage, "Solicitação de Serviço com status APROVADO, APROVADO TACITAMENTE ou REPROVADO não pode ser alterada, apenas visualizada");
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida se o sistema exige todos os documentos obrigatórios ao cadastrar uma solicitação, retornando erro quando algum está ausente.",
			createdAt = "18/09/2025",
			sprint = 5,
			cards = {1674})
	@Clean({"FormularioSolicitacaoServico:EmissaoCertidao"})
	public void testValidarDocumentosObrigatorios() {
		LOGGER.trace("Cria um novo formulário com dois documentos obrigatórios");
		JSONObject formularioSolicitacaoServico = FormularioSolicitacaoServicoAPITestCase.novo(TestUtils.jsonFromFile(FormularioSolicitacaoServicoAPITestCase.FILE_PATH + "create.json"));

		JSONArray documentoList = formularioSolicitacaoServico.getJSONArray("documentoList");

		LOGGER.trace("Verifica se o formulário foi criado como o esperado");
		assertNotNull(formularioSolicitacaoServico);
		assertEquals(2, documentoList.length());

		LOGGER.trace("Remove um dos documentos da solicitação");
		JSONObject solicitacaoServico = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		solicitacaoServico.put("formularioSolicitacaoServico", formularioSolicitacaoServico);
		solicitacaoServico.getJSONArray("anexoList").getJSONObject(0).put("documentoSolicitacao", documentoList.getJSONObject(0));
		solicitacaoServico.getJSONArray("anexoList").remove(1);

		LOGGER.trace("Tenta cadastrar uma nova solicitação com apenas um documento e espera erro");
		String errorMessage = post(API_PATH, 409, solicitacaoServico, JSONObject.class).getString("message");
		this.assertContainsOrER(errorMessage,"Documento obrigatório");
	}
}