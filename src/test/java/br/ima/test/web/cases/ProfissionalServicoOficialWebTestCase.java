package br.ima.test.web.cases;

import br.ima.test.api.cases.PessoaFisicaAPITestCase;
import br.ima.test.api.cases.UnidadeAdministrativaAPITestCase;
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

import java.util.List;

public class ProfissionalServicoOficialWebTestCase extends IMAWebTestCase {
	private static final Logger LOGGER = LogManager.getLogger(ProfissionalServicoOficialWebTestCase.class);

	private static final String FILE_PATH = "profissionalservicooficial/";

	public static class ProfissionalServicoOficialForm {
		private InformacoesBasicasForm informacoesBasicasForm;
		private List<AnexoForm> anexoFormList;
		private String unidadeAdministrativa;
		private String status;
		private String observacao;

		@Builder(toBuilder = true)
		public static class InformacoesBasicasForm {
			private ProprietarioForm proprietarioForm;
			private String esferaServicoOficial;
			private String masp;
		}

		public ProfissionalServicoOficialSearchForm toSearchForm() {
			return ProfissionalServicoOficialSearchForm.builder()
					.proprietarioForm(this.informacoesBasicasForm.proprietarioForm)
					.esferaServicoOficial(this.informacoesBasicasForm.esferaServicoOficial)
					.unidadeAdministrativa(this.unidadeAdministrativa)
					.status(this.status)
					.build();
		}
	}

	@Builder(toBuilder = true)
	public static class ProfissionalServicoOficialSearchForm {
		private ProprietarioForm proprietarioForm;
		private String unidadeAdministrativa;
		private String esferaServicoOficial;
		private String status;
	}


	public static void create(final IMAFrontEnd view, final ProfissionalServicoOficialForm form) {
		LOGGER.trace("Abrindo tela de Profissional de Serviço Oficial e iniciando cadastro.");
		openMenu(view, Menu.PROFISSIONAL_SERVICO_OFICIAL);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);

		view.click(Botao.ADICIONAR);
		view.assertMessageContains("Profissional de Serviço Oficial adicionado com sucesso");

		checkOnDataBase(form);
	}

	public static void checkOnDataBase(final ProfissionalServicoOficialForm form) {
		ZettaAssertions.assertResultInDBMS(
				new SQL("profissionalservicooficial-check.sql").addParam("cpf", form.informacoesBasicasForm.proprietarioForm.getDocumentoProprietario()),
				form.informacoesBasicasForm.proprietarioForm.getNomeProprietario(),
				form.informacoesBasicasForm.proprietarioForm.getDocumentoProprietario(),
				TestUtils.removeAccentsAndToUpper(form.informacoesBasicasForm.esferaServicoOficial.toUpperCase()),
				form.informacoesBasicasForm.masp,
				form.unidadeAdministrativa,
				form.status.toUpperCase());
	}

	public static void find(final IMAFrontEnd view, final ProfissionalServicoOficialSearchForm form) {
		LOGGER.trace("Buscando Profissional de Serviço Oficial.");
		openMenu(view, Menu.PROFISSIONAL_SERVICO_OFICIAL);

		view.click(Botao.FILTRAR);

		view.fill("search-input", form.proprietarioForm.getDocumentoProprietario());
		view.fill("esfera-servico-oficial-select", form.esferaServicoOficial);

		if (form.unidadeAdministrativa != null ) {
			view.click("unidade-administrativa-button");
			fillModalForm(view, "NOME", form.unidadeAdministrativa);
		}

		view.fill("situacao-select", form.status);

		view.click("pesquisar-button");
		view.assertListSizeOnResultTable(1);

		view.assertResultsOnResultTable(
				Pair.of("CPF", form.proprietarioForm.getDocumentoProprietario()),
				Pair.of("Esfera do Serviço Oficial", form.esferaServicoOficial),
				Pair.of("Unidade Administrativa", form.unidadeAdministrativa),
				Pair.of("Situação", form.status));
	}


	public static void putOnEditMode(final IMAFrontEnd view, final ProfissionalServicoOficialSearchForm form) {
		LOGGER.trace("Entrando em modo de edição do Profissional de Serviço Oficial.");
		find(view, form);

		view.selectOnResultTable(
				Pair.of("CPF", form.proprietarioForm.getDocumentoProprietario()),
				Pair.of("Esfera Do Serviço Oficial", form.esferaServicoOficial),
				Pair.of("Unidade Administrativa", form.unidadeAdministrativa),
				Pair.of("Situação", form.status));

		view.assertFieldValueContains("nome-pessoa-fisica-button-0", form.proprietarioForm.getNomeProprietario());
	}

	public static void fillForm(final IMAFrontEnd view, final ProfissionalServicoOficialForm form) {
		LOGGER.trace("Preenchendo modal de Pessoa Física.");
		if (form.informacoesBasicasForm != null) {
			fillModalByNome(view, "nome-pessoa-fisica-button-0", form.informacoesBasicasForm.proprietarioForm);
		}

		LOGGER.trace("Preenchendo Esfera do Serviço Oficial.");
		if (form.informacoesBasicasForm != null) {
			view.fill("esfera-servico-oficial-select", form.informacoesBasicasForm.esferaServicoOficial);
		}

		LOGGER.trace("Preenchendo MASP.");
		if (form.informacoesBasicasForm != null) {
			view.fill("masp-input", form.informacoesBasicasForm.masp);
		}

		LOGGER.trace("Selecionando e preenchendo Unidade Administrativa.");
		if (form.unidadeAdministrativa != null) {
			view.click("nome-unidade-administrativa-button-0");
			fillModalForm(view, "nome-unidade-administrativa-button-0", form.unidadeAdministrativa);
		}

		LOGGER.trace("Anexando arquivo.");
		fillAnexoForm(view, form.anexoFormList);
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Verifica o fluxo de criação e edição de um profissional de serviço oficial, garantindo persistência da alteração.",
			createdAt = "28/01/2026",
			sprint = 12)
	@Clean({"ProfissionalServicoOficial:09668406079",
			"PessoaFisica:09668406079",
			"UnidadeAdministrativa:Coordenadoria Regional Itaguara",
			"UnidadeAdministrativa:Escritorio Seccional Itaguara" })
	public void testFluxoSimples() {
		LOGGER.trace("Criando Pessoa Física de vinculação pela API.");
		PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Criando uma nova Coordenadoria pela API.");
		UnidadeAdministrativaAPITestCase.novo(TestUtils.jsonFromFile(UnidadeAdministrativaAPITestCase.FILE_PATH + "create-coordenadoria.json"));

		LOGGER.trace("Criando uma novo Escritório Seccional para edição pela API.");
		JSONObject unidadeNova = UnidadeAdministrativaAPITestCase.novo(TestUtils.jsonFromFile("unidadeadministrativa/create-escritorio-seccional.json"));

		LOGGER.trace("Criando o Profissional de Serviço Oficial.");
		ProfissionalServicoOficialForm form = TestUtils.fromJson(ProfissionalServicoOficialForm.class, FILE_PATH + "create.json");
		create(view, form);

		LOGGER.trace("Editando a Unidade Administrativa.");
		putOnEditMode(view, form.toSearchForm());
		view.click("nome-unidade-administrativa-button-0");
		fillModalForm(view, "nome-unidade-administrativa-button-0", unidadeNova.getString("nome"));

		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Profissional de Serviço Oficial atualizado com sucesso");
	}


	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinícius Pereira",
			description = "Verifica a validação de unicidade ao tentar cadastrar novamente um profissional de serviço oficial já existente.",
			createdAt = "03/02/2026",
			sprint = 12)
	@Clean({"ProfissionalServicoOficial:09668406079",
			"PessoaFisica:09668406079",
			"UnidadeAdministrativa:Coordenadoria Regional Itaguara",
			"UnidadeAdministrativa:Escritorio Seccional Itaguara"})
	public void testValidacaoUnicidade() {
		LOGGER.trace("Criando Pessoa Física de vinculação pela API.");
		PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Criando uma nova Coordenadoria pela API.");
		UnidadeAdministrativaAPITestCase.novo(TestUtils.jsonFromFile(UnidadeAdministrativaAPITestCase.FILE_PATH + "create-coordenadoria.json"));

		LOGGER.trace("Cria o profissional de serviço oficial pela primeira vez.");
		ProfissionalServicoOficialForm form = TestUtils.fromJson(ProfissionalServicoOficialForm.class, FILE_PATH + "create.json");
		create(view, form);

		LOGGER.trace("Tenta cadastrar o mesmo profissional novamente.");
		openMenu(view, Menu.PROFISSIONAL_SERVICO_OFICIAL);
		view.click(Botao.ADICIONAR_NOVO);
		fillForm(view, form);
		view.click(Botao.ADICIONAR);

		view.assertDialogMessageContains("Já existe um cadastro de Profissional de Serviço Oficial para a pessoa física selecionada");
	}

	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinícius Pereira",
			description = "Valida que não é possível inativar a pessoa física vinculada a um profissional de serviço oficial ativo e que a inativação é permitida após o profissional ser desativado.",
			createdAt = "03/02/2026",
			sprint = 12)
	@Clean({"ProfissionalServicoOficial:09668406079",
			"PessoaFisica:09668406079",
			"UnidadeAdministrativa:Coordenadoria Regional Itaguara",
			"UnidadeAdministrativa:Escritorio Seccional Itaguara"
	})
	public void testDependenciaInativacao() {
		LOGGER.trace("Criando Pessoa Física de vinculação pela API.");
		PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Criando uma nova Coordenadoria pela API.");
		UnidadeAdministrativaAPITestCase.novo(TestUtils.jsonFromFile(UnidadeAdministrativaAPITestCase.FILE_PATH + "create-coordenadoria.json"));

		LOGGER.trace("Cria o profissional de serviço oficial e a pessoa física vinculada a ele.");
		ProfissionalServicoOficialForm form = TestUtils.fromJson(ProfissionalServicoOficialForm.class, FILE_PATH + "create.json");
		create(view, form);

		LOGGER.trace("Tenta inativar a Pessoa Física que está vinculada ao Profissional de Serviço Oficial ativo.");
		openMenu(view, Menu.PESSOA_FISICA);
		PessoaFisicaWebTestCase.PessoaFisicaSearchForm pessoaFisicaSearchForm = TestUtils.fromJson(PessoaFisicaWebTestCase.PessoaFisicaSearchForm.class,PessoaFisicaWebTestCase.FILE_PATH + "search-representante.json");
		PessoaFisicaWebTestCase.putOnEditMode(view, pessoaFisicaSearchForm);
		this.disableEntity(view);

		LOGGER.trace("Valida se a mensagem de erro está correta.");
		view.assertDialogMessageContains("Não é possivel inativar a Pessoa Física, pois ela está vinculada a um Profissional de Serviço Oficial ATIVO");

		LOGGER.trace("Retorna para inativar o Profissional de Serviço Oficial.");
		putOnEditMode(view, form.toSearchForm());
		this.disableEntity(view);
		view.assertDialogMessageContains("Profissional de Serviço Oficial atualizado com sucesso");

		LOGGER.trace("Retorna para validar a inativação da Pessoa Física vinculada ao Profissional, agora inativo.");
		openMenu(view, Menu.PESSOA_FISICA);
		PessoaFisicaWebTestCase.putOnEditMode(view, pessoaFisicaSearchForm);
		this.disableEntity(view);
		view.assertDialogMessageContains("Pessoa Física atualizada com sucesso");
	}
}