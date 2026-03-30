package br.ima.test.web.cases;

import br.ima.test.api.cases.*;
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
import org.json.JSONObject;
import org.testng.annotations.Test;

import java.util.Date;
import java.util.List;

public class ProfissionalAreaVegetalWebTestCase extends IMAWebTestCase {
	private static final Logger LOGGER = LogManager.getLogger(ProfissionalAreaVegetalWebTestCase.class);
	private static final String FILE_PATH = "profissionalareavegetal/";

	public static class ProfissionalAreaVegetalForm {
		private ProprietarioForm pessoaFisicaForm;
		private InformacoesProfissionaisForm informacoesProfissionaisForm;
		private EmissaoCFOForm emissaoCFOForm;
		private EmissaoPTVForm emissaoPTVForm;
		private List<AnexoForm> anexoFormList;
		private String status;

		public static class InformacoesProfissionaisForm {
			private String formacaoProfissional;
			private String crea;
			private String coordenadoriaRegional;
		}

		public static class EmissaoCFOForm {
			private Boolean habilitadoEmissaoCFO;
			private Boolean extencaoHabilitacao;
			private List<HabilitacaoPragas> habilitacaoPragasList;
		}

		public static class HabilitacaoPragas {
			private String nomePraga;
			private String nomeCientificoPraga;
			private Date dataCursoHabilitacao;
		}

		public static class EmissaoPTVForm {
			private Boolean habilitadoEmissaoPTV;
			private Boolean extencaoHabilitacao;
			private List<String> nomeEstabelecimentoList;
		}

		public ProfissionalAreaVegetalSearchForm toSearchForm() {
			return ProfissionalAreaVegetalSearchForm.builder()
					.pessoaFisicaForm(this.pessoaFisicaForm)
					.formacaoProfissional(this.informacoesProfissionaisForm.formacaoProfissional)
					.crea(this.informacoesProfissionaisForm.crea)
					.status(this.status)
					.build();
		}
	}

	@Builder(toBuilder = true)
	public static class ProfissionalAreaVegetalSearchForm {
		private ProprietarioForm pessoaFisicaForm;
		private String formacaoProfissional;
		private String crea;
		private String numeroHabilitacao;
		private String status;
	}

	public static void create(final IMAFrontEnd view, final ProfissionalAreaVegetalForm form) {
		LOGGER.trace("Criando um novo Profissional de Área Vegetal.");
		openMenu(view, Menu.PROFISSIONAL_AREA_VEGETAL);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);

		view.click(Botao.ADICIONAR);
		view.assertMessageContains("Profissional da Área Vegetal adicionado com sucesso");

		LOGGER.trace("Verifica se os dados foram persistidos corretamente no banco de dados.");
		checkOnDatabase(form);
	}

	public static void fillForm(final IMAFrontEnd view, final ProfissionalAreaVegetalForm form) {
		fillModalByNome(view, "nome-pessoa-fisica-button-0", form.pessoaFisicaForm);

		if (form.informacoesProfissionaisForm != null) {
			view.fill("formacao-profissional-select", form.informacoesProfissionaisForm.formacaoProfissional);
			view.fill("crea-input", form.informacoesProfissionaisForm.crea);
			view.click("nome-coordenadoria-regional-button-0");
			fillModalForm(view, "NOME", form.informacoesProfissionaisForm.coordenadoriaRegional);
		}

		if (form.emissaoCFOForm != null) {
			view.fill("emissao-cfo-cfoc-radio", TestUtils.toSimNao(form.emissaoCFOForm.habilitadoEmissaoCFO));
			view.fill("extensao-habilitaco-radio", TestUtils.toSimNao(form.emissaoCFOForm.extencaoHabilitacao));

			for (int i = 0; i < form.emissaoCFOForm.habilitacaoPragasList.size(); i++) {
				view.click("adicionar-praga-button");
				view.click(String.format("praga-nome-btn-%d", i));
				fillModalForm(view, "NOME POPULAR", form.emissaoCFOForm.habilitacaoPragasList.get(i).nomePraga);
				view.fill(String.format("data-curso-input-%d", i), TestUtils.formatarDataBr(form.emissaoCFOForm.habilitacaoPragasList.get(i).dataCursoHabilitacao));
			}
		}

		if (form.emissaoPTVForm != null) {
			view.fill("emissao-ptv-radio", TestUtils.toSimNao(form.emissaoPTVForm.habilitadoEmissaoPTV));
			view.fill("extensao-habilitaco-radio", TestUtils.toSimNao(form.emissaoPTVForm.extencaoHabilitacao));

			for (int i = 0; i < form.emissaoPTVForm.nomeEstabelecimentoList.size(); i++) {
				view.click("adicionar-est-button");
				view.click(String.format("estabelecimento-nome-btn-%d", i));
				fillModalForm(view, "NOME", form.emissaoPTVForm.nomeEstabelecimentoList.get(i));
			}
		}

		fillAnexoForm(view, form.anexoFormList);
	}

	public static void find(final IMAFrontEnd view, final ProfissionalAreaVegetalSearchForm form) {
		LOGGER.trace("Buscando um novo Profissional de Área Vegetal.");
		openMenu(view, Menu.PROFISSIONAL_AREA_VEGETAL);

		view.click("filter-button");
		view.fill("search-input", form.pessoaFisicaForm.getNomeProprietario());
		view.fill("formacao-profissional-select", form.formacaoProfissional);
		view.fill("crea-input", form.crea);
		view.fill("situacao-select", form.status);
		view.click("pesquisar-button");

		view.assertListSizeOnResultTable(1);

		view.assertResultsOnResultTable(
				Pair.of("Nome", form.pessoaFisicaForm.getNomeProprietario()),
				Pair.of("CPF", form.pessoaFisicaForm.getDocumentoProprietario()),
				Pair.of("Formação Profissional", form.formacaoProfissional),
				Pair.of("Situação", form.status)
		);
	}


	public static void putOnEditMode(final IMAFrontEnd view, final ProfissionalAreaVegetalSearchForm form) {
		LOGGER.trace("Entrando na tela de edição.");
		find(view, form);
		view.selectOnResultTable(
				Pair.of("Nome", form.pessoaFisicaForm.getNomeProprietario()),
				Pair.of("CPF", form.pessoaFisicaForm.getDocumentoProprietario()),
				Pair.of("Formação Profissional", form.formacaoProfissional),
				Pair.of("Situação", form.status)
		);
	}

	private static void checkOnDatabase(ProfissionalAreaVegetalForm form) {
		if (form.pessoaFisicaForm != null && form.informacoesProfissionaisForm != null) {
			ZettaAssertions.assertResultInDBMS(new SQL("profissionalareavegetalbase-check.sql").addParam("cpf", form.pessoaFisicaForm.getDocumentoProprietario()),
					form.informacoesProfissionaisForm.crea,
					form.informacoesProfissionaisForm.formacaoProfissional,
					form.pessoaFisicaForm.getNomeProprietario(),
					form.status.toUpperCase()
			);
		}
		if (form.pessoaFisicaForm != null && form.emissaoCFOForm != null) {
			ZettaAssertions.assertResultInDBMS(new SQL("profissionalareavegetalcfo-check.sql").addParam("cpf", form.pessoaFisicaForm.getDocumentoProprietario()),
					form.emissaoCFOForm.habilitadoEmissaoCFO,
					form.emissaoCFOForm.extencaoHabilitacao
			);
		}
		if (form.pessoaFisicaForm != null && form.emissaoPTVForm != null) {
			ZettaAssertions.assertResultInDBMS(new SQL("profissionalareavegetalptv-check.sql").addParam("cpf", form.pessoaFisicaForm.getDocumentoProprietario()),
					form.emissaoPTVForm.habilitadoEmissaoPTV,
					form.emissaoPTVForm.extencaoHabilitacao
			);
		}
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida o fluxo básico de criação, consulta e edição de um Profissional da Área Vegetal com habilitação do tipo CFO.",
			sprint = 13,
			createdAt = "10/03/2026")
	@Clean({"ProfissionalAreaVegetal:85215246840",
			"UnidadeAdministrativa:Coordenadoria Regional Itaguara",
			"PessoaFisica:85215246840",
			"Praga:EmpoascaKraemeri"})
	public void testFluxoSimplesCFO() {
		LOGGER.trace("Salva uma nova Pessoa Física.");
		PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva uma nova Unidade Administrativa para ser vinculada ao Profissional.");
		UnidadeAdministrativaAPITestCase.novo(TestUtils.jsonFromFile(UnidadeAdministrativaAPITestCase.FILE_PATH + "create-coordenadoria.json"));

		LOGGER.trace("Salva uma nova Praga que será vinculada ao Profissional de Área Vegetal.");
		PragaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "praga.json"));

		LOGGER.trace("Carregando payload para cadastro de um novo Profissional de Área Vegetal.");
		ProfissionalAreaVegetalForm createForm = TestUtils.fromJson(ProfissionalAreaVegetalForm.class, FILE_PATH + "create-cfo.json");

		LOGGER.trace("Submetendo Profissional: {}", createForm.pessoaFisicaForm.getNomeProprietario());
		create(view, createForm);

		LOGGER.trace("Coloca o Profissional recém criado em modo de edição.");
		putOnEditMode(view, createForm.toSearchForm());

		LOGGER.trace("Faz a edição e verifica se foi salvo corretamente.");
		view.fill("formacao-profissional-select", "Engenheiro Florestal");
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Profissional atualizado com sucesso");
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida o fluxo básico de criação, consulta e edição de um Profissional da Área Vegetal com habilitação do tipo PTV.",
			sprint = 13,
			createdAt = "11/03/2026")
	@Clean({"ProfissionalAreaVegetal:85215246840",
			"ProfissionalServicoOficial:85215246840",
			"UnidadeAdministrativa:Coordenadoria Regional Itaguara",
			"EstabelecimentoAgropecuario:Casa Boa Esperança",
			"PessoaFisica:85215246840"})
	public void testFluxoSimplesPTV() {
		LOGGER.trace("Salva uma nova Pessoa Física.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva uma nova Unidade Administrativa para ser vinculada ao Profissional.");
		JSONObject unidadeAdministrativaCreate = UnidadeAdministrativaAPITestCase.novo(TestUtils.jsonFromFile(UnidadeAdministrativaAPITestCase.FILE_PATH + "create-coordenadoria.json"));

		LOGGER.trace("Cadastra a Pessoa Física como Profissional de Serviço Oficial.");
		ProfissionalServicoOficialAPITestCase.novo(TestUtils.jsonFromFile(ProfissionalServicoOficialAPITestCase.FILE_PATH + "/create.json"),
				Pair.of("pessoaFisica.id", pessoaFisicaCreate.getInt("id")),
				Pair.of("unidadeAdministrativa.id", unidadeAdministrativaCreate.getInt("id"))
		);

		LOGGER.trace("Salva um novo Estabelecimento Agropecuário que será vinculado ao Profissional de Área Vegetal.");
		EstabelecimentoAgropecuarioAPITestCase.novo(TestUtils.jsonFromFile(EstabelecimentoAgropecuarioAPITestCase.FILE_PATH + "create.json"),
				Pair.of("pessoaList[0]", pessoaFisicaCreate)
		);

		LOGGER.trace("Carregando payload para cadastro de um novo Profissional de Área Vegetal.");
		ProfissionalAreaVegetalForm createForm = TestUtils.fromJson(ProfissionalAreaVegetalForm.class, FILE_PATH + "create-ptv.json");

		LOGGER.trace("Submetendo Profissional: {}", createForm.pessoaFisicaForm.getNomeProprietario());
		create(view, createForm);

		LOGGER.trace("Coloca o Profissional recém criado em modo de edição.");
		putOnEditMode(view, createForm.toSearchForm());

		LOGGER.trace("Faz a edição e verifica se foi salvo corretamente.");
		this.disableEntity(view);
		view.assertDialogMessageContains("Profissional atualizado com sucesso");
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Verifica se a edição da lista de Pragas está funcionando corretamente.",
			sprint = 13,
			cards = {4552, 4558, 4680},
			createdAt = "11/03/2026")
	@Clean({"ProfissionalAreaVegetal:85215246840",
			"ProfissionalServicoOficial:85215246840",
			"UnidadeAdministrativa:Coordenadoria Regional Itaguara",
			"PessoaFisica:85215246840",
			"Praga:EmpoascaKraemeri",
			"Praga:ExemplariusPragus"})
	public void testEdicaoPragaList() {
		LOGGER.trace("Salva uma nova Pessoa Física.");
		PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva uma nova Unidade Administrativa para ser vinculada ao Profissional.");
		UnidadeAdministrativaAPITestCase.novo(TestUtils.jsonFromFile(UnidadeAdministrativaAPITestCase.FILE_PATH + "create-coordenadoria.json"));

		LOGGER.trace("Salva uma nova Praga que será vinculada ao Profissional de Área Vegetal.");
		PragaAPITestCase.novo(TestUtils.jsonFromFile(PragaAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Salva uma segunda Praga que será vinculada ao Profissional de Área Vegetal.");
		PragaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "praga.json"));

		LOGGER.trace("Carregando payload para cadastro de um novo Profissional de Área Vegetal.");
		ProfissionalAreaVegetalForm createForm = TestUtils.fromJson(ProfissionalAreaVegetalForm.class, FILE_PATH + "create-cfo.json");

		LOGGER.trace("Submetendo Profissional: {}", createForm.pessoaFisicaForm.getNomeProprietario());
		create(view, createForm);

		LOGGER.trace("Coloca o Profissional recém criado em modo de edição.");
		putOnEditMode(view, createForm.toSearchForm());

		LOGGER.trace("Adiciona uma Praga à lista e verifica se a edição foi concluída como o esperado.");
		view.click("adicionar-praga-button");
		view.click("praga-nome-btn-1");
		fillModalForm(view, "NOME POPULAR", "Exemplarius");
		view.fill("data-curso-input-1", TestUtils.formatarDataBr(createForm.emissaoCFOForm.habilitacaoPragasList.get(0).dataCursoHabilitacao));
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Profissional atualizado com sucesso");
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Verifica se a edição da lista de Estabelecimentos Agropecuários está funcionando corretamente.",
			sprint = 13,
			cards = {4552, 4558, 4680},
			createdAt = "11/03/2026")
	@Clean({"ProfissionalAreaVegetal:85215246840",
			"ProfissionalServicoOficial:85215246840",
			"UnidadeAdministrativa:Coordenadoria Regional Itaguara",
			"EstabelecimentoAgropecuario:Casa Boa Esperança",
			"EstabelecimentoAgropecuario:Fazenda Campo Belo",
			"PessoaFisica:85215246840"
	})
	public void testEstabelecimentoList() {
		LOGGER.trace("Salva uma nova Pessoa Física.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva uma nova Unidade Administrativa para ser vinculada ao Profissional.");
		JSONObject unidadeAdministrativaCreate = UnidadeAdministrativaAPITestCase.novo(TestUtils.jsonFromFile(UnidadeAdministrativaAPITestCase.FILE_PATH + "create-coordenadoria.json"));

		LOGGER.trace("Cadastra a Pessoa Física como Profissional de Serviço Oficial.");
		ProfissionalServicoOficialAPITestCase.novo(TestUtils.jsonFromFile(ProfissionalServicoOficialAPITestCase.FILE_PATH + "/create.json"),
				Pair.of("pessoaFisica.id", pessoaFisicaCreate.getInt("id")),
				Pair.of("unidadeAdministrativa.id", unidadeAdministrativaCreate.getInt("id"))
		);

		LOGGER.trace("Salva um novo Estabelecimento Agropecuário que será vinculado ao Profissional de Área Vegetal.");
		EstabelecimentoAgropecuarioAPITestCase.novo(TestUtils.jsonFromFile(EstabelecimentoAgropecuarioAPITestCase.FILE_PATH + "create.json"),
				Pair.of("pessoaList[0]", pessoaFisicaCreate)
		);

		LOGGER.trace("Salva um segundo Estabelecimento Agropecuário que será vinculado ao Profissional na edição.");
		EstabelecimentoAgropecuarioAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH+ "estabelecimento-agropecuario.json"),
				Pair.of("pessoaList[0]", pessoaFisicaCreate)
		);

		LOGGER.trace("Carregando payload para cadastro de um novo Profissional de Área Vegetal.");
		ProfissionalAreaVegetalForm createForm = TestUtils.fromJson(ProfissionalAreaVegetalForm.class, FILE_PATH + "create-ptv.json");

		LOGGER.trace("Submetendo Profissional: {}", createForm.pessoaFisicaForm.getNomeProprietario());
		create(view, createForm);

		LOGGER.trace("Coloca o Profissional recém criado em modo de edição.");
		putOnEditMode(view, createForm.toSearchForm());

		LOGGER.trace("Adiciona um Estabelecimento Agropecuário à lista e verifica se a edição foi concluída como o esperado.");
		view.click("adicionar-est-button");
		view.click("estabelecimento-nome-btn-1");
		fillModalForm(view, "NOME", "Campo Belo");
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Profissional atualizado com sucesso");
	}
}