package br.ima.test.web.cases;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONObject;
import org.testng.annotations.Test;

import br.ima.test.api.cases.AnaliseAPITestCase;
import br.ima.test.web.Botao;
import br.ima.test.web.IMAFrontEnd;
import br.ima.test.web.IMAWebTestCase;
import br.ima.test.web.Menu;
import br.zettalenium.test.core.TestUtils;
import br.zettalenium.test.core.db.Clean;
import br.zettalenium.test.core.documentation.ZettaTest;

public class AprovacaoExploracaoPecuariaWebTestCase extends IMAWebTestCase {
	private static final Logger LOGGER = LogManager.getLogger(AprovacaoExploracaoPecuariaWebTestCase.class);
	private final static String FILE_PATH = "aprovacaoexploracaopecuaria/";

	public static class AprovacaoExploracaoPecuariaSearchForm {
		private String nomeEstabelecimento;
		private String estado;
		private String municipio;
		private String grupoEspecie;
		private String nomeEspecie;
	}

	public static void find(final IMAFrontEnd view, AprovacaoExploracaoPecuariaSearchForm searchForm) {
		LOGGER.trace("Buscando uma aprovação");
		openMenu(view, Menu.APROVACAO_EXPLORACAO_PECUARIA);

		view.click(Botao.FILTRAR);

		view.fill("search-input", searchForm.nomeEstabelecimento);
		view.fill("estado-select", searchForm.estado);
		view.fill("municipio-input", searchForm.municipio);
		view.fill("grupo-especie-select", searchForm.grupoEspecie);
		view.fill("especie-select", searchForm.nomeEspecie);

		view.click("pesquisar-button");

		view.assertElementTextContains("titulo-text", searchForm.nomeEstabelecimento);
	}

	public static void putOnViewMode(final IMAFrontEnd view, AprovacaoExploracaoPecuariaSearchForm searchForm) {
		LOGGER.trace("Faz a busca pela análise");
		find(view, searchForm);
		view.click("visualizar-button0");
	}

	public static void putOnEditMode(final IMAFrontEnd view, AprovacaoExploracaoPecuariaSearchForm searchForm) {
		LOGGER.trace("Faz a solicitação de correções para habilitar a edição da análise");
		EvaluateForm form = TestUtils.fromJson(EvaluateForm.class, FILE_PATH + "fix-form.json");
		putOnViewMode(view, searchForm);

		fillEvaluateForm(view, form);

		view.assertDialogMessageContains("Avaliação salva com sucesso");

		putOnViewMode(view, searchForm);
		view.click(Botao.EDITAR);
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Executa o fluxo de aprovação de uma análise de exploração pecuária, desde a criação e visualização até a validação da mensagem de sucesso.",
			createdAt = "08/09/2025",
			sprint = 3,
			cards = {2478})
	@Clean({"ExploracaoPecuaria:ANF002",
			"Especie:ANF002",
			"Analise:Testesweb"})
	public void testFluxoAprovacao() {
		LOGGER.trace("Pega os dados do fumulário de busca de análise");
		AprovacaoExploracaoPecuariaSearchForm searchForm = TestUtils.fromJson(AprovacaoExploracaoPecuariaSearchForm.class, FILE_PATH + "search-form.json");
		EvaluateForm approveForm = TestUtils.fromJson(EvaluateForm.class, FILE_PATH + "approve-form.json");

		JSONObject analiseExploracao = TestUtils.jsonFromFile(AnaliseAPITestCase.FILE_PATH + "create-exploracao-web.json");
		AnaliseAPITestCase.novaAnaliseExploracaoComEspecie(analiseExploracao);

		LOGGER.trace("Abre a visualização");
		putOnViewMode(view, searchForm);

		LOGGER.trace("Aprova a análise");
		fillEvaluateForm(view, approveForm);

		view.assertDialogMessageContains("Avaliação salva com sucesso");
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Executa o fluxo de reprovação de uma análise de exploração pecuária, realizando a avaliação e confirmando a mensagem de sucesso no processo.",
			createdAt = "09/09/2025",
			sprint = 3)
	@Clean({"ExploracaoPecuaria:ANF002",
			"Especie:ANF002",
			"Analise:Testesweb"})
	public void testFluxoReprovacao() {
		LOGGER.trace("Pega os dados do fumulário de busca de análise");
		AprovacaoExploracaoPecuariaSearchForm searchForm = TestUtils.fromJson(AprovacaoExploracaoPecuariaSearchForm.class, FILE_PATH + "search-form.json");
		EvaluateForm reproveForm = TestUtils.fromJson(EvaluateForm.class, FILE_PATH + "reprove-form.json");

		JSONObject analiseExploracao = TestUtils.jsonFromFile(AnaliseAPITestCase.FILE_PATH + "create-exploracao-web.json");
		AnaliseAPITestCase.novaAnaliseExploracaoComEspecie(analiseExploracao);

		LOGGER.trace("Abre a visualização");
		putOnViewMode(view, searchForm);

		LOGGER.trace("Reprova a análise");
		fillEvaluateForm(view, reproveForm);

		view.assertDialogMessageContains("Avaliação salva com sucesso");
	}


	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Executa o fluxo de edição de uma análise de exploração pecuária, atualizando informações, salvando alterações e finalizando com a aprovação do registro.",
			createdAt = "27/08/2025",
			sprint = 3)
	@Clean({"ExploracaoPecuaria:ANF002",
			"Especie:ANF002",
			"Analise:Testesweb"})
	public void testFluxoEdicao() {
		LOGGER.trace("Pega os dados do fumulário de busca de análise");
		AprovacaoExploracaoPecuariaSearchForm searchForm = TestUtils.fromJson(AprovacaoExploracaoPecuariaSearchForm.class, FILE_PATH + "search-form.json");
		EvaluateForm fixForm = TestUtils.fromJson(EvaluateForm.class, FILE_PATH + "fix-form.json");

		JSONObject analiseExploracao = TestUtils.jsonFromFile(AnaliseAPITestCase.FILE_PATH + "create-exploracao-web.json");
		AnaliseAPITestCase.novaAnaliseExploracaoComEspecie(analiseExploracao);

		LOGGER.trace("Abre a visualização");
		putOnEditMode(view, searchForm);

		LOGGER.trace("Faz a edição do campo nome e salva a análise");
		view.fill("observacao-textarea", "Testes Web Automatizados");
		view.click("edit-toggle-button");
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Solicitação Pendente da Exploração Pecuária atualizada com sucesso");

		LOGGER.trace("Aprova a análise");
		putOnViewMode(view, searchForm);
		fillEvaluateForm(view, fixForm);

		view.assertDialogMessageContains("Avaliação salva com sucesso");
	}
}