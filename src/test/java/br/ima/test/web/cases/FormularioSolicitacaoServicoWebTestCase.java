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
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class FormularioSolicitacaoServicoWebTestCase extends IMAWebTestCase {
	private static final Logger LOGGER = LogManager.getLogger(FormularioSolicitacaoServicoWebTestCase.class);
	private final static String FILE_PATH = "formulariosolicitacaoservico/";

	@Builder(toBuilder = true)
	public static class FormularioSolicitacaoServicoForm {
		private InformacoesBasicasForm informacoesBasicas;
		private List<DocumentoSolicitacaoForm> documentoSolicitacaoList;
		private String situacao;

		public static class InformacoesBasicasForm {
			private String nomeServico;
			private Boolean geraCertificado;
			private Boolean aplicaAprovacao;
		}

		public static class DocumentoSolicitacaoForm {
			private String nomeDocumento;
			private String descricaoDocumento;
			private Boolean obrigatoriedade;
		}

		public FormularioSolicitacaoServicoSearchForm toSearchForm() {
			return FormularioSolicitacaoServicoSearchForm.builder()
					.nomeServico(this.informacoesBasicas.nomeServico)
					.geraCertificado(this.informacoesBasicas.geraCertificado)
					.aplicaAprovacao(this.informacoesBasicas.aplicaAprovacao)
					.situacao(this.situacao)
					.build();
		}
	}

	@Builder
	public static class FormularioSolicitacaoServicoSearchForm {
		private String nomeServico;
		private Boolean geraCertificado;
		private Boolean aplicaAprovacao;
		private String situacao;
	}

	public static void create(final IMAFrontEnd view, final FormularioSolicitacaoServicoForm form) {
		LOGGER.trace("Criando formulário solicitação serviço.");
		openMenu(view, Menu.FORMULARIO_SOLICITACAO_SERVICO);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);

		view.click(Botao.SALVAR);
		view.assertMessageContains("Formulário de Solicitação de Serviço adicionado com sucesso");

		LOGGER.trace("Valida a criação no banco de dados");
		checkOnDatabase(form);
	}

	public static void fillForm(final IMAFrontEnd view, final FormularioSolicitacaoServicoForm form) {
		if (form.informacoesBasicas != null) {
			view.fill("nome-servico-input", form.informacoesBasicas.nomeServico);
			view.fill("gera-certificado-radio", TestUtils.toSimNao(form.informacoesBasicas.geraCertificado));
			view.fill("aprovacao-tacita-radio", TestUtils.toSimNao(form.informacoesBasicas.aplicaAprovacao));
		}
		if (form.documentoSolicitacaoList != null) {
			for (int i = 0; i < form.documentoSolicitacaoList.size() ; i++) {
				view.fill("nome-documento-input-" + i, form.documentoSolicitacaoList.get(i).nomeDocumento);
				view.fill("descricao-documento-textarea-" + i, form.documentoSolicitacaoList.get(i).descricaoDocumento);

				LOGGER.trace("O primeiro não tem o campo de obrigatoriedade");
				if (i > 0) {
					view.fill("obrigatorio-radio-" + i, TestUtils.toSimNao(form.documentoSolicitacaoList.get(i).obrigatoriedade));
				}

				LOGGER.trace("Último registro, por isso não é necessário clicar no botão de adicionar mais um");
				if (i < form.documentoSolicitacaoList.size() - 1) {
					view.click("adicionar-documento-button");
				}
			}
		}
	}

	public static void find(final IMAFrontEnd view, final FormularioSolicitacaoServicoSearchForm searchForm) {
		LOGGER.trace("Buscando uma novo formulário de solicitação");
		openMenu(view, Menu.FORMULARIO_SOLICITACAO_SERVICO);

		view.click(Botao.FILTRAR);

		view.fill("search-input", searchForm.nomeServico);
		view.fill("aplica-se-aprovacao-tacita-select", TestUtils.toSimNao(searchForm.aplicaAprovacao));
		view.fill("gera-certificado-select", TestUtils.toSimNao(searchForm.geraCertificado));
		view.fill("situacao-select", searchForm.situacao);

		view.click("search-icon");
		view.assertListSizeOnResultTable(1);

		view.assertResultsOnResultTable(
				Pair.of("Serviço", searchForm.nomeServico),
				Pair.of("Aplica Aprovação Tácita?", TestUtils.toSimNao(searchForm.aplicaAprovacao)),
				Pair.of("Situação", searchForm.situacao)
		);
	}

	public static void putOnEditMode(final IMAFrontEnd view, final FormularioSolicitacaoServicoSearchForm searchForm) {
		LOGGER.trace("Coloca o registro em modo de edição");
		find(view, searchForm);

		view.selectOnResultTable(
				Pair.of("Serviço", searchForm.nomeServico),
				Pair.of("Aplica Aprovação Tácita?", TestUtils.toSimNao(searchForm.aplicaAprovacao)),
				Pair.of("Situação", searchForm.situacao)
		);

		view.assertFieldValue("nome-servico-input", searchForm.nomeServico);
	}

	private static void checkOnDatabase(FormularioSolicitacaoServicoForm form) {
		LOGGER.trace("Valida os campos únicos do serviço");
		ZettaAssertions.assertResultInDBMS(
				new SQL("formulariosolicitacaoservico-check.sql").addParam("nomeServico", form.informacoesBasicas.nomeServico),
				form.informacoesBasicas.geraCertificado,
				form.informacoesBasicas.aplicaAprovacao,
				form.situacao.toUpperCase()
		);

		LOGGER.trace("Valida os documentos associados");
		for (var doc : form.documentoSolicitacaoList) {
			ZettaAssertions.assertResultInDBMS(
					new SQL("documentosolicitacao-check.sql").addParam("nomeServico", form.informacoesBasicas.nomeServico).addParam("nomeDocumento", doc.nomeDocumento),
					doc.nomeDocumento,
					doc.obrigatoriedade,
					doc.descricaoDocumento
			);
		}
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Testa o fluxo completo de criação, edição e inativação de um formulário de solicitação de serviço, garantindo que a atualização seja confirmada e refletida na busca.",
			createdAt = "05/09/2025",
			sprint = 5,
			cards = {1538,1594, 1515, 1534, 1200, 1198, 1327, 1203, 1466})
	@Clean({"FormularioSolicitacaoServico:TestesWEBAutomatizados"})
	public void testFluxoSimples() {
		LOGGER.trace("Cria um formulário");
		FormularioSolicitacaoServicoForm form = TestUtils.fromJson(FormularioSolicitacaoServicoForm.class, FILE_PATH + "create.json");

		create(view, form);

		LOGGER.trace("Coloca o novo formulário em modo de edição e o preenche");
		FormularioSolicitacaoServicoSearchForm searchForm = form.toSearchForm();
		putOnEditMode(view, searchForm);

		LOGGER.trace("Desativa o formulário");
		view.click(Botao.INATIVAR);
		view.click(Botao.CONFIRMAR);
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Formulário de Solicitação de Serviço atualizado com sucesso");

		LOGGER.trace("Faz a busca novamente e verifica se a edição foi concluída");
		searchForm.situacao = "Inativo";
		find(view, searchForm);
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida a regra de unicidade ao cadastrar formulários de solicitação de serviço, assegurando que o sistema impeça duplicidades e exiba a mensagem de erro apropriada.",
			createdAt = "15/09/2025",
			sprint = 5,
			cards = {1599,1639, 2480})
	@Clean({"FormularioSolicitacaoServico:TestesWEBAutomatizados"})
	public void testValidacaoUnicidade() {
		LOGGER.trace("Cria o primeiro formulário");
		FormularioSolicitacaoServicoForm form = TestUtils.fromJson(FormularioSolicitacaoServicoForm.class, FILE_PATH + "create.json");

		create(view, form);

		LOGGER.trace("Tenta criar o segundo e espera que retorne erro");
		view.click(Botao.CANCELAR);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);

		view.click(Botao.SALVAR);
		view.assertDialogMessageContains(String.format("Já existe um formulário de solicitação para o serviço: %s", form.informacoesBasicas.nomeServico));
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Verifica se, ao editar um formulário inativo, os campos que devem permanecer desabilitados estão corretamente bloqueados na interface.",
			createdAt = "15/09/2025",
			sprint = 5,
			cards = {1449, 1468, 1594, 1474, 1448})
	@Clean({"FormularioSolicitacaoServico:TestesWEBAutomatizados"})
	public void testEdicaoInativa() {
		LOGGER.trace("Cria um formulário");
		FormularioSolicitacaoServicoForm form = TestUtils.fromJson(FormularioSolicitacaoServicoForm.class, FILE_PATH + "create.json");

		create(view, form);

		LOGGER.trace("Coloca o novo formulário em modo de edição e o preenche");
		putOnEditMode(view, form.toSearchForm());

		LOGGER.trace("Faz a checagem dos campos que deveriam estar desabilitados");
		Assert.assertTrue(view.isInputDisabled("nome-documento-input-0"));
		Assert.assertTrue(view.isInputDisabled("descricao-documento-textarea-0"));
	}
}