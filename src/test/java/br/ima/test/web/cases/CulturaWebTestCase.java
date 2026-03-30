package br.ima.test.web.cases;

import java.util.List;

import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.Test;

import br.ima.test.api.cases.PragaAPITestCase;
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

public class CulturaWebTestCase extends IMAWebTestCase {
	private static final Logger LOGGER = LogManager.getLogger(CulturaWebTestCase.class);
	private final static String FILE_PATH = "cultura/";

	@Builder(toBuilder = true)
	public static class CulturaForm {
		private List<String> nomeVariedadeList;
		private List<String> pragaList;
		private InformacoesBasicasForm informacoesBasicasForm;
		private String status;

		public static class InformacoesBasicasForm {
			private String nomeCultura;
			private String tipoCultura;
		}

		public CulturaSearchForm toSearchForm() {
			return CulturaSearchForm.builder()
					.nomeCultura(this.informacoesBasicasForm.nomeCultura)
					.tipoCultura(this.informacoesBasicasForm.tipoCultura)
					.status(this.status)
					.build();
		}

	}

	@Builder
	public static class CulturaSearchForm {
		private String nomeCultura;
		private String tipoCultura;
		private String status;
	}

	public static void create(final IMAFrontEnd view, final CulturaForm form) {
		LOGGER.trace("Criando uma nova cultura");
		openMenu(view, Menu.CULTURA);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);

		view.click(Botao.ADICIONAR);
		view.assertMessageContains("Cultura adicionada com sucesso");

		checkOnDatabase(form);
	}

	public static void fillForm(final IMAFrontEnd view, final CulturaForm form) {
		LOGGER.trace("Preenche os campos da cultura e espera que o sistema apresente uma mensagem de sucesso");
		if (form != null) {
			if (form.informacoesBasicasForm != null) {
				view.fill("nome-cultura-input", form.informacoesBasicasForm.nomeCultura);
				view.fill("tipo-cultura-select", form.informacoesBasicasForm.tipoCultura);
			}

			for (int i = 0; i < form.nomeVariedadeList.size(); i++) {
				view.click("adicionar-variedade-button");
				view.fill("nome-variedade-input-" + i, form.nomeVariedadeList.get(i));
			}

			for (int i = 0; i < form.pragaList.size(); i++) {
				view.click("adicionar-praga-button");
				view.click(String.format("nome-popular-praga-button-%d", i));
				fillModalForm(view, "NOME POPULAR", form.pragaList.get(i));
			}
		}
	}

	public static void find(final IMAFrontEnd view, final CulturaSearchForm searchForm) {
		LOGGER.trace("Buscando uma nova cultura");
		openMenu(view, Menu.CULTURA);

		view.click(Botao.FILTRAR);

		view.fill("search-input", searchForm.nomeCultura);
		view.fill("tipo-cultura-select", searchForm.tipoCultura);
		view.fill("situacao-select", searchForm.status);

		view.click("search-icon");
		view.assertListSizeOnResultTable(1);

		view.assertResultsOnResultTable(
				Pair.of("Nome da Cultura", searchForm.nomeCultura),
				Pair.of("Tipo de Cultura", searchForm.tipoCultura),
				Pair.of("Situação", searchForm.status)
		);
	}

	public static void putOnEditMode(final IMAFrontEnd view, final CulturaSearchForm form) {
		LOGGER.trace("Faz a busca por uma cultura e caso encontre clica no botão para editar");
		find(view, form);

		view.selectOnResultTable(
				Pair.of("Nome da Cultura", form.nomeCultura),
				Pair.of("Tipo de Cultura", form.tipoCultura),
				Pair.of("Situação", form.status)
		);

		view.waitUntilIsVisible("nome-cultura-input");
	}

	private static void checkOnDatabase(CulturaForm form) {
		ZettaAssertions.assertResultInDBMS(
				new SQL("cultura-check.sql").addParam("nomeCultura", form.informacoesBasicasForm.nomeCultura),
				new Object[][] {
						{
								form.informacoesBasicasForm.tipoCultura.toUpperCase(),
								form.status.toUpperCase(),
								form.nomeVariedadeList.get(0)
						},
						{
								form.informacoesBasicasForm.tipoCultura.toUpperCase(),
								form.status.toUpperCase(),
								form.nomeVariedadeList.get(1)
						}
				}
		);
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Executa o fluxo de criação e edição de uma cultura, modificando informações e validando a atualização bem-sucedida do registro.",
			createdAt = "30/09/2025",
			sprint = 6,
			cards = {1861, 1871, 2040})
	@Clean({"Cultura:SojaTestesAutomatizados",
			"Praga:ExemplariusPragus"})
	public void testFluxoSimples() {
		LOGGER.info("Criando uma nova praga através do backend");
		PragaAPITestCase.novo(TestUtils.jsonFromFile(PragaAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Cria uma cultura");
		CulturaForm form = TestUtils.fromJson(CulturaForm.class, FILE_PATH + "create.json");

		create(view, form);

		LOGGER.trace("Coloca a nova cultura em modo de edição e preenche o formulário.");
		putOnEditMode(view, form.toSearchForm());
		view.fill("nome-variedade-input-0", "Arábica");

		LOGGER.trace("Faz a edição e verifica se a edição foi atualizada com sucesso.");
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Cultura atualizada com sucesso");
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida a restrição de unicidade no cadastro de culturas, garantindo que o sistema impeça a criação de registros duplicados.",
			createdAt = "30/09/2025",
			sprint = 6)
	@Clean({"Cultura:SojaTestesAutomatizados",
			"Praga:ExemplariusPragus"})
	public void testUnicidade() {
		LOGGER.info("Criando uma nova praga através do backend");
		PragaAPITestCase.novo(TestUtils.jsonFromFile(PragaAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Cria uma cultura");
		CulturaForm form = TestUtils.fromJson(CulturaForm.class, FILE_PATH + "create.json");

		create(view, form);

		LOGGER.trace("Tenta criar novamente com os mesmos dados e espera que retorne um erro");
		openMenu(view, Menu.CULTURA);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);

		view.click(Botao.ADICIONAR);
		view.assertDialogMessageContains(String.format("Já existe uma cultura com o nome: %s", form.informacoesBasicasForm.nomeCultura));
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida a unicidade das variedades em uma cultura, assegurando que o sistema exiba erro ao tentar cadastrar nomes duplicados.",
			createdAt = "30/09/2025",
			sprint = 6,
			cards = {1811})
	@Clean({"Cultura:SojaTestesAutomatizados",
			"Praga:ExemplariusPragus"})
	public void testUnicidadeVariedade() {
		LOGGER.info("Cria uma nova praga através do backend");
		PragaAPITestCase.novo(TestUtils.jsonFromFile(PragaAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Tenta criar uma cultura com variedades duplicadas e espera mensagem de erro");
		CulturaForm form = TestUtils.fromJson(CulturaForm.class, FILE_PATH + "create.json");
		form.nomeVariedadeList.set(0, "Soja tardiaAutomatizados");

		openMenu(view, Menu.CULTURA);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);

		view.click(Botao.ADICIONAR);
		view.assertDialogMessageContains(String.format("Não é possível cadastrar variedades com nomes iguais: %s", form.nomeVariedadeList.get(0)));
	}
}
