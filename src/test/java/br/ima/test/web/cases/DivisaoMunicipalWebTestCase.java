package br.ima.test.web.cases;

import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.Test;

import br.ima.test.api.cases.DivisaoMunicipalAPITestCase;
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

public class DivisaoMunicipalWebTestCase extends IMAWebTestCase {
	private static final Logger LOGGER = LogManager.getLogger(DivisaoMunicipalWebTestCase.class);

	private final static String FILE_PATH = "divisaomunicipal/";

	@Builder(toBuilder = true)
	public static class DivisaoMunicipalForm {
		private String tipo;
		private String divisaoMunicipal;
		private String municipio;
		private String estado;
		private String status;
		private Double latitude;
		private Double longitude;

		public DivisaoMunicipalSearchForm toSearchForm() {
			return DivisaoMunicipalSearchForm.builder()
					.divisaoMunicipal(this.divisaoMunicipal)
					.estado(this.estado)
					.municipio(this.municipio)
					.tipo(this.tipo)
					.status(this.status)
					.build();
		}

	}


	@Builder
	public static class DivisaoMunicipalSearchForm {
		private String divisaoMunicipal;
		private String estado;
		private String municipio;
		private String tipo;
		private String status;
	}


	/**
	 * Faz a criação de uma divisão municipal testando se foi salvo com sucesso.
	 * Método passível de ser utilizado como etapas em outros testes.
	 * 
	 * @author Terra
	 */
	public static void create(final IMAFrontEnd view, final DivisaoMunicipalForm form) {
		LOGGER.trace("Criando uma nova divisão municipal");
		openMenu(view, Menu.DIVISAO_MUNICIPAL);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);

		view.click(Botao.ADICIONAR);
		view.assertMessageContains("Divisão municipal adicionada com sucesso!");
		view.click(Botao.CANCELAR);

		ZettaAssertions.assertResultInDBMS(
				new SQL("divisaomunicipal-check.sql").addParam("divisaoMunicipal", form.divisaoMunicipal),
				form.tipo.toUpperCase(), form.municipio, form.latitude, form.longitude);
	}

	/**
	 * Faz a busca de uma divisão municipal verificando se o resultado esperado
	 * atende os filtros informados no formulário.
	 * 
	 * @author Terra
	 */
	public static void find(final IMAFrontEnd view, final DivisaoMunicipalSearchForm searchForm) {
		LOGGER.trace("Buscando uma nova divisão municipal");
		openMenu(view, Menu.DIVISAO_MUNICIPAL);

		view.click(Botao.FILTRAR);

		view.fill("search-input", searchForm.divisaoMunicipal);
		view.fill("tipo-divisao-municipal-select", searchForm.tipo);
		view.fill("estado-select", searchForm.estado);
		view.fill("municipio-input", searchForm.municipio);
		view.fill("situacao-select", searchForm.status);

		view.click("search-icon");
		view.assertListSizeOnResultTable(1);

		view.assertResultsOnResultTable(
				Pair.of("Divisão Municipal", searchForm.divisaoMunicipal),
				Pair.of("Tipo da Divisão Municipal", searchForm.tipo.toUpperCase()),
				Pair.of("Situação", searchForm.status.toUpperCase()));
	}

	/**
	 * Basicamente, faz a busca (ver `busca`) e clica para entrar em modo de edição.
	 * 
	 * @author Terra
	 */
	public static void putOnEditMode(final IMAFrontEnd view, final DivisaoMunicipalSearchForm form) {
		LOGGER.trace("Faz a busca por uma divisão municipal e caso encontre clica no botão para editar");
		find(view, form);

		view.selectOnResultTable(Pair.of("Divisão Municipal", form.divisaoMunicipal),
				Pair.of("Tipo da Divisão Municipal", form.tipo.toUpperCase()),
				Pair.of("Situação", form.status.toUpperCase())
		);

		view.assertFieldValue("divisao-municipal-input", form.divisaoMunicipal);
	}

	/**
	 * Método auxiliar para promover reúso e evitar duplicidade de código que
	 * preenche todos os campos em uma criação ou edição.
	 * 
	 * @author Terra
	 */
	public static void fillForm(final IMAFrontEnd view, final DivisaoMunicipalForm form) {
		LOGGER.trace("Preenche os campos da divisão e espera que o sistema apresente uma mensagem de sucesso");
		if (form != null) {
			view.fill("divisao-municipal-input", form.divisaoMunicipal);
			view.fill("tipo-localidade-select", form.tipo);
			view.fill("estado-select", form.estado);
			view.fill("municipio-input", form.municipio);
		}
	}


	@Test
	@ZettaTest(qaAnalyst = "Ricardo Terra",
			description = "Executa o fluxo de criação e edição de uma divisão municipal, atualizando seus dados e validando a persistência das alterações no banco de dados.",
			createdAt = "24/04/2025",
			sprint = 1,
			cards = {764, 876, 835, 861, 828, 714, 692, 827, 832, 838, 763, 650, 651, 870, 791})
	@Clean({"DivisaoMunicipal:Grande BH"})
	public void testFluxoSimples() {
		LOGGER.trace("Cria uma divisão municipal");
		DivisaoMunicipalForm form = TestUtils.fromJson(DivisaoMunicipalForm.class, FILE_PATH + "create-grande-bh.json");

		create(view, form);

		LOGGER.trace("Coloca a nova divisao em modo de edição e preenche o formulário.");
		putOnEditMode(view, form.toSearchForm());

		DivisaoMunicipalForm editFormData = TestUtils.fromJson(DivisaoMunicipalForm.class, FILE_PATH + "edit.json");
		fillForm(view, editFormData);

		LOGGER.trace("Faz a edição e verifica se a edição foi atualizada com sucesso.");
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Divisão municipal atualizada com sucesso!");

		LOGGER.trace("Confirma no BD se a alteração foi de fato persistida.");
		ZettaAssertions.assertResultInDBMS(
				new SQL("divisaomunicipal-check.sql").addParam("divisaoMunicipal", form.divisaoMunicipal),
				form.tipo.toUpperCase(), editFormData.municipio, editFormData.latitude, editFormData.longitude);
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida o tratamento de erros no cadastro de divisões municipais, garantindo que o sistema impeça duplicidades e permita a inserção após correção dos dados.",
			createdAt = "24/06/2025",
			sprint = 1)
	@Clean({"DivisaoMunicipal:Grande BH",
			"DivisaoMunicipal:Grandíssima BH"})
	public void testCasosErro() {
		LOGGER.trace("Tenta cadastrar duas divisões municipais com os mesmos dados para validar erro de duplicidade");
		DivisaoMunicipalForm formDuplicado = TestUtils.fromJson(DivisaoMunicipalForm.class, FILE_PATH + "create-grande-bh.json");

		LOGGER.trace("Primeiro cadastro deve funcionar normalmente");
		create(view, formDuplicado);

		LOGGER.trace("Segundo cadastro deve disparar erro de duplicidade");
		openMenu(view, Menu.DIVISAO_MUNICIPAL);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, formDuplicado);

		view.click(Botao.ADICIONAR);
		view.assertDialogMessageContains("Já existe uma Divisão Municipal cadastrada com o tipo '"
				+ formDuplicado.tipo.toUpperCase() + "', nome '" + formDuplicado.divisaoMunicipal
				+ "' e para o município '" + formDuplicado.municipio + "'.");

		LOGGER.trace("Ajusta os campos para que o cadastro funcione normalmente");
		view.fill("divisao-municipal-input", "Grandíssima BH");
		view.click(Botao.ADICIONAR);
		view.assertMessageContains("Divisão municipal adicionada com sucesso!");
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida a prevenção de duplicidade durante a edição de divisões municipais, garantindo que o sistema bloqueie alterações que resultem em registros idênticos.",
			createdAt = "30/06/2025",
			sprint = 1,
			cards = {1})
	@Clean({"DivisaoMunicipal:Grande BH",
			"DivisaoMunicipal:Pequena BH"})
	public void testDuplicidadeAoEditar() {
		LOGGER.trace("Cria duas divisões distintas e tenta editar uma para duplicar a outra");
		LOGGER.trace("Primeira divisão: Grande BH");
		DivisaoMunicipalForm primeira = TestUtils.fromJson(DivisaoMunicipalForm.class, FILE_PATH + "create-grande-bh.json");
		create(view, primeira);

		LOGGER.trace("Segunda divisão: Pequena BH");
		DivisaoMunicipalForm segunda = TestUtils.fromJson(DivisaoMunicipalForm.class, FILE_PATH + "create-pequena-bh.json");

		create(view, segunda);

		LOGGER.trace("Coloca a segunda divisão em modo de edição");
		putOnEditMode(view, segunda.toSearchForm());

		LOGGER.trace("Altera o nome para gerar duplicidade");
		view.fill("divisao-municipal-input", primeira.divisaoMunicipal);

		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains(String.format("Já existe uma Divisão Municipal cadastrada com o tipo '%s', nome '%s' e para o município '%s'.",
				primeira.tipo.toUpperCase(), primeira.divisaoMunicipal, primeira.municipio)
		);
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida as regras de obrigatoriedade e limites de tamanho dos campos do formulário de Divisão Municipal, garantindo o correto tratamento de erros e a persistência de dados válidos.",
			createdAt = "05/08/2025",
			sprint = 1)
	@Clean({"DivisaoMunicipal:Grande BH"})
	public void testCamposFormulario() {
		LOGGER.trace("Cria uma divisão municipal pela API");
		DivisaoMunicipalForm form = TestUtils.fromJson(DivisaoMunicipalForm.class, FILE_PATH + "create-grande-bh.json");
		DivisaoMunicipalForm formErros = TestUtils.fromJson(DivisaoMunicipalForm.class, FILE_PATH + "test-campos.json");
		DivisaoMunicipalAPITestCase.novo(TestUtils.jsonFromFile(FILE_PATH + "create-web.json"));

		LOGGER.trace("Coloca a nova divisao em modo de edição e preenche o formulário");
		putOnEditMode(view, form.toSearchForm());

		LOGGER.trace("Tenta fazer o envio com o campo obrigatório 'Divisão Municipal' vazio e espera que retorne um erro");
		view.clearInput("divisao-municipal-input");
		view.click(Botao.SALVAR);
		view.assertDialogMessageContains("Por favor, verifique todos os campos obrigatórios do formulário");

		LOGGER.trace("Preenche o campo 'Divisão Municipal' excedendo o número limite de caracteres e espera que retorne erro");
		view.fill("divisao-municipal-input", formErros.divisaoMunicipal);
		view.click(Botao.SALVAR);
		view.assertDialogMessageContains("Por favor, verifique todos os campos obrigatórios do formulário");

		LOGGER.trace("Preenche o campo novamente e conclui a edição");
		view.fill("divisao-municipal-input", form.divisaoMunicipal);
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Divisão municipal atualizada com sucesso");

		LOGGER.trace("Tenta fazer o envio com o campo obrigatório 'Município' vazio e espera que retorne um erro");
		view.click(Botao.EDITAR);
		view.clearInput("municipio-input");
		view.click(Botao.SALVAR);
		view.assertDialogMessageContains("Por favor, verifique todos os campos obrigatórios do formulário");

		LOGGER.trace("Preenche novamente o campo com município inválido e espera que retorne erro");
		view.fill("municipio-input", formErros.municipio);
		view.click(Botao.SALVAR);
		view.assertDialogMessageContains("Por favor, verifique todos os campos obrigatórios do formulário");

		LOGGER.trace("Preenche o campo novamente e conclui a edição");
		view.fill("municipio-input", form.municipio);
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Divisão municipal atualizada com sucesso");
	}
}