package br.ima.test.web.cases;

import br.ima.test.api.cases.PessoaFisicaAPITestCase;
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

public class ProfissionalAreaAnimalWebTestCase extends IMAWebTestCase {
	private static final Logger LOGGER = LogManager.getLogger(ProfissionalAreaAnimalWebTestCase.class);

	private final static String FILE_PATH = "profissionalareaanimal/";

	@Builder(toBuilder = true)
	public static class ProfissionalAreaAnimalForm {
		private List<AnexoForm> anexoFormList;
		private String status;
		private ProprietarioForm pessoaFisicaForm;
		private InformacoesProfissionaisForm informacaoProfissionalForm;

		@Builder(toBuilder = true)
		public static class InformacoesProfissionaisForm{
			private String formacaoProfissional;
			private String crmvMg;
			private String tipoRegistro;
			private String coordenadoriaRegional;
			private String escritorioSeccional;
			private String cadastradoVacinacaoBrucelose;
		}
	}

	public static void create(final IMAFrontEnd view, final ProfissionalAreaAnimalForm form) {
		LOGGER.trace("Criando uma nova profissional da área animal.");
		openMenu(view, Menu.PROFISSIONAL_AREA_ANIMAL);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);

		view.click(Botao.ADICIONAR);
		view.assertMessageContains("Profissional da Área Animal adicionado com sucesso");

		checkOnDataBase(form);
	}

	public static void checkOnDataBase(ProfissionalAreaAnimalForm form) {
		ZettaAssertions.assertResultInDBMS(
				new SQL("profissionalareaanimal-check.sql").addParam("cpf", form.pessoaFisicaForm.getDocumentoProprietario()),
				form.pessoaFisicaForm.getNomeProprietario(),
				form.pessoaFisicaForm.getDocumentoProprietario(),
				form.informacaoProfissionalForm.crmvMg,
				TestUtils.removeAccentsAndToUpper(form.informacaoProfissionalForm.tipoRegistro),
				form.status.toUpperCase()
		);
	}

	public static void find(final IMAFrontEnd view, final ProfissionalAreaAnimalForm form) {
		LOGGER.trace("Buscando um novo profissional da área animal.");
		openMenu(view, Menu.PROFISSIONAL_AREA_ANIMAL);

		view.click(Botao.FILTRAR);

		view.fill("search-input", form.pessoaFisicaForm.getDocumentoProprietario());
		view.fill("formacao-profissional-select", form.informacaoProfissionalForm.formacaoProfissional);
		view.fill("cadastrado-vacinacao-contra-brucelose-select", form.informacaoProfissionalForm.cadastradoVacinacaoBrucelose);
		view.fill("situacao-select", form.status);

		view.click("pesquisar-button");
		view.assertListSizeOnResultTable(1);

		view.assertResultsOnResultTable(
				Pair.of("Nome", form.pessoaFisicaForm.getNomeProprietario()),
				Pair.of("CPF", form.pessoaFisicaForm.getDocumentoProprietario()),
				Pair.of("Formação Profissional", form.informacaoProfissionalForm.formacaoProfissional),
				Pair.of("Número do Conselho", form.informacaoProfissionalForm.crmvMg),
				Pair.of("Situação", form.status)
		);
	}

	public static void putOnEditMode(final IMAFrontEnd view, final ProfissionalAreaAnimalForm form) {
		LOGGER.trace("Faz a busca pelo profissional e, caso encontre, clica para editar.");
		find(view, form);

		view.selectOnResultTable(
				Pair.of("Nome", form.pessoaFisicaForm.getNomeProprietario()),
				Pair.of("CPF", form.pessoaFisicaForm.getDocumentoProprietario()),
				Pair.of("Formação Profissional", form.informacaoProfissionalForm.formacaoProfissional),
				Pair.of("Número do Conselho", form.informacaoProfissionalForm.crmvMg),
				Pair.of("Situação", form.status)
		);

		view.assertFieldValue("numero-conselho-input", form.informacaoProfissionalForm.crmvMg);
	}

	public static void fillForm(final IMAFrontEnd view, final ProfissionalAreaAnimalForm form) {
		LOGGER.trace("Preenchendo modal de pessoa física.");
		if (form.pessoaFisicaForm != null) {
			fillModalByNome(view, "nome-pessoa-fisica-button-0", form.pessoaFisicaForm);
		}

		LOGGER.trace("Preenche os campos do profissional da área animal.");
		if (form.informacaoProfissionalForm != null) {
			view.fill("formacao-profissional-select", form.informacaoProfissionalForm.formacaoProfissional);
			view.fill("numero-conselho-input", form.informacaoProfissionalForm.crmvMg);
			view.fill("tipo-crmv-select", form.informacaoProfissionalForm.tipoRegistro);
		}

		LOGGER.trace("Preenchendo campo de Vacinação Contra Brucelose.");
		if (form.informacaoProfissionalForm != null && form.informacaoProfissionalForm.cadastradoVacinacaoBrucelose != null) {
			view.fill("cadastrado-vacinacao-radio", form.informacaoProfissionalForm.cadastradoVacinacaoBrucelose);
		}

		LOGGER.trace("Anexando arquivo ao profissional da área animal.");
		fillAnexoForm(view, form.anexoFormList);
	}


	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinícius Pereira",
			description = "Verifica o fluxo de criação e edição de um profissional da área animal, garantindo que os dados atualizados sejam salvos com sucesso.",
			createdAt = "27/11/2025",
			sprint = 9,
			cards = {2913, 2915, 2916, 2917, 2918, 3006, 3008})
	@Clean({"ProfissionalAreaAnimal:09668406079",
			"PessoaFisica:09668406079",})
	public void testFluxoSimples() {
		LOGGER.trace("Cria uma pessoa física através da API.");
		PessoaFisicaAPITestCase.novo((TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create.json")));

		LOGGER.trace("Cria um novo profissional da área animal.");
		ProfissionalAreaAnimalForm form = TestUtils.fromJson(ProfissionalAreaAnimalForm.class, FILE_PATH + "create-profissional.json");
		create(view, form);

		LOGGER.trace("Coloca o novo profissional da área animal em modo de edição e preenche o formulário.");
		putOnEditMode(view, form);

		view.fill("formacao-profissional-select", "Outra");
		view.fill("sigla-conselho-input", "MG2026");
		view.fill("nome-profissao-input", "Engenheiro Mecânico");
		view.fill("numero-conselho-input","novocrmv");

		LOGGER.trace("Faz a edição e verifica se a edição foi atualizada com sucesso.");
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Profissional atualizado com sucesso");
	}

	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinícius Pereira",
			description = "Verifica a validação de unicidade ao tentar cadastrar novamente um profissional já existente.",
			createdAt = "05/12/2025",
			sprint = 9,
			cards = {2914, 2916, 2918})
	@Clean({"ProfissionalAreaAnimal:09668406079",
			"PessoaFisica:09668406079"})
	public void testValidacaoUnicidade() {
		LOGGER.trace("Cria uma pessoa física através da API.");
		PessoaFisicaAPITestCase.novo((TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create.json")));

		LOGGER.trace("Cria o profissional pela primeira vez.");
		ProfissionalAreaAnimalForm form = TestUtils.fromJson(ProfissionalAreaAnimalForm.class, FILE_PATH + "create-profissional.json");
		create(view, form);

		LOGGER.trace("Tenta cadastrar o mesmo profissional novamente.");
		openMenu(view, Menu.PROFISSIONAL_AREA_ANIMAL);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);
		view.click(Botao.ADICIONAR);
		view.assertDialogMessageContains("Já existe um cadastro de profissional da área animal para a pessoa física selecionada");
	}

	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinícius Pereira",
			description = "Verifica que não é possível inativar a pessoa física vinculada a um profissional ativo e que a inativação é permitida após o profissional ser desativado.",
			createdAt = "05/12/2025",
			sprint = 9,
			cards = {3114})
	@Clean({"ProfissionalAreaAnimal:09668406079",
			"PessoaFisica:09668406079"})
	public void testDependenciaInativacao() {
		LOGGER.trace("Cria uma pessoa física através da API.");
		PessoaFisicaAPITestCase.novo((TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create.json")));

		LOGGER.trace("Cria o profissional e a pessoa física vinculada a ele.");
		ProfissionalAreaAnimalForm form = TestUtils.fromJson(ProfissionalAreaAnimalForm.class, FILE_PATH + "create-profissional.json");
		create(view, form);

		LOGGER.trace("Tenta inativar a Pessoa Física que está vinculada ao Profissional da Área Animal ativo.");
		openMenu(view, Menu.PESSOA_FISICA);
		PessoaFisicaWebTestCase.PessoaFisicaSearchForm pessoaFisicaSearchForm = TestUtils.fromJson(PessoaFisicaWebTestCase.PessoaFisicaSearchForm.class,PessoaFisicaWebTestCase.FILE_PATH + "search-representante.json");
		PessoaFisicaWebTestCase.putOnEditMode(view, pessoaFisicaSearchForm);
		this.disableEntity(view);
		view.assertDialogMessageContains("Não é possível inativar a Pessoa Física, pois ela está vinculada a um Profissional de Área Animal ATIVO");

		LOGGER.trace("Inativa o Profissional da Área Animal");
		putOnEditMode(view, form);
		this.disableEntity(view);
		view.assertDialogMessageContains("Profissional atualizado com sucesso");

		LOGGER.trace("Tenta inativar a Pessoa Física novamente que estava vinculada ao Profissional da Área Animal, agora inativo.");
		openMenu(view, Menu.PESSOA_FISICA);
		PessoaFisicaWebTestCase.putOnEditMode(view, pessoaFisicaSearchForm);
		this.disableEntity(view);
		view.assertDialogMessageContains("Pessoa Física atualizada com sucesso");
	}
}