package br.ima.test.web.cases;

import br.ima.test.api.cases.PessoaFisicaAPITestCase;
import br.ima.test.db.Consultas;
import br.zettalenium.test.core.db.SQL;
import br.zettalenium.test.core.web.ZettaAssertions;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.Assertions;
import org.testng.annotations.Test;

import br.ima.test.web.Botao;
import br.ima.test.web.IMAFrontEnd;
import br.ima.test.web.IMAWebTestCase;
import br.ima.test.web.Menu;
import br.zettalenium.test.core.TestUtils;
import br.zettalenium.test.core.db.Clean;
import br.zettalenium.test.core.documentation.ZettaTest;
import lombok.Builder;

import java.util.List;

public class EstabelecimentoAgropecuarioWebTestCase extends IMAWebTestCase {
	private static final Logger LOGGER = LogManager.getLogger(EstabelecimentoAgropecuarioWebTestCase.class);
	protected static final String FILE_PATH = "estabelecimentoagropecuario/";

	@Builder(toBuilder = true)
	public static class EstabelecimentoAgropecuarioNovoForm {
		private InformacoesBasicasForm informacoesBasicasForm;
		private List<ProprietarioForm> proprietarioFormList;
		private InformacoesEnderecoForm enderecoForm;
		private InformacoesComplementaresForm informacoesComplementaresForm;
		private List<AnexoForm> anexoFormList;
		private String codIbge;
		private String status;

		public EstabelecimentoAgropecuarioNovoSearchForm toSearchForm() {
			return EstabelecimentoAgropecuarioNovoSearchForm.builder()
					.nomeEstabelecimento(String.format("%s %s", this.informacoesBasicasForm.tipoEstabelecimento, this.informacoesBasicasForm.nomeEstabelecimento))
					.proprietarioForm(this.proprietarioFormList.get(0))
					.zona(enderecoForm.getZona())
					.municipio(enderecoForm.getMunicipio())
					.status(this.status)
					.build();
		}
	}

	@Builder
	public static class InformacoesBasicasForm {
		private String tipoEstabelecimento;
		private String nomeEstabelecimento;
		private Boolean cadastroProvisorio;
	}

	@Builder
	public static class InformacoesComplementaresForm {
		private String numeroCar;
		private String confrontante;
		private String viasAcesso;
		private String unidadeMedidaAreas;
		private Double areaTotal;
		private Double areaProdutiva;
		private String observacoes;
	}

	@Builder
	public static class EstabelecimentoAgropecuarioNovoSearchForm {
		private String nomeEstabelecimento;
		private ProprietarioForm proprietarioForm;
		private String zona;
		private String municipio;
		private String status;
	}

	private static String gerarCodigoIma(String codIbge, Long id) {
		return codIbge + String.format("%04d", id);
	}

	public static void create(final IMAFrontEnd view, final EstabelecimentoAgropecuarioNovoForm form) {
		LOGGER.trace("Criando um novo estabelecimento agropecuário.");
		openMenu(view, Menu.ESTABELECIMENTO_AGROPECUARIO);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);

		view.click(Botao.SALVAR);
		view.assertMessageContains("Estabelecimento Agropecuário adicionado com sucesso");

