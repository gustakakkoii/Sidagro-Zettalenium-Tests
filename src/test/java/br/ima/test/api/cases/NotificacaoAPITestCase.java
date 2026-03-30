package br.ima.test.api.cases;

import br.ima.test.api.IMAAPITestCase;
import br.zettalenium.test.core.TestUtils;
import br.zettalenium.test.core.db.Clean;
import br.zettalenium.test.core.documentation.ZettaTest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONObject;
import org.testng.annotations.Test;

import static br.zettalenium.test.core.BasicRest.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class NotificacaoAPITestCase extends IMAAPITestCase {
	private static final Logger LOGGER = LogManager.getLogger(NotificacaoAPITestCase.class);

	public final static String API_PATH = "/notificacao";
	private final static String FILE_PATH = "notificacao/";

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Método para testar o fluxo básico de notificações, incluindo a criação, marcação como lida e não lida, além da verificação da contagem de notificações não lidas em diferentes etapas do processo.",
			createdAt = "11/06/2025",
			sprint = 3)
	@Clean({"notificacao:1"})
	public void testFluxoSimples() {
		LOGGER.trace("Salva uma nova notificação");
		JSONObject resultCreate = post(API_PATH, 201, TestUtils.jsonFromFile(FILE_PATH + "create.json"), JSONObject.class);
		Integer createdId = resultCreate.getInt("id");
		LOGGER.debug("Created Id: {}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Salva duas notificações, faz leitura de uma, e verifica a quantidade de não lidas");
		Integer createdId2 = post(API_PATH, 201, TestUtils.jsonFromFile(FILE_PATH + "create.json"), JSONObject.class).getInt("id");
		Integer createdId3 = post(API_PATH, 201, TestUtils.jsonFromFile(FILE_PATH + "create.json"), JSONObject.class).getInt("id");
		put(API_PATH + "/ler/" + createdId, 200, null, null);
		Integer qtdNaoLidas = get(API_PATH + "/qtd-nao-lidas", 200, null, Integer.class);
		assertEquals(2, qtdNaoLidas);

		LOGGER.trace("Desfaz a leitura e checa se quantidade de não lidas aumentou");
		put(API_PATH + "/nao-ler/" + createdId, 200, null, null);
		qtdNaoLidas = get(API_PATH + "/qtd-nao-lidas", 200, null, Integer.class);
		assertEquals(3, qtdNaoLidas);

		LOGGER.trace("Lê todas as notificações e verifica a quantidade de não lidas");
		JSONObject idList = TestUtils.jsonFromFile(FILE_PATH + "idList.json");
		idList.getJSONArray("notificacaoIdList").put(createdId);
		idList.getJSONArray("notificacaoIdList").put(createdId2);
		idList.getJSONArray("notificacaoIdList").put(createdId3);
		idList.put("lida", true);

		put(API_PATH + "/alterar-status", 200, idList, JSONObject.class);
		qtdNaoLidas = get(API_PATH + "/qtd-nao-lidas", 200, null, Integer.class);
		assertEquals(0, qtdNaoLidas);

		LOGGER.trace("Desfaz a leitura de todas notificações e checa novamente a quantidade de lidas");
		idList.put("lida", false);
		put(API_PATH + "/alterar-status", 200, idList, null);
		qtdNaoLidas = get(API_PATH + "/qtd-nao-lidas", 200, null, Integer.class);
		assertEquals(3, qtdNaoLidas);
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Realiza buscas por notificações que não existem no sistema e espera que retorne códigos de erro.",
			createdAt = "11/06/2025",
			sprint = 3)
	@Clean({"notificacao:1"})
	public void testCasosDeErro() {
		LOGGER.trace("Tenta ler uma notificação que não existe e espera que retorne um erro");
		put(API_PATH + "/ler/1", 404, null, JSONObject.class);
		JSONObject msgErro = TestUtils.jsonFromFile(FILE_PATH + "erro.json");
		assertJsonContains(msgErro, msgErro);

		LOGGER.trace("Desfaz a leitura de uma notificação que não existe e espera que retorne um erro");
		put(API_PATH + "/nao-ler/1", 404, null, JSONObject.class);
		assertJsonContains(msgErro, msgErro);
	}
}
