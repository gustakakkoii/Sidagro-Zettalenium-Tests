package br.ima.test.web.cases;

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
import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.Test;

import java.util.List;

public class UnidadeAdministrativaWebTestCase extends IMAWebTestCase {
	private static final Logger LOGGER = LogManager.getLogger(UnidadeAdministrativaWebTestCase.class);

	protected final static String FILE_PATH = "unidadeadministrativa/";

	public static class UnidadeAdministrativaForm {
		private InformacoesBasicasForm informacoesBasicasForm;
		private InformacoesEnderecoForm informacoesEnderecoForm;
		private List<InformacoesContatoForm> informacoesContatoFormList;
		private String status;

		public static class InformacoesBasicasForm {
			private String tipo;
			private String nome;
			private String sigla;
			private String unidadePai;
		}

		public static class InformacoesContatoForm {
			private String tipoContato;
			private String contato;
			private String observacoes;
		}

		public UnidadeAdministrativaSearchForm toSearchForm() {
			return UnidadeAdministrativaSearchForm.builder()
					.nome(this.informacoesBasicasForm.nome)
					.tipo(this.informacoesBasicasForm.tipo)
					.unidadePai(this.informacoesBasicasForm.unidadePai)
					.sigla(this.informacoesBasicasForm.sigla)
					.status(this.status)
					.build();
		}

	}

	@Builder
	public static class UnidadeAdministrativaSearchForm {
		private String nome;
		private String tipo;
		private String sigla;
		private String unidadePai;
		private String status;
	}

	public static void create(final IMAFrontEnd view, final UnidadeAdministrativaForm form) {
		LOGGER.trace("Criando uma nova unidade administrativa");
		openMenu(view, Menu.UNIDADE_ADMINISTRATIVA);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);

		view.click(Botao.ADICIONAR);
		view.assertMessageContains("Unidade administrativa adicionada com sucesso");
		view.click(Botao.CONFIRMAR);

		LOGGER.trace("Verifica se os dados foram persistidos corretamente");
		checkOnDataBase(form);
	}

	public static void find(final IMAFrontEnd view, final UnidadeAdministrativaSearchForm searchForm) {
		LOGGER.trace("Buscando uma unidade administrativa");
		openMenu(view, Menu.UNIDADE_ADMINISTRATIVA);
		view.click(Botao.FILTRAR);

		view.fill("search-input", searchForm.nome);
		view.fill("tipo-unidade-administrativa-select", searchForm.tipo);
		view.fill("unidade-pai-input", searchForm.unidadePai);
		view.fill("situacao-select", searchForm.status);

		view.click("search-icon");
		view.assertListSizeOnResultTable(1);

		view.assertResultsOnResultTable(Pair.of("UNIDADE ADMINISTRATIVA", searchForm.nome),
				Pair.of("SIGLA", searchForm.sigla),
				Pair.of("TIPO DA UNIDADE ADMINISTRATIVA", searchForm.tipo),
				Pair.of("SITUAÇÃO", searchForm.status)
		);
	}

	public static void putOnEditMode(final IMAFrontEnd view, final UnidadeAdministrativaSearchForm searchForm) {
		LOGGER.trace("Faz a busca por uma unidade administrativa e caso encontre clica no botão para editar");
		find(view, searchForm);

		view.selectOnResultTable(Pair.of("UNIDADE ADMINISTRATIVA", searchForm.nome),
				Pair.of("SIGLA", searchForm.sigla),
				Pair.of("TIPO DA UNIDADE ADMINISTRATIVA", searchForm.tipo),
				Pair.of("SITUAÇÃO", searchForm.status)
		);

		view.waitUntilIsVisible("tipo-unidade-administrativa-select");
	}

	public static void fillForm(final IMAFrontEnd view, final UnidadeAdministrativaForm form) {
		LOGGER.trace("Preenche os campos dos formulários de unidade administrativa ");
		if (form.informacoesBasicasForm != null) {
			view.fill("tipo-unidade-administrativa-select", form.informacoesBasicasForm.tipo);
			view.fill("nome-estabelecimento-input", form.informacoesBasicasForm.nome);
			view.fill("sigla-input", form.informacoesBasicasForm.sigla);
			view.fill("unidade-pai-input", form.informacoesBasicasForm.unidadePai);
		}


		fillEnderecoForm(view, form.informacoesEnderecoForm);


		if (form.informacoesContatoFormList != null) {
			LOGGER.trace("Preenchendo formulário de contato");
			for (int i = 0; i < form.informacoesContatoFormList.size(); i++) {
				view.fill("tipo-contato-select-obrigatorio-" + i, form.informacoesContatoFormList.get(i).tipoContato);

				if (form.informacoesContatoFormList.get(i).tipoContato.equals("E-mail")) {
					view.fill("email-contato-input-obrigatorio-" + i, form.informacoesContatoFormList.get(i).contato);
				}
				if (i < form.informacoesContatoFormList.size() - 1) {
					view.click("adicionar-contato-button");
				}
			}
		}
	}

	public static void checkOnDataBase(UnidadeAdministrativaForm form) {
		ZettaAssertions.assertResultInDBMS(
				new SQL("unidadeadministrativa-check.sql").addParam("nome", form.informacoesBasicasForm.nome),
				TestUtils.removeAccentsAndToUpper(form.informacoesBasicasForm.tipo), form.informacoesBasicasForm.sigla, form.status.toUpperCase()
		);
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Método que cadastra uma nova unidade administrativa, faz a busca, edita e busca novamente para checar os resultados.",
			createdAt = "22/10/2025",
			sprint = 6,
			cards = {2063, 2064, 2116})
	@Clean({"UnidadeAdministrativa:Coordenadoria Regional dos Testes Automatizados"})
	public void testFluxoSimples() {
		LOGGER.trace("Cria uma unidade administrativa ");
		UnidadeAdministrativaForm form = TestUtils.fromJson(UnidadeAdministrativaForm.class, FILE_PATH + "create.json");

		create(this.view, form);

		LOGGER.trace("Coloca a nova unidade em modo de edição e preenche o formulário.");
		putOnEditMode(this.view, form.toSearchForm());

		LOGGER.trace("Faz a edição e verifica se os dados foram atualizados com sucesso.");

		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Unidade administrativa atualizada com sucesso");
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Método que verifica se a validação de unicidade está funcionando corretamente",
			createdAt = "22/10/2025",
			sprint = 6)
	@Clean({"UnidadeAdministrativa:Coordenadoria Regional dos Testes Automatizados",
			"UnidadeAdministrativa:Coordenadoria Regional dos Testes Automatizados 2"})
	public void testValidacaoUnicidade() {
		LOGGER.trace("Cria uma unidade administrativa ");
		UnidadeAdministrativaForm form = TestUtils.fromJson(UnidadeAdministrativaForm.class, FILE_PATH + "create.json");

		create(this.view, form);

		LOGGER.trace("Tenta cadastrar uma nova unidade com os mesmos dados e espera que retorne erro de registro duplicado");
		openMenu(view, Menu.UNIDADE_ADMINISTRATIVA);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);

		view.click(Botao.ADICIONAR);
		view.assertDialogMessageContains(String.format("Já existe uma Unidade Administrativa com o nome: %s", form.informacoesBasicasForm.nome));

		LOGGER.trace("Altera o nome e a sigla e completa o cadastro");
		form.informacoesBasicasForm.nome = "Coordenadoria Regional dos Testes Automatizados 2";
		form.informacoesBasicasForm.sigla = "CRTA2";
		create(this.view, form);
	}
}
