package br.ima.test.web.cases;

import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONObject;
import org.testng.annotations.Test;

import br.ima.test.api.cases.EspecieAPITestCase;
import br.ima.test.web.Botao;
import br.ima.test.web.IMAFrontEnd;
import br.ima.test.web.IMAWebTestCase;
import br.ima.test.web.Menu;
import br.zettalenium.test.core.TestUtils;
import br.zettalenium.test.core.db.Clean;
import br.zettalenium.test.core.db.SQL;
import br.zettalenium.test.core.documentation.ZettaTest;
import br.zettalenium.test.core.web.ZettaAssertions;
import lombok.Builder;

public class CampoComplementarWebTestCase extends IMAWebTestCase {
	private static final Logger LOGGER = LogManager.getLogger(CampoComplementarWebTestCase.class);
	private final static String FILE_PATH = "campocomplementar/";

	@Builder(toBuilder = true)
	public static class CampoComplementarForm {
		private String tipo;
		private List<String> valor;

		private List<String> grupoEspecie;
		private List<String> nomeEspecie;
	}

	private static final Map<String, String> TIPO_CAMPO_MAP = Map.of(
			"Tipo de Manejo",
			"TIPO_MANEJO",
			"Área de atuação",
			"AREA_ATUACAO",
			"Venda de Reprodutores",
			"VENDA_REPRODUTORES",
			"Tipo de Exploração",
			"TIPO_EXPLORACAO"
	);

	public static void create(final IMAFrontEnd view, final CampoComplementarForm form) {
		LOGGER.trace("Criando um novo campo complementar");
		openMenu(view, Menu.ESPECIE);
		view.click(Botao.CAMPO_COMPLEMENTAR);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);

		view.click(Botao.ADICIONAR);
		view.assertMessageContains("Campo complementar à espécie adicionado!");
		view.click(Botao.CANCELAR);

		LOGGER.trace("Verifica se a criação foi persistida corretamente no banco de dados");
		checkOnDatabase(form);
	}

	public static void find(final IMAFrontEnd view, final CampoComplementarForm form) {
		LOGGER.trace("Buscando um novo campo complementar");
		openMenu(view, Menu.ESPECIE);
		view.click(Botao.CAMPO_COMPLEMENTAR);

		view.fill("tipo-campo-select", form.tipo);
		view.fill("grupo-select", form.grupoEspecie.get(0));
		view.fill("especie-select", form.nomeEspecie.get(0));
		view.fill("situacao-select", "Ativo");

		view.click("pesquisar-button");

		view.assertResultsOnResultTable(
				Pair.of("Tipo do campo", form.tipo),
				Pair.of("Espécies", form.nomeEspecie.get(0)),
				Pair.of("Situação", "Ativo")
		);
	}

	public static void putOnEditMode(final IMAFrontEnd view, final CampoComplementarForm form) {
		LOGGER.trace("Busca um novo campo complementar e o coloca em modo de edição");
		find(view, form);

		view.selectOnResultTable(
				Pair.of("Tipo do campo", form.tipo),
				Pair.of("Espécies", form.nomeEspecie.get(0)),
				Pair.of("Situação", "Ativo")
		);

		view.waitUntilIsVisible("tipo-campo-complementar-select");
	}

	public static void fillForm(final IMAFrontEnd view, final CampoComplementarForm form) {
		if (form != null) {
			view.fill("tipo-campo-complementar-select", form.tipo);

			for (int i = 0; i < form.valor.size(); i++) {
				view.fill("valor-input-" + i, form.valor.get(i));

				if (i < form.valor.size() - 1) {
					view.click("adicionar-outro-valor-button");
				}
			}

			for (int i = 0; i < form.grupoEspecie.size(); i++) {
				view.fill("grupo-select-" + i, form.grupoEspecie.get(i));
				view.fill("especie-select-" + i, form.nomeEspecie.get(i));

				if (i < form.nomeEspecie.size() - 1) {
					view.click("adicionar-especie-button");
				}
			}
		}
	}

	public static void checkOnDatabase(final CampoComplementarForm form) {
		ZettaAssertions.assertResultInDBMS(new SQL("campocomplementar-check.sql").addParam("nomeEspecie", form.nomeEspecie.get(0)),
				TIPO_CAMPO_MAP.get(form.tipo),
				form.valor.get(0),
				TestUtils.removeAccentsAndToUpper(form.grupoEspecie.get(0).toUpperCase()),
				form.nomeEspecie.get(0)
		);
	}


	@Test
	@ZettaTest(qaAnalyst = "Ricardo Terra",
			description = "Executa o fluxo de criação e edição de um campo complementar, preenchendo novos valores e validando a atualização bem-sucedida do registro.",
			createdAt = "01/08/2025",
			sprint = 3,
			cards = {945, 1097, 2483})
	@Clean({"CampoComplementar:5300100213",
			"CampoComplementar:5300100212"})
	public void testFluxoSimples() {
		LOGGER.trace("Cria duas novas espécies à quais o campo complementar será vinculado");
		EspecieAPITestCase.novo(TestUtils.jsonFromFile(EspecieAPITestCase.FILE_PATH + "create.json"));
		EspecieAPITestCase.novo(TestUtils.jsonFromFile(EspecieAPITestCase.FILE_PATH + "create-especie-exploracao.json"));

		LOGGER.trace("Cria um novo campo complementar");
		CampoComplementarForm form = TestUtils.fromJson(CampoComplementarForm.class, FILE_PATH + "create.json");
		create(view, form);

		LOGGER.trace("Coloca o novo campo em modo de edição e preenche o formulário.");
		putOnEditMode(view, form);
		view.fill("valor-input-0", "Área de pastagem editada");
		view.click("adicionar-outro-valor-button");
		view.fill("valor-input-1", "Área de pastagem editada 1");

		LOGGER.trace("Faz a edição e verifica se o campo foi atualizado com sucesso.");
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Campo complementar atualizado com sucesso");
	}


	@Test
	@ZettaTest(qaAnalyst = "Ricardo Terra",
			description = "Valida o tratamento de cadastros duplicados de campo complementar, verificando se o sistema exibe a mensagem de erro ao tentar criar um registro repetido.",
			createdAt = "04/08/2025",
			sprint = 3,
			cards = {685, 1382})
	@Clean({"CampoComplementar:5300100213",
			"CampoComplementar:5300100212"})
	public void testCadastroDuplicado() {
		LOGGER.trace("Cria duas novas espécies à quais o campo complementar será vinculado");
		EspecieAPITestCase.novo(TestUtils.jsonFromFile(EspecieAPITestCase.FILE_PATH + "create.json"));
		EspecieAPITestCase.novo(TestUtils.jsonFromFile(EspecieAPITestCase.FILE_PATH + "create-especie-exploracao.json"));

		LOGGER.trace("Cria um novo campo complementar");
		CampoComplementarForm form = TestUtils.fromJson(CampoComplementarForm.class, FILE_PATH + "create.json");
		create(view, form);

		LOGGER.trace("Tenta criar outro campo com os mesmos dados do anterior e espera que o sistema retorne erro");
		openMenu(view, Menu.ESPECIE);
		view.click(Botao.CAMPO_COMPLEMENTAR);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);

		view.click(Botao.ADICIONAR);
		view.assertDialogMessageContains(String.format("O tipo de campo complementar 'Tipo da Exploração' já está associado à(s) seguinte(s) espécie(s): %s e %s",
				form.nomeEspecie.get(1),
				form.nomeEspecie.get(0))
		);
	}
}