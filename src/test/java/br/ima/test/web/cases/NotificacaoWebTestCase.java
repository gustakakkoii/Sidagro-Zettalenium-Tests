package br.ima.test.web.cases;

import static br.zettalenium.test.core.BasicRest.post;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.testng.Assert;

import br.ima.test.api.cases.NotificacaoAPITestCase;
import br.ima.test.web.Botao;
import br.ima.test.web.IMAWebTestCase;
import br.ima.test.web.Menu;
import br.zettalenium.test.core.TestUtils;
import br.zettalenium.test.core.documentation.ZettaTest;

public class NotificacaoWebTestCase extends IMAWebTestCase {
	private static final Logger LOGGER = LogManager.getLogger(NotificacaoWebTestCase.class);
	private static final String FILE_PATH = "notificacao/";

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida o fluxo completo de criação e busca de uma notificação, garantindo que a data registrada via API coincida com a exibida na interface e que a visualização funcione corretamente.",
			createdAt = "04/08/2025",
			sprint = 3)
	public void testFluxoSimples() {
		LOGGER.trace("Cria uma nova notificação pela API e salva a data de criação");
		String createdDate = post(NotificacaoAPITestCase.API_PATH, 201,
				TestUtils.jsonFromFile(FILE_PATH + "create-web.json"), JSONObject.class).getString("createdDate");

		LOGGER.trace("Busca por uma notificação e verifica se os dados foram trazidos corretamente.");
		openMenu(view, Menu.NOTIFICACAO);

		view.fill("search-input", "NovaNotificacao");
		view.click("search-icon");

		LOGGER.trace("Verifica se a data de criação na API e a data exibida no sistema são as mesmas");
		Assert.assertTrue(TestUtils.compararDatas(createdDate, view.getText("notificacao-data")));

		view.click(Botao.VISUALIZAR);
		view.click(Botao.FECHAR);
	}
}