		LOGGER.trace("Confirma no BD se a alteração foi de fato persistida.");
		checkOnDataBase(form);
	}

	public static void find(final IMAFrontEnd view, final EstabelecimentoAgropecuarioNovoSearchForm form) {
		LOGGER.trace("Buscando um novo estabelecimento.");
		openMenu(view, Menu.ESTABELECIMENTO_AGROPECUARIO);
		view.click(Botao.FILTRAR);

		LOGGER.trace("Preenchendo modal de busca de proprietários.");
		view.fill("search-input", form.nomeEstabelecimento);
		view.click("proprietario-button");
		view.fill("tipo-pessoa-select",form.proprietarioForm.getTipoProprietario());
		view.fill("modal-search-input", form.proprietarioForm.getNomeProprietario());
		view.click("modal-search-icon");
		view.selectOnModalTable(Pair.of("Nome", form.proprietarioForm.getNomeProprietario()));
		view.click(Botao.CONFIRMAR);

		LOGGER.trace("Preenchendo o restante dos campos de busca.");
		view.fill("zona-select", form.zona);
		view.fill("municipio-input", form.municipio);
		view.fill("situacao-select", form.status);

		view.click("pesquisar-button");

		view.assertListSizeOnResultTable(1);

		view.assertResultsOnResultTable(
				Pair.of("Proprietários", String.format("%s - %s", TestUtils.formatCpfWithMask(form.proprietarioForm.getDocumentoProprietario()), form.proprietarioForm.getNomeProprietario())),
				Pair.of("Zona", form.zona),
				Pair.of("Situação", form.status)
		);
	}

	public static void putOnEditMode(final IMAFrontEnd view, final EstabelecimentoAgropecuarioNovoSearchForm searchForm) {
		LOGGER.trace("Editando um novo estabelecimento.");
		find(view, searchForm);

		view.selectOnResultTable(
				Pair.of("Proprietários", String.format("%s - %s", TestUtils.formatCpfWithMask(searchForm.proprietarioForm.getDocumentoProprietario()),searchForm.proprietarioForm.getNomeProprietario())),
				Pair.of("Zona", searchForm.zona),
				Pair.of("Situação", searchForm.status)
		);

		view.assertFieldValue("proprietario-nome-btn-0", searchForm.proprietarioForm.getNomeProprietario());
	}

	public static void fillForm(final IMAFrontEnd view, final EstabelecimentoAgropecuarioNovoForm form) {
		if (form.proprietarioFormList != null) {
			for (int i = 0; i < form.proprietarioFormList.size(); i++) {
				fillModalByNome(view, String.format("proprietario-nome-btn-%d", i), form.proprietarioFormList.get(i));
			}
		}

		if (form.informacoesBasicasForm != null) {
			view.fill("tipo-estabelecimento-select", form.informacoesBasicasForm.tipoEstabelecimento);
			view.fill("nome-estabelecimento-input", form.informacoesBasicasForm.nomeEstabelecimento);
			view.fill("cadastro-eh-provisorio-radio", TestUtils.toSimNao(form.informacoesBasicasForm.cadastroProvisorio));
		}

		fillEnderecoForm(view, form.enderecoForm);

		if (form.informacoesComplementaresForm != null) {
			view.fill("unidade-medida-select", form.informacoesComplementaresForm.unidadeMedidaAreas);
			view.fill("area-total-input", form.informacoesComplementaresForm.areaTotal);
			view.fill("area-produtiva-input", form.informacoesComplementaresForm.areaProdutiva);
			if (form.enderecoForm != null && "Rural".equals(form.enderecoForm.getZona())) {
				view.fill("numero-car-input", form.informacoesComplementaresForm.numeroCar);
				view.fill("confrontantes-textarea", form.informacoesComplementaresForm.confrontante);
				view.fill("viasAcesso-textarea", form.informacoesComplementaresForm.viasAcesso);
			}
		}

		fillAnexoForm(view, form.anexoFormList);
	}

	public static void checkOnDataBase(EstabelecimentoAgropecuarioNovoForm form) {
		Long idEstabelecimento = Consultas.obterIdEstabelecimentoAgropecuarioPeloCampoNome(
				String.format("%s %s", form.informacoesBasicasForm.tipoEstabelecimento, form.informacoesBasicasForm.nomeEstabelecimento)
		);

		ZettaAssertions.assertResultInDBMS(
				new SQL("estabelecimento-check.sql").addParam("id", idEstabelecimento),
				String.format("%s %s", form.informacoesBasicasForm.tipoEstabelecimento, form.informacoesBasicasForm.nomeEstabelecimento),
				gerarCodigoIma(form.codIbge, idEstabelecimento),
				form.status.toUpperCase(),
				form.informacoesBasicasForm.tipoEstabelecimento.toUpperCase(),
				form.informacoesBasicasForm.cadastroProvisorio,
				form.informacoesComplementaresForm.unidadeMedidaAreas.toUpperCase(),
				TestUtils.adaptToFloatMask(form.informacoesComplementaresForm.areaTotal),
				TestUtils.adaptToFloatMask(form.informacoesComplementaresForm.areaProdutiva),
				form.informacoesComplementaresForm.numeroCar,
				form.informacoesComplementaresForm.confrontante,
				form.informacoesComplementaresForm.viasAcesso
		);
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Verifica o fluxo completo de criação, busca e edição de um estabelecimento agropecuário, garantindo que a atualização dos dados seja concluída com sucesso.",
			createdAt = "18/11/2025",
			sprint = 8,
			cards = {2476, 2485, 2575, 2597,  2687, 2739, 2740, 2741, 2772, 2775, 2776, 2777, 2778, 2786, 2790,  2791, 2792, 2804, 2818, 3012, 3013})
	@Clean({"EstabelecimentoAgropecuario:Casa Boa Vista",
			"PessoaFisica:09668406079"})
	public void testFluxoSimples() {
		LOGGER.trace("Salva uma nova pessoa física.");
		PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Criando novo estabelecimento agropecuário.");
		EstabelecimentoAgropecuarioNovoForm createForm = TestUtils.fromJson(EstabelecimentoAgropecuarioNovoForm.class, FILE_PATH + "create.json");

		LOGGER.trace("Submetendo estabelecimento: {}.", createForm.informacoesBasicasForm.nomeEstabelecimento);
		create(view, createForm);

		LOGGER.trace("Coloca o novo estabelecimento em modo de edição.");
		putOnEditMode(view, createForm.toSearchForm());

		LOGGER.trace("Edita os campos de endereço.");
		view.fill("unidade-medida-select", "Metros Quadrados");
		view.fill("area-total-input", 10);
		view.fill("area-produtiva-input", 5);

		LOGGER.trace("Finaliza a edição e verifica a mensagem.");
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Estabelecimento Agropecuário atualizado com sucesso");
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Verifica a regra em que os campos complementares devem estar disponíveis apenas se a zona do endereço for Rural.",
			createdAt = "18/11/2025",
			sprint = 8,
			cards = {2791})
	@Clean({"EstabelecimentoAgropecuario:Casa Boa Vista",
			"PessoaFisica:09668406079"})
	public void testInformacoesComplementares() {
		LOGGER.trace("Salva uma nova pessoa física pelo back-end.");
		PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Preenche os campos de estabelecimento com zona 'Urbana'.");
		EstabelecimentoAgropecuarioNovoForm createForm = TestUtils.fromJson(EstabelecimentoAgropecuarioNovoForm.class, FILE_PATH + "create.json");
		openMenu(view, Menu.ESTABELECIMENTO_AGROPECUARIO);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, createForm);

		LOGGER.trace("Verifica se os campos de informações complementares estão ocultos.");
		Assertions.assertFalse(view.existsById("numero-car-input"));
		Assertions.assertFalse(view.existsById("confrontantes-textarea"));
		Assertions.assertFalse(view.existsById("viasAcesso-textarea"));

		LOGGER.trace("Altera a zona e espera que os campos estejam visíveis.");
		view.fill("endereco-zona-select", "Rural");
		Assertions.assertTrue(view.existsById("numero-car-input"));
		Assertions.assertTrue(view.existsById("confrontantes-textarea"));
		Assertions.assertTrue(view.existsById("viasAcesso-textarea"));
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Verifica a a validação em que a Área total deve ser maior ou igual a Área de Produção.",
			createdAt = "18/11/2025",
			sprint = 8,
			cards = {2773, 2785})
	@Clean({"EstabelecimentoAgropecuario:Casa Boa Vista",
			"PessoaFisica:09668406079"})
	public void testChecagemArea() {
		LOGGER.trace("Salva uma nova pessoa física pelo back-end.");
		PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile("pessoafisica/create.json"));

		LOGGER.trace("Preenche os campos de estabelecimento com a área total menor do que a área de produção.");
		EstabelecimentoAgropecuarioNovoForm createForm = TestUtils.fromJson(EstabelecimentoAgropecuarioNovoForm.class, FILE_PATH + "create.json");
		createForm.informacoesComplementaresForm.areaTotal = 10.0;
		createForm.informacoesComplementaresForm.areaProdutiva = 20.0;
		openMenu(view, Menu.ESTABELECIMENTO_AGROPECUARIO);
		view.click(Botao.ADICIONAR_NOVO);
		fillForm(view, createForm);

		LOGGER.trace("Tenta finalizar o cadastro e espera mensagem de erro.");
		view.click(Botao.SALVAR);
		view.assertElementTextContains("info-error", "A área produtiva não pode ser maior que a área total");
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Verifica a regra em que o Estabelecimento deve conter no mínimo um produtor.",
			createdAt = "18/11/2025",
			sprint = 8)
	@Clean({"EstabelecimentoAgropecuario:Casa Boa Vista",
			"PessoaFisica:09668406079"})
	public void testProdutor() {
		LOGGER.trace("Salva uma nova pessoa física pelo back-end.");
		PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile("pessoafisica/create.json"));

		LOGGER.trace("Preenche o formulário de estabelecimento sem adicionar o produtor.");
		EstabelecimentoAgropecuarioNovoForm createForm = TestUtils.fromJson(EstabelecimentoAgropecuarioNovoForm.class, FILE_PATH + "create.json");
		createForm.proprietarioFormList.remove(0);
		openMenu(view, Menu.ESTABELECIMENTO_AGROPECUARIO);
		view.click(Botao.ADICIONAR_NOVO);
		fillForm(view, createForm);

		LOGGER.trace("Tenta finalizar o cadastro e espera mensagem de erro.");
		view.click(Botao.SALVAR);
		view.assertRequiredField("proprietario-nome-btn-0");
		view.assertDialogMessageContains("Por favor, verifique os campos do formulário");

		LOGGER.trace("Preenche os campos de produtor e finaliza o cadastro.");
		createForm = TestUtils.fromJson(EstabelecimentoAgropecuarioNovoForm.class, FILE_PATH + "create.json");
		create(view, createForm);
	}
}