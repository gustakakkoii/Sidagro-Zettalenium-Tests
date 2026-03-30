package br.ima.test.web.cases;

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

public class UnidadeMedidaWebTestCase extends IMAWebTestCase {
	private static final Logger LOGGER = LogManager.getLogger(UnidadeMedidaWebTestCase.class);

	private final static String FILE_PATH = "unidademedida/";

	public static class UnidadeMedidaForm {
		private String tipoUnidadeMedida;
		private String unidadeMedida;
		private String descricao;
		private String situacao;
	}

	public static void create(final IMAFrontEnd view, final UnidadeMedidaForm form) {
		LOGGER.trace("Criando uma nova Unidade de Medida");
		openMenu(view, Menu.UNIDADE_MEDIDA);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);

		view.click(Botao.ADICIONAR);
		view.assertMessageContains("Unidade de medida adicionada com Sucesso");
		view.click(Botao.CONFIRMAR);

		ZettaAssertions.assertResultInDBMS(
				new SQL("unidademedida-check.sql").addParam("id", form.unidadeMedida),
				form.tipoUnidadeMedida.toUpperCase(), form.descricao
		);
	}

	public static void find(final IMAFrontEnd view, final UnidadeMedidaForm searchForm) {
		LOGGER.trace("Buscando uma nova Unidade de Medida");
		openMenu(view, Menu.UNIDADE_MEDIDA);

		view.click(Botao.FILTRAR);

		view.fill("search-input", searchForm.unidadeMedida);
		view.fill("tipo-unidade-medida-multiselect", searchForm.tipoUnidadeMedida);
		view.fill("situacao-select", searchForm.situacao);

		view.click("pesquisar-button");
		view.assertListSizeOnResultTable(1);
	}

	public static void putOnEditMode(final IMAFrontEnd view, final UnidadeMedidaForm form) {
		LOGGER.trace("Faz a busca por uma unidade de medida e caso encontre clica no botão para editar");
		find(view, form);
		view.selectOnResultTable(
				Pair.of("Unidade de Medida", form.unidadeMedida),
				Pair.of("Tipo de Unidade de Medida", form.tipoUnidadeMedida),
				Pair.of("Situação", form.situacao.toUpperCase())
		);
	}

	public static void fillForm(final IMAFrontEnd view, final UnidadeMedidaForm form) {
		LOGGER.trace("Preenche os campos da unidade de medida");
		if (form != null) {
			view.fill("categoria-agro-select", form.tipoUnidadeMedida);
			view.fill("unidade-medida-input", form.unidadeMedida);
			view.fill("descricao-input", form.descricao);
		}
	}

	private void validateRequiredFields(UnidadeMedidaForm form) {
		LOGGER.trace("Tenta criar uma unidade de medida {} e espera que retorne erro.", form.unidadeMedida);
		openMenu(view, Menu.UNIDADE_MEDIDA);
		view.click(Botao.ADICIONAR_NOVO);
		fillForm(view, form);
		view.click(Botao.ADICIONAR);
		view.assertDialogMessageContains("Por favor, verifique os campos obrigatórios do formulário");
	}

	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinicius Pereira",
			description = "Valida o fluxo completo da unidade de medida no frontend: criação, entrada em modo de edição, atualização dos dados e confirmação da edição com mensagem de sucesso.",
			createdAt = "12/11/2025",
			sprint = 8,
			cards = {2538, 2481, 2539, 2574})
	@Clean({"UnidadeMedida:Quilograma",
			"UnidadeMedida:Litros"})
	public void testFluxoSimples() {
		LOGGER.trace("Cria uma nova unidade de medida.");
		UnidadeMedidaForm form = TestUtils.fromJson(UnidadeMedidaWebTestCase.UnidadeMedidaForm.class, FILE_PATH + "create.json");
		create(view, form);

		LOGGER.trace("Coloca a nova unidade de medida em modo de edição e preenche o formulário.");
		putOnEditMode(view, form);

		UnidadeMedidaWebTestCase.UnidadeMedidaForm editFormData = TestUtils.fromJson(UnidadeMedidaWebTestCase.UnidadeMedidaForm.class, FILE_PATH + "edit.json");
		fillForm(view, editFormData);

		LOGGER.trace("Faz a edição e verifica se a edição foi atualizada com sucesso.");
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Unidade de medida atualizada com sucesso");
	}

	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinicius Pereira",
			description = "Valida a duplicidade de unidade de medida ao tentar cadastrar uma unidade com o mesmo código.",
			createdAt = "12/11/2025",
			sprint = 8)
	@Clean({"UnidadeMedida:Quilograma"})
	public void testUnidadeDuplicadaCadastro() {
		LOGGER.trace("Cria uma nova unidade de medida.");
		UnidadeMedidaForm form = TestUtils.fromJson(UnidadeMedidaWebTestCase.UnidadeMedidaForm.class, FILE_PATH + "create.json");
		create(view, form);

		LOGGER.trace("Tenta criar uma unidade de medida com o mesmo nome.");
		openMenu(view, Menu.UNIDADE_MEDIDA);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);
		view.click(Botao.ADICIONAR);
		view.assertDialogMessageContains(String.format("Já existe uma Unidade de Medida cadastrada com o nome: %s", form.unidadeMedida));
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida a duplicidade de unidade de medida ao tentar editar o nome de uma unidade para um nome que já existe no sistema.",
			createdAt = "12/11/2025",
			sprint = 8,
			cards = {2580})
	@Clean({"UnidadeMedida:Quilograma",
			"UnidadeMedida:Cabeça de gado"})
	public void testUnidadeDuplicadaEdicao() {
		LOGGER.trace("Cria duas novas unidades de medida.");
		UnidadeMedidaForm form = TestUtils.fromJson(UnidadeMedidaWebTestCase.UnidadeMedidaForm.class, FILE_PATH + "create.json");
		create(view, form);
		form.unidadeMedida = "Cabeça de gado";
		create(view, form);

		LOGGER.trace("Tenta fazer a edição da segunda para o nome da primeira e espera que retorne erro de unicidade.");
		putOnEditMode(view, form);
		form.unidadeMedida = "Quilograma";
		view.fill("unidade-medida-input", form.unidadeMedida);

		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains(String.format("Já existe uma Unidade de Medida cadastrada com o nome: %s", form.unidadeMedida));
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida os campos obrigatórios do formulário: tenta criar a unidade de medida omitindo cada campo necessário e confirma a mensagem de erro, finalizando com a criação bem-sucedida após preencher todos os campos obrigatórios.",
			createdAt = "12/11/2025",
			sprint = 8)
	@Clean({"UnidadeMedida:Quilograma"})
	public void testCamposObrigatorios() {
		LOGGER.trace("Tenta criar uma unidade de medida sem o campo 'Unidade de Medida' e espera que retorne erro.");
		UnidadeMedidaForm form = TestUtils.fromJson(UnidadeMedidaWebTestCase.UnidadeMedidaForm.class, FILE_PATH + "create.json");
		form.unidadeMedida =  null;
		validateRequiredFields(form);

		LOGGER.trace("Tenta criar uma unidade de medida sem o campo 'Tipo de Unidade de Medida' e espera que retorne erro.");
		form.unidadeMedida =  "Quilograma";
		form.tipoUnidadeMedida = null;
		validateRequiredFields(form);

		LOGGER.trace("Tenta criar uma unidade de medida sem o campo 'Descrição' e espera que retorne erro.");
		form.tipoUnidadeMedida = "Vegetal";
		form.descricao = null;
		validateRequiredFields(form);

		LOGGER.trace("Completa todos os campos e finaliza a criação.");
		form.descricao = "Testes Automatizados";
		create(view, form);
	}
}