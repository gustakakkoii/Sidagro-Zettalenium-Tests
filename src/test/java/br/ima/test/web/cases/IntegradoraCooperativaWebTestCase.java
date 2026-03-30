package br.ima.test.web.cases;

import br.ima.test.util.EstadoEnum;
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

public class IntegradoraCooperativaWebTestCase extends IMAWebTestCase {
	private static final Logger LOGGER = LogManager.getLogger(IntegradoraCooperativaWebTestCase.class);

	private final static String FILE_PATH = "integradoracooperativa/";

	public static class IntegradoraCooperativaForm {
		private InformacoesBasicas informacoesBasicas;
		private InformacoesEnderecoForm informacoesEndereco;
		private InformacoesContato informacoesContato;

		public static class InformacoesBasicas {
			private String cnpj;
			private String razaoSocial;
			private String nomeFantasia;
			private String integradoraOuCooperativa;

			public String getCnpjSomenteDigitos() {
				return TestUtils.removerTudoNaoNumerico(this.cnpj);
			}
		}

		public static class InformacoesContato {
			private String tipoContato;
			private String email;
			private String observacoes;
		}

		public IntegradoraCooperativaSearchForm toSearchForm() {
			return IntegradoraCooperativaSearchForm.builder().
					razaoSocial(this.informacoesBasicas.razaoSocial)
					.cnpj(TestUtils.removerTudoNaoNumerico(informacoesBasicas.cnpj))
					.estado(this.informacoesEndereco.getEstado())
					.municipio(this.informacoesEndereco.getMunicipio())
					.integradoraOuCooperativa(this.informacoesBasicas.integradoraOuCooperativa)
					.situacao("Ativo")
					.build();
		}
	}

	@Builder
	public static class IntegradoraCooperativaSearchForm {
		private String razaoSocial;
		private String cnpj;
		private EstadoEnum estado;
		private String municipio;
		private String integradoraOuCooperativa;
		private String situacao;
	}

	public static void create(final IMAFrontEnd view, final IntegradoraCooperativaForm form) {
		LOGGER.trace("Criando uma nova integradora/cooperativa");
		openMenu(view, Menu.INTEGRADORA_COOPERATIVA);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);

		view.click(Botao.ADICIONAR);
		view.assertMessageContains("Integradora/cooperativa adicionada com sucesso!");
		view.click(Botao.CANCELAR);

