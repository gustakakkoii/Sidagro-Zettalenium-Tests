package br.ima.test.api.cases;

import static br.zettalenium.test.core.BasicRest.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Comparator;
import java.util.Optional;
import java.util.stream.IntStream;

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

public class AnaliseAPITestCase extends IMAAPITestCase {
	private static final Logger LOGGER = LogManager.getLogger(AnaliseAPITestCase.class);

	public final static String API_PATH = "/analise";
	public final static String FILE_PATH = "analise/";

	public static void novo(JSONObject analise) {
		LOGGER.trace("Criando nova análise");
		post(API_PATH, 201, analise, JSONObject.class);
	}

	public static void novaAnaliseExploracaoComEspecie(JSONObject analise) {
		LOGGER.trace("Cria uma nova especie e a adiciona ao json de cadastro de análise de Exploração.");
		JSONObject especie = post(EspecieAPITestCase.API_PATH, 201, TestUtils.jsonFromFile(EspecieAPITestCase.FILE_PATH + "create.json"), null, JSONObject.class);

		LOGGER.trace("Adiciona a nova espécie ao JSON e cria a nova análise");
		analise.getJSONObject("dto").put("especie", especie);
		post(API_PATH,201, analise, null, JSONObject.class);
	}


	private static JSONObject buscarAnaliseMaisRecente() {
		JSONArray content = get(API_PATH + "?statusAprovacao=PENDENTE", 200, null, JSONObject.class).getJSONArray("content");
		if (content == null || content.isEmpty()) {
			return null;
		}

		return IntStream.range(0, content.length())
				.mapToObj(content::getJSONObject)
				.max(Comparator.comparingLong(obj -> obj.getLong("id")))
				.orElse(null);
	}


	public static JSONObject aprovarAnaliseMaisRecente() {
		LOGGER.trace("Busca e aprova a análise pendente mais recente no sistema");
		JSONObject analiseComMaiorId = buscarAnaliseMaisRecente();

		if (analiseComMaiorId != null) {
			analiseComMaiorId.put("statusAprovacao", "APROVADO");
			return put(API_PATH + "/" + analiseComMaiorId.getInt("id"), 202, analiseComMaiorId, JSONObject.class);
		}
		return null;
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Método que busca todos e confere se o busca individual retorna os mesmos resultados",
			createdAt = "12/06/2025",
			sprint = 2)
	@CleanIgnored
	public void testFluxoFindAllAndCheck() {
		LOGGER.trace("Busca todas Análises de uma só vez e depois busca uma a uma. Deve vir os mesmos dados");
		super.testFluxoFindAllAndCheck(API_PATH, Optional.of("content"));
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida se o sistema retorna erro ao tentar salvar análises sem avaliação ou sem tipo de solicitação.",
			createdAt = "11/08/2025",
			sprint = 2,
			cards = {1087})
	@CleanIgnored
	public void testCasosErro() {
		LOGGER.trace("Tenta salvar uma análise sem avaliação e espera que retorne um erro.");
		JSONObject analise = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		analise.put("parecer", "Testes Funcionais");
		analise.remove("statusAprovacao");
		post(API_PATH, 400, analise, JSONObject.class);

		LOGGER.trace("Tenta salvar uma análise sem tipo e espera que retorne um erro.");
		analise = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		analise.remove("tipoSolicitacao");
		post(API_PATH, 400, analise, JSONObject.class);
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Método que testa a validação de que uma análise só pode ser editada se estiver nos status pendente para correções",
			createdAt = "11/08/2025",
			sprint = 2,
			cards = {1077})
	@Clean({"Especie:ANF002",
			"Analise:TestesFuncionais"})
	public void testValidacaoEdicao() {
		LOGGER.trace("Salva uma nova espécie");
		Integer especieId = EspecieAPITestCase.novo(TestUtils.jsonFromFile("especie/create.json")).getInt("id");

		LOGGER.trace("Salva uma nova análise");
		JSONObject analise = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		analise.getJSONObject("dto").getJSONObject("especie").put("id", especieId);
		JSONObject resultCreate = post(API_PATH, 201, analise, JSONObject.class);
		Integer createdId = resultCreate.optInt("id");

		LOGGER.debug("Created Id: {}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Tenta fazer a edição e espera que retorne erro");
		String errorMessage = put(API_PATH + "/" + createdId, 409, analise, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, "Não é possível atualizar a análise com o status: PENDENTE");

		LOGGER.trace("Exclui a avaliação recém criada");
		delete(API_PATH + "/" + createdId, 200, null, JSONObject.class);
	}
}