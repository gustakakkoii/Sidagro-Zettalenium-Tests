package br.ima.test.web.cases;

import br.ima.test.api.cases.FormularioSolicitacaoServicoAPITestCase;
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
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.Test;

import java.util.List;

public class SolicitacaoServicoWebTestCase extends IMAWebTestCase {
	private static final Logger LOGGER = LogManager.getLogger(SolicitacaoServicoWebTestCase.class);
	private final static String FILE_PATH = "solicitacaoservico/";
	private final static int PRAZO_INICIAL_APROVACAO = 60;

	@Builder(toBuilder = true)
	public static class SolicitacaoServicoForm {
		private InformacoesBasicasForm informacoesBasicas;
		private SolicitanteForm solicitante;
		private DocumentoSolicitacaoForm documentoSolicitacao;
		private String situacao;

		public static class InformacoesBasicasForm {
			private String nomeServico;
			private String estado;
			private String municipio;
			private Boolean aplicaAprovacao;
		}

		public static class SolicitanteForm {
			private String cpfSolicitante;
			private String nomeSolicitante;
			private String emailSolicitante;

		}

		public static class DocumentoSolicitacaoForm {
			private List<String> nomeDocumentoList;
			private String observacao;
		}

		public SolicitacaoServicoSearchForm toSearchForm() {
			return SolicitacaoServicoSearchForm.builder()
					.cpfSolicitante(this.solicitante.cpfSolicitante)
					.estado(this.informacoesBasicas.estado)
					.municipio(this.informacoesBasicas.municipio)
					.nomeServico(this.informacoesBasicas.nomeServico)
					.situacao(this.situacao)
					.build();
		}
	}

	@Builder
	public static class SolicitacaoServicoSearchForm {
		private String cpfSolicitante;
		private String estado;
		private String municipio;
		private String nomeServico;
		private String urgencia;
		private String situacao;
	}

	public static void create(final IMAFrontEnd view, final SolicitacaoServicoForm form) {
		LOGGER.trace("Criando uma nova solicitação de serviço");
		openMenu(view, Menu.SOLICITACAO_SERVICO);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);

		view.click(Botao.ADICIONAR);
		view.assertMessageContains("Solicitação de Serviço adicionada com sucesso!");

		LOGGER.trace("Confirma no BD se a alteração foi de fato persistida.");
		checkOnDatabase(form);
	}

	public static void fillForm(final IMAFrontEnd view, final SolicitacaoServicoForm form) {
		LOGGER.trace("Preenche os campos dos formulários de solicitação de serviço.");
		if (form != null) {
			if (form.informacoesBasicas != null) {
				view.fill("nome-servico-input", form.informacoesBasicas.nomeServico);
				view.fill("estado-select", form.informacoesBasicas.estado);
				view.fill("municipio-input", form.informacoesBasicas.municipio);
			}

			if (form.solicitante != null) {
				view.fill("cpf-input", form.solicitante.cpfSolicitante);

				if (form.documentoSolicitacao != null) {
					for (int i = 0; i < form.documentoSolicitacao.nomeDocumentoList.size(); i++) {
						view.fill("arquivo-input-" + i, TestUtils.getMultiPartFile(form.documentoSolicitacao.nomeDocumentoList.get(i)).getAbsoluteFile());
					}
					view.fill("observacao-textarea", form.documentoSolicitacao.observacao);
				}
				view.fill("nome-solicitante-input", form.solicitante.nomeSolicitante);
				view.fill("email-input", form.solicitante.emailSolicitante);
			}
		}
	}

	public static void find(final IMAFrontEnd view, final SolicitacaoServicoSearchForm searchForm) {
		LOGGER.trace("Buscando uma nova solicitação");
		openMenu(view, Menu.SOLICITACAO_SERVICO);

		view.click(Botao.FILTRAR);

		view.fill("search-input", searchForm.cpfSolicitante);
		view.fill("estado-input", searchForm.estado);
		view.fill("municipio-input", searchForm.municipio);
		view.fill("servico-input", searchForm.nomeServico);

		view.click("pesquisar-button");

		view.assertElementTextContains("titulo-text", searchForm.nomeServico);
	}

	public static void putOnViewMode(final IMAFrontEnd view, final SolicitacaoServicoSearchForm searchForm) {
		LOGGER.trace("Faz a busca por uma solicitação de serviço e caso encontre clica no botão para editar");
		find(view, searchForm);

		view.click("visualizar-button");
	}

	public static void evaluate(final IMAFrontEnd view, final String value, final String parecer) {
		LOGGER.trace("Preenche a modal de avaliação e verfica a mensagem exibida pelo sistema");
		view.click(Botao.AVALIAR);
		view.fill("avaliacao-select", value);
		if (parecer != null) {
			view.fill("parecer-textarea", parecer);
		}
		view.click(Botao.SALVAR);
		view.assertDialogMessageContains("Avaliação salva com sucesso");
	}

	private static void checkOnDatabase(SolicitacaoServicoForm form) {
		ZettaAssertions.assertResultInDBMS(
				new SQL("solicitacaoservico-check.sql").addParam("cpfSolicitante", form.solicitante.cpfSolicitante),
				form.situacao.toUpperCase(),
				form.informacoesBasicas.municipio,
				form.informacoesBasicas.aplicaAprovacao,
				PRAZO_INICIAL_APROVACAO,
				form.solicitante.nomeSolicitante,
				form.solicitante.emailSolicitante,
				form.documentoSolicitacao.observacao
		);
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Testa o fluxo completo de avaliação de uma solicitação de serviço, incluindo análise inicial, pedido de correções, edição e aprovação final.",
			createdAt = "22/09/2025",
			sprint = 5,
			cards = {1523, 1535, 1600, 1601, 1611, 1615, 1624, 1627, 1642, 1643, 1645, 1672, 1679, 1681, 1683, 1701, 1702, 1736, 1763, 1790, 1650, 1675, 1651, 1613, 1810, 2013, 1979, 1992})
	@Clean({"FormularioSolicitacaoServico:TestesWEB"})
	public void testAvaliacaoCompleto() {
		LOGGER.trace("Cria um novo formulário através da API.");
		FormularioSolicitacaoServicoAPITestCase.novo(TestUtils.jsonFromFile(FormularioSolicitacaoServicoAPITestCase.FILE_PATH + "create-web.json"));

		LOGGER.trace("Cria uma solicitação");
		SolicitacaoServicoForm form = TestUtils.fromJson(SolicitacaoServicoForm.class, FILE_PATH + "create.json");

		create(view, form);

		LOGGER.trace("Coloca a nova solicitação em modo de edição e preenche o formulário.");
		putOnViewMode(view, form.toSearchForm());

		LOGGER.trace("Confirma a análise inicial");
		evaluate(view, "Confirmar análise Inicial", null);

		LOGGER.trace("Solicita correções");
		evaluate(view, "Solicitar Correções", "Alterar documento");

		LOGGER.trace("Edita a solicitação");
		view.click(Botao.EDITAR);
		view.fill("observacao-textarea", "Por favor funcione");
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Solicitação de Serviço atualizada com sucesso");

		LOGGER.trace("Aprova a solicitação");
		evaluate(view, "Aprovar", null);
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Verifica se o sistema impede a criação de uma solicitação de serviço quando há documentos inválidos ou ausentes.",
			createdAt = "25/09/2025",
			sprint = 5,
			cards = {1537, 1643})
	@Clean({"FormularioSolicitacaoServico:TestesWEB"})
	public void testValidacaoDocumentos() {
		LOGGER.trace("Cria um novo formulário");
		FormularioSolicitacaoServicoAPITestCase.novo(TestUtils.jsonFromFile(FormularioSolicitacaoServicoAPITestCase.FILE_PATH + "create-web.json"));

		LOGGER.trace("Tenta criar uma solicitação com número de documentos inválido e espera mensagem de erro");
		SolicitacaoServicoForm form = TestUtils.fromJson(SolicitacaoServicoForm.class, FILE_PATH + "create.json");
		form.documentoSolicitacao = null;

		openMenu(view, Menu.SOLICITACAO_SERVICO);
		view.click(Botao.ADICIONAR_NOVO);
		fillForm(view, form);

		view.click(Botao.ADICIONAR);
		view.assertDialogMessageContains("Erro ao enviar um ou mais anexos");
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida se o sistema identifica CPF inválido no cadastro de solicitação de serviço e permite o envio após correção.",
			createdAt = "25/09/2025",
			sprint = 5)
	@Clean({"FormularioSolicitacaoServico:TestesWEB"})
	public void testValidacaoCpf() {
		LOGGER.trace("Cria um novo formulário através da API.");
		FormularioSolicitacaoServicoAPITestCase.novo(TestUtils.jsonFromFile(FormularioSolicitacaoServicoAPITestCase.FILE_PATH + "create-web.json"));

		LOGGER.trace("Preenche o formulário com o cpf inválido e verifica se o sistema exibe a mensagem de erro");
		SolicitacaoServicoForm form = TestUtils.fromJson(SolicitacaoServicoForm.class, FILE_PATH + "create.json");
		form.solicitante.cpfSolicitante = "12133121301";
		openMenu(view, Menu.SOLICITACAO_SERVICO);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);

		ZettaAssertions.assertContainsOrER(view.getText("info-error"), "O campo não corresponde a um CPF válido");

		LOGGER.trace("Ajusta o cpf e finaliza o cadastro");
		view.fill("cpf-input", TestUtils.gerarCpfValido());
		view.fill("nome-solicitante-input", form.solicitante.nomeSolicitante);
		view.click(Botao.ADICIONAR);
		view.assertMessageContains("Solicitação de Serviço adicionada com sucesso");
	}
}