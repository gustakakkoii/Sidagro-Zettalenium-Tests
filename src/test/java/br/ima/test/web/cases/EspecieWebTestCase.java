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
import lombok.Builder;
import lombok.Setter;

public class EspecieWebTestCase extends IMAWebTestCase {
	private static final Logger LOGGER = LogManager.getLogger(EspecieWebTestCase.class);
	private static final String FILE_PATH = "especie/";

	@Setter
	public static class EspecieForm {
		private String grupo;
		private String nomeEspecie;
		private String nomeCientifico;
		private String codigoMapa;
		private Integer maximoAnimaisGta;
		private String controleRebanho;
		private String possuiSexoDefinido;
		private String permiteGta;
		private String utilizaFormularioEmissaoGta;
		private String status;

		public EspecieSearchForm toSearchForm() {
			return EspecieSearchForm.builder()
					.nomeEspecie(this.nomeEspecie)
					.codigoMapa(this.codigoMapa)
					.status(this.status).build();
		}
	}


	@Builder
	public static class EspecieSearchForm {
		private String nomeEspecie;
 		private String codigoMapa;
		private String status;
	}


	public static void create(final IMAFrontEnd view, final EspecieForm form) {
		LOGGER.trace("Criando uma nova espécie");
		openMenu(view, Menu.ESPECIE);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);

		view.click(Botao.ADICIONAR);
		view.assertMessageContains("Espécie adicionada com sucesso!");
		view.click(Botao.CANCELAR);

		checkOnDatabase(form);
	}


	public static void find(final IMAFrontEnd view, final EspecieSearchForm form) {
		LOGGER.trace("Buscando uma nova espécie municipal");
		openMenu(view, Menu.ESPECIE);

		view.click(Botao.FILTRAR);

		view.fill("search-input", form.nomeEspecie);
		view.fill("situacao-select", form.status);

		view.click("pesquisar-button");
		view.assertListSizeOnResultTable(1);

		view.assertResultsOnResultTable(Pair.of("Nome da espécie", form.nomeEspecie),
				Pair.of("Código do MAPA", form.codigoMapa),
				Pair.of("Situação", form.status.toUpperCase())
		);
	}


	public static void putOnEditMode(final IMAFrontEnd view, final EspecieSearchForm form) {
		LOGGER.trace("Faz a busca por uma espécie e caso encontre clica no botão para editar");
		find(view, form);

		view.selectOnResultTable(Pair.of("Nome da espécie", form.nomeEspecie),
				Pair.of("Código do MAPA", form.codigoMapa),
				Pair.of("Situação", form.status.toUpperCase())
		);

		view.assertFieldValue("nome-especie-input", form.nomeEspecie);
	}


	public static void fillForm(final IMAFrontEnd view, final EspecieForm form) {
		if (form != null) {
			view.fill("grupo-select", form.grupo);
			view.fill("nome-especie-input", form.nomeEspecie);
			view.fill("nome-cientifico-input", form.nomeCientifico);
			view.fill("codigo-mapa-input", form.codigoMapa);
			view.fill("maximo-animais-gta-input", form.maximoAnimaisGta);
			view.fill("possui-controle-rebanho-nucleo-radio", form.controleRebanho);
			view.fill("possui-sexo-definido-radio", form.possuiSexoDefinido);
			view.fill("permite-gta-habilitado", form.permiteGta);
			view.fill("utiliza-formulario-emissao-gta-radio", form.utilizaFormularioEmissaoGta);
		}
	}


	private static void checkOnDatabase(EspecieForm form) {
		ZettaAssertions.assertResultInDBMS(new SQL("especie-check.sql").addParam("codigoMapa", "1234567890"),
				TestUtils.removeAccentsAndToUpper(form.grupo), form.nomeEspecie, form.nomeCientifico, form.codigoMapa, form.maximoAnimaisGta,
				TestUtils.converterSimNaoParaBooleano(form.controleRebanho),
				TestUtils.converterSimNaoParaBooleano(form.possuiSexoDefinido),
				TestUtils.converterSimNaoParaBooleano(form.permiteGta),
				TestUtils.converterSimNaoParaBooleano(form.utilizaFormularioEmissaoGta)
		);
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Executa o fluxo de criação e edição de uma espécie, atualizando seus dados e validando a atualização bem-sucedida por meio de nova busca.",
			createdAt = "27/06/2025",
			sprint = 3, cards = {905, 919, 1009, 1337})
	@Clean({"Especie:1234567890"})
	public void testFluxoSimples() {
		LOGGER.trace("Cria uma espécie");
		EspecieForm createForm = TestUtils.fromJson(EspecieForm.class, FILE_PATH + "create.json");

		create(view, createForm);

		LOGGER.trace("Confirmo se acha. Basta tentar colocar em modo de edição. Se não existir, dará problema");
		putOnEditMode(view, createForm.toSearchForm());

		LOGGER.trace("Edita os dados e busca novamente para verificar se os dados foram atualizados");
		createForm.setGrupo("Bovídeos");
		view.fill("grupo-select", createForm.grupo);
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Espécie atualizada com sucesso!");

		find(view, createForm.toSearchForm());
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida a prevenção de cadastros duplicados de espécies, assegurando que o sistema identifique e bloqueie registros com nome ou código MAPA repetidos.",
			createdAt = "30/06/2025",
			sprint = 3)
	@Clean({"Especie:1234567890"})
	public void testCadastroDuplicadoEspecie() {
		EspecieForm form = TestUtils.fromJson(EspecieForm.class, FILE_PATH + "create.json");

		LOGGER.trace("Realiza primeiro cadastro de espécie");
		create(view, form);

		LOGGER.trace("Tenta realizar o mesmo cadastro novamente");
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);

		view.click(Botao.ADICIONAR);
		view.assertDialogMessageContains(String.format("Já existe uma espécie com o nome: %s", form.nomeEspecie));

		view.clickByText("OK");
		view.fill("nome-especie-input", "Sapo Cururu");
		view.click(Botao.ADICIONAR);
		view.assertDialogMessageContains(String.format("Já existe uma espécie com o código MAPA: %s", form.codigoMapa));
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida a verificação de formato do código MAPA no cadastro de espécies, garantindo que o sistema rejeite valores inválidos.",
			createdAt = "30/06/2025",
			sprint =3)
	@Clean({"Especie:1234567890"})
	public void testCodigoMapaInvalido() {
		LOGGER.trace("Tenta cadastrar espécie com código MAPA invalido.");
		EspecieForm form = TestUtils.fromJson(EspecieForm.class, FILE_PATH + "create.json");
		form.setCodigoMapa("1234");

		openMenu(view, Menu.ESPECIE);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);

		view.click(Botao.ADICIONAR);
		view.assertDialogMessageContains("Por favor, verifique os campos do formulário");
	}
}
