package br.ima.test.web.cases;

import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.Test;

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

public class PragaWebTestCase extends IMAWebTestCase {
	private static final Logger LOGGER = LogManager.getLogger(PragaWebTestCase.class);

	private final static String FILE_PATH = "praga/";

	@Builder(toBuilder = true)
	public static class PragaForm {
		private String nomeCientifico;
		private String nomePopular;
		private String status;
	}

	public static void create(final IMAFrontEnd view, final PragaForm form) {
		LOGGER.trace("Criando uma nova praga");
		openMenu(view, Menu.PRAGA);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);

		view.click(Botao.ADICIONAR);
		view.assertMessageContains("Praga adicionada com sucesso");

		ZettaAssertions.assertResultInDBMS(
				new SQL("praga-check.sql").addParam("nomeCientifico", form.nomeCientifico),
				form.nomePopular);
	}

	public static void find(final IMAFrontEnd view, final PragaWebTestCase.PragaForm form) {
		LOGGER.trace("Buscando uma nova praga");
		openMenu(view, Menu.PRAGA);

		view.click(Botao.FILTRAR);

		view.fill("search-input", form.nomeCientifico);
		view.fill("situacao-cadastro-select", form.status);

		view.click("search-icon");
		view.assertListSizeOnResultTable(1);

		view.assertResultsOnResultTable(
				Pair.of("Nome Científico", form.nomeCientifico),
				Pair.of("Nome Popular", form.nomePopular),
				Pair.of("Situação", form.status.toUpperCase())
		);
	}

	public static void putOnEditMode(final IMAFrontEnd view, final PragaWebTestCase.PragaForm form) {
		LOGGER.trace("Faz a busca por uma praga e caso encontre clica no botão para editar");
		find(view, form);

		view.selectOnResultTable(Pair.of("Nome Científico", form.nomeCientifico),
				Pair.of("Nome Popular", form.nomePopular),
				Pair.of("Situação", form.status.toUpperCase())
		);

		view.waitUntilIsVisible("nome-cientifico-input");
	}

	public static void fillForm(final IMAFrontEnd view, final PragaForm form) {
		LOGGER.trace("Preenche os campos da praga e espera que o sistema apresente uma mensagem de sucesso");
		if (form != null) {
			view.fill("nome-cientifico-input", form.nomeCientifico);
			view.fill("nome-popular-input", form.nomePopular);
		}
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Método que cadastra uma nova praga, faz a busca, edita e busca novamente para checar os resultados.",
			createdAt = "25/09/2025",
			sprint = 6,
			cards = {1795, 1844})
	@Clean({"Praga:AfídeosAutomatizados"})
	public void testFluxoSimples() {
		LOGGER.trace("Cria uma praga");
		PragaWebTestCase.PragaForm form = TestUtils.fromJson(PragaWebTestCase.PragaForm.class, FILE_PATH + "create-praga.json");

		create(view, form);

		LOGGER.trace("Coloca a nova praga em modo de edição e preenche o formulário.");
		putOnEditMode(view, form);

		form.nomePopular = "PulgãoAutomatizados";
		fillForm(view, form);

		LOGGER.trace("Faz a edição e verifica se a edição foi atualizada com sucesso.");
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Praga atualizada com sucesso");

		LOGGER.trace("Confirma no BD se a alteração foi de fato persistida");
		ZettaAssertions.assertResultInDBMS(
				new SQL("praga-check.sql").addParam("nomeCientifico", form.nomeCientifico),
				form.nomePopular);
	}


	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Método que testa o cadastro de duas pragas com os mesmos dados para validar erro de duplicidade",
			createdAt = "29/09/2025",
			sprint = 6)
	@Clean({"Praga:Canis lupus familiarisAutomatizados",
			"Praga:Canis lupus familiarisAutomatizados edit"})
	public void testCasoErro() {
		LOGGER.trace("Tenta cadastrar duas pragas com o mesmo nome cientifico para validar erro de duplicidade");
		PragaForm formDuplicado = TestUtils.fromJson(PragaForm.class, FILE_PATH + "duplicado.json");

		LOGGER.trace("Primeiro cadastro deve funcionar normalmente");
		create(view, formDuplicado);

		LOGGER.trace("Segundo cadastro deve disparar erro de duplicidade");
		openMenu(view, Menu.PRAGA);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, formDuplicado);

		view.click(Botao.ADICIONAR);
		view.assertDialogMessageContains("Já existe uma praga com o nome científico: "  + formDuplicado.nomeCientifico);

		LOGGER.trace("Ajusta os campos para que o cadastro funcione normalmente");
		view.fill("nome-cientifico-input", "Canis lupus familiarisAutomatizados edit");
		view.click(Botao.ADICIONAR);
		view.assertMessageContains("Praga adicionada com sucesso");
	}
}