		ZettaAssertions.assertResultInDBMS(
				new SQL("integradoracooperativa-check.sql").addParam("cnpj", form.informacoesBasicas.getCnpjSomenteDigitos()),
				form.informacoesBasicas.getCnpjSomenteDigitos(), form.informacoesBasicas.razaoSocial,
				form.informacoesBasicas.nomeFantasia, form.informacoesBasicas.integradoraOuCooperativa.toUpperCase());
	}

	public static void find(final IMAFrontEnd view, final IntegradoraCooperativaSearchForm searchForm) {
		LOGGER.trace("Buscando uma nova Integradora/cooperativa");
		openMenu(view, Menu.INTEGRADORA_COOPERATIVA);

		view.click(Botao.FILTRAR);

		view.fill("search-input", searchForm.razaoSocial);
		view.fill("cnpj-input", searchForm.cnpj);
		view.fill("municipio-input", searchForm.municipio);
		view.fill("integradora-cooperativa-select", searchForm.integradoraOuCooperativa);
		view.fill("situacao-select", searchForm.situacao);

		if (searchForm.estado != null) {
			view.fill("estado-select", searchForm.estado.getExtenso());
		}

		view.click("search-icon");
		view.assertListSizeOnResultTable(1);

		view.assertResultsOnResultTable(Pair.of("Nome", searchForm.razaoSocial),
				Pair.of("CNPJ", searchForm.cnpj),
				Pair.of("Integradora ou Cooperativa", searchForm.integradoraOuCooperativa.toUpperCase()),
				Pair.of("Situação", searchForm.situacao.toUpperCase())
		);
	}

	public static void putOnEditMode(final IMAFrontEnd view, final IntegradoraCooperativaSearchForm searchForm) {
		LOGGER.trace("Faz a busca por um produto e caso encontre clica no botão para editar");
		find(view, searchForm);

		view.selectOnResultTable(Pair.of("Nome", searchForm.razaoSocial),
				Pair.of("CNPJ", searchForm.cnpj),
				Pair.of("Integradora ou Cooperativa", searchForm.integradoraOuCooperativa.toUpperCase()),
				Pair.of("Situação", searchForm.situacao.toUpperCase())
		);

		view.waitUntilIsVisible("cnpj-input");
	}

	public static void fillForm(final IMAFrontEnd view, final IntegradoraCooperativaForm form) {
		LOGGER.trace("Preenche os campos da integradora/cooperativa");
		if (form != null) {
			if (form.informacoesBasicas != null) {
				view.fill("cnpj-input", form.informacoesBasicas.cnpj);
				view.fill("razao-social-input", form.informacoesBasicas.razaoSocial);
				view.fill("nome-fantasia-input", form.informacoesBasicas.nomeFantasia);
				view.fill("integradora-cooperativa-select", form.informacoesBasicas.integradoraOuCooperativa);
			}

			fillEnderecoForm(view, form.informacoesEndereco);

			if (form.informacoesContato != null) {
				view.fill("tipo-contato-select-obrigatorio-0", form.informacoesContato.tipoContato);
				view.fill("email-contato-input-obrigatorio-0", form.informacoesContato.email);
				view.fill("observacao-textarea-obrigatorio-0", form.informacoesContato.observacoes);
			}
		}
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida o fluxo completo de criação e edição de uma integradora, garantindo que as alterações sejam salvas e confirmadas com sucesso.",
			createdAt = "21/07/2025",
			sprint = 4,
			cards = {791, 792, 885, 887, 929, 1139})
	@Clean({"IntegradoraCooperativa:63008475000144"})
	public void testFluxoSimples() {
		LOGGER.trace("Cria uma nova integradora");
		IntegradoraCooperativaForm form = TestUtils.fromJson(IntegradoraCooperativaForm.class, FILE_PATH + "create.json");
		IntegradoraCooperativaSearchForm searchForm = form.toSearchForm();

		create(view, form);

		LOGGER.trace("Coloca a nova integradora em modo de edição e preenche o formulário.");
		putOnEditMode(view, searchForm);

		IntegradoraCooperativaForm editFormData = TestUtils.fromJson(IntegradoraCooperativaForm.class, FILE_PATH + "edit.json");
		fillForm(view, editFormData);

		LOGGER.trace("Faz a edição e verifica se a edição foi atualizada com sucesso.");
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Integradora/Cooperativa atualizada com sucesso!");
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Verifica se o sistema impede a edição de uma integradora com campos obrigatórios vazios, exibindo mensagem de erro e permitindo salvar somente após a correção.",
			createdAt = "21/07/2025",
			sprint = 4,
			cards = {800})
	@Clean({"IntegradoraCooperativa:63008475000144"})
	public void testErroEdicao() {
		LOGGER.trace("Cria uma nova integradora");
		IntegradoraCooperativaForm form = TestUtils.fromJson(IntegradoraCooperativaForm.class, FILE_PATH + "create.json");
		IntegradoraCooperativaSearchForm searchForm = form.toSearchForm();

		create(view, form);

		LOGGER.trace("Coloca a nova integradora em modo de edição e preenche o formulário.");
		putOnEditMode(view, searchForm);
		view.clearInput("email-contato-input-obrigatorio-0");

		LOGGER.trace("Tenta remover o email e espera que o sistema retorne erro.");
		view.click(Botao.SALVAR);
		view.assertDialogMessageContains("Por favor, verifique todos os campos obrigatórios do formulário.");

		view.fill("email-contato-input-obrigatorio-0", form.informacoesContato.email);
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
	}
}
