package br.ima.test.web.cases;

import static br.zettalenium.test.core.BasicRest.get;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.LocalDate;
import java.util.List;

import br.ima.test.api.cases.*;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONObject;
import org.testng.annotations.Test;

import br.ima.test.db.Consultas;
import br.ima.test.util.EstadoEnum;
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

public class ExploracaoPecuariaWebTestCase extends IMAWebTestCase {
	private static final Logger LOGGER = LogManager.getLogger(ExploracaoPecuariaWebTestCase.class);
	private static final String FILE_PATH = "exploracaopecuaria/";

	public static class ExploracaoPecuariaForm {
		private EstabelecimentoAgropecuarioForm estabelecimentoAgropecuarioForm;
		private InformacoesdeAreaForm informacoesdeAreaForm;
		private List<ProdutorForm> produtorFormList;
		private ContratodeVinculoForm contratodeVinculoForm;
		private EspecieForm especieForm;
		private SubExploracaoForm subExploracaoForm;
		private Localizacao localizacaoForm;
		private String nomeAnexo;
		private String status;

		public ExploracaoPecuariaSearchForm toSearchForm() {
			return ExploracaoPecuariaSearchForm.builder()
					.nomeEstabelecimento(this.estabelecimentoAgropecuarioForm.nomeEstabelecimento)
					.produtorForm(this.produtorFormList.get(0))
					.localizacao(this.localizacaoForm)
					.especieForm(this.especieForm)
					.status(this.status)
					.build();
		}

		public static class EstabelecimentoAgropecuarioForm {
			private String nomeEstabelecimento;
			private String codigoEstabelecimento;
		}

		public static class InformacoesdeAreaForm {
			private String unidadeMedida;
			private Double areaUtil;
		}

		public static class ProdutorForm {
			private String tipoProdutor;
			private ProprietarioForm proprietarioForm;
		}

		public static class ContratodeVinculoForm {
			private String nomeContrato;
			private String descricaoContrato;
			private Boolean possuiVencimento;
			private LocalDate dataVencimentoContrato;
		}

		public static class EspecieForm {
			private String especie;
			private String grupoEspecie;
			private String codigoMapa;
		}

		public static class SubExploracaoForm {
			private Boolean possuiExploracao;
			private String exploracaoPai;
		}

		public static class Localizacao {
			private String municipio;
			private EstadoEnum estado;
		}
	}

	@Builder
	public static class ExploracaoPecuariaSearchForm {
		private String nomeEstabelecimento;
		private ExploracaoPecuariaForm.ProdutorForm produtorForm;
		private ExploracaoPecuariaForm.Localizacao localizacao;
		private ExploracaoPecuariaForm.EspecieForm especieForm;
		private String status;
	}

	private static void createCommonSetup() {
		LOGGER.trace("Salva uma nova pessoa física.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva uma nova pessoa jurídica.");
		JSONObject pessoaJuridicaCreate = PessoaJuridicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaJuridicaAPITestCase.FILE_PATH + "create.json"),
				Pair.of("representanteLegalList[0].pessoaFisica", pessoaFisicaCreate));

		LOGGER.trace("Salva um novo estabelecimento agropecuário.");
		EstabelecimentoAgropecuarioAPITestCase.novo(TestUtils.jsonFromFile(EstabelecimentoAgropecuarioAPITestCase.FILE_PATH + "create.json"),
				Pair.of("pessoaList[0]", pessoaFisicaCreate),
				Pair.of("pessoaList[1]", pessoaJuridicaCreate)
		);

		LOGGER.trace("Salva uma nova espécie.");
		EspecieAPITestCase.novo(TestUtils.jsonFromFile("especie/create-especie-exploracao.json"));
	}

	private static String gerarCodigoIma(ExploracaoPecuariaForm form) {
		Long idExploracao = Consultas.obterIdExploracaoPecuariaPeloCampoMapa(form.especieForm.codigoMapa);
		if (idExploracao == null) {
			throw new IllegalStateException("Exploração pecuária não encontrada para o código MAPA informado");
		}

		String codigoEstabelecimento = EstabelecimentoAgropecuarioAPITestCase.pegarCodigoIma(form.estabelecimentoAgropecuarioForm.nomeEstabelecimento);
		if (codigoEstabelecimento == null) {
			throw new IllegalStateException("Código IMA do estabelecimento não encontrado");
		}
		return codigoEstabelecimento + String.format("%04d", idExploracao);
	}

	public static void find(final IMAFrontEnd view, final ExploracaoPecuariaSearchForm form) {
		LOGGER.trace("Buscando uma nova exploração pecuária.");
		openMenu(view, Menu.EXPLORACAO_PECUARIA);

		view.click("filter-button");
		view.fill("search-input", form.nomeEstabelecimento);

		fillModalByNome(view,"produtor-button", form.produtorForm.proprietarioForm);
		view.fill("municipio-input", form.localizacao.municipio);

		view.click("especie-button");
		view.fill("modal-search-input", form.especieForm.especie);
		view.click("modal-search-icon");
		view.selectOnModalTable(Pair.of("ESPECIE", form.especieForm.especie));
		view.click(Botao.CONFIRMAR);

		view.fill("situacao-select", form.status);
		view.click("pesquisar-button");

		view.assertListSizeOnResultTable(1);

		view.assertResultsOnResultTable(
				Pair.of("Produtores", String.format("%s - %s", TestUtils.formatCpfWithMask(form.produtorForm.proprietarioForm.getDocumentoProprietario()), form.produtorForm.proprietarioForm.getNomeProprietario())),
				Pair.of("Grupo - Espécie", String.format("%s - %s", form.especieForm.grupoEspecie, form.especieForm.especie)),
				Pair.of("Município-UF", String.format("%s - %s", form.localizacao.municipio, form.localizacao.estado.getSigla())),
				Pair.of("Situação", form.status)
		);
	}

	public static void create(final IMAFrontEnd view, final ExploracaoPecuariaForm form) {
		LOGGER.trace("Criando uma nova exploração pecuária.");
		openMenu(view, Menu.EXPLORACAO_PECUARIA);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);

		view.click(Botao.ADICIONAR);
		view.assertMessageContains("Exploração Pecuária adicionada com sucesso");

		LOGGER.trace("Fechando a modal para entrar em análise.");
		view.click(Botao.CANCELAR);

		LOGGER.trace("Faz a validação no banco de dados.");
		checkOnDatabase(form);
	}

	public static void fillForm(final IMAFrontEnd view, final ExploracaoPecuariaForm form) {
		if (form.estabelecimentoAgropecuarioForm != null) {
			LOGGER.trace("Preenchendo o modal de estabelecimento.");
			view.click("nome-estabelecimento-button-0");
			fillModalForm(view, "NOME", form.estabelecimentoAgropecuarioForm.nomeEstabelecimento);
		}

		if (form.informacoesdeAreaForm.unidadeMedida != null) {
			LOGGER.trace("Preenchendo os campos de Informações de Área.");
			view.fill("unidade-medida-select", form.informacoesdeAreaForm.unidadeMedida);
			view.fill("area-util-exploracao-input", String.valueOf(form.informacoesdeAreaForm.areaUtil));
		}

		if (form.produtorFormList != null) {
			LOGGER.trace("Preenchendo o modal de Produtor.");
			for (int i = 0; i < form.produtorFormList.size(); i++) {
				view.fill(String.format("tipo-produtor-select-%d", i), form.produtorFormList.get(i).tipoProdutor);
				fillModalByNome(view,(String.format("nome-produtor-button-%d", i)), form.produtorFormList.get(i).proprietarioForm);
			}
			if (checkTipoProdutor(form.produtorFormList) && form.contratodeVinculoForm != null) {
				LOGGER.trace("Preenchendo o modal de Contrato de vínculo se o Produtor não for do tipo Proprietário.");
				view.fill("contrato-de-vinculo-input-0", TestUtils.getMultiPartFile(form.contratodeVinculoForm.nomeContrato).getAbsoluteFile());
				view.fill("descricao-input-0", form.contratodeVinculoForm.descricaoContrato);
				view.fill("possui-contrato", TestUtils.toSimNao(form.contratodeVinculoForm.possuiVencimento));
				if (Boolean.TRUE.equals(form.contratodeVinculoForm.possuiVencimento)) {
					view.fill("data-vencimento-input", form.contratodeVinculoForm.dataVencimentoContrato);
				}
			}
		}

		if (form.especieForm != null) {
			LOGGER.trace("Preenchendo o modal de espécie.");
			view.click("nome-especie-button-0");
			fillModalForm(view, "ESPÉCIE", form.especieForm.especie);
		}

		if (form.subExploracaoForm != null) {
			LOGGER.trace("Preenchedo os campos de sub exploração.");
			view.fill("possui-exploracao-pai-radio", TestUtils.toSimNao(form.subExploracaoForm.possuiExploracao));
			if (Boolean.TRUE.equals(form.subExploracaoForm.possuiExploracao)) {
				view.fill("possui-exploracao-pai-radio", TestUtils.toSimNao(form.subExploracaoForm.possuiExploracao));
				view.click("codigoIma-exploracao-pai-button-0");
				fillModalForm(view, "CÓDIGO", form.subExploracaoForm.exploracaoPai);
			}
		}
	}

	private static boolean checkTipoProdutor(List<ExploracaoPecuariaForm.ProdutorForm> produtorFormList) {
		if (produtorFormList == null || produtorFormList.isEmpty()) {
			return false;
		}
		for (ExploracaoPecuariaForm.ProdutorForm produtor : produtorFormList) {
			if (!"Proprietário".equals(produtor.tipoProdutor)) {
				return true;
			}
		}
		return false;
	}

	public static void putOnEditMode(final IMAFrontEnd view, final ExploracaoPecuariaSearchForm form) {
		LOGGER.trace("Editando uma nova exploração pecuária.");
		find(view, form);
		view.selectOnResultTable(
				Pair.of("Produtores", String.format("%s - %s", TestUtils.formatCpfWithMask(form.produtorForm.proprietarioForm.getDocumentoProprietario()), form.produtorForm.proprietarioForm.getNomeProprietario())),
				Pair.of("Grupo - Espécie", String.format("%s - %s", form.especieForm.grupoEspecie, form.especieForm.especie)),
				Pair.of("Município-UF", String.format("%s - %s", form.localizacao.municipio, form.localizacao.estado.getSigla())),
				Pair.of("Situação", form.status)
		);
	}

	private static void checkOnDatabase(ExploracaoPecuariaForm form) {
		if (form.especieForm != null) {
			ZettaAssertions.assertResultInDBMS(new SQL("exploracaopecuaria-check.sql").addParam("codigoMapa", form.especieForm.codigoMapa),
					gerarCodigoIma(form),
					TestUtils.removeAccentsAndToUpper(form.status),
					TestUtils.removeAccentsAndToUpper(form.informacoesdeAreaForm.unidadeMedida),
					form.especieForm.especie,
					TestUtils.removeAccentsAndToUpper(form.especieForm.grupoEspecie),
					form.estabelecimentoAgropecuarioForm.nomeEstabelecimento
			);
		}
		if (!form.produtorFormList.isEmpty()) {
			for (int i = 0; i < form.produtorFormList.size(); i++ ) {
				ZettaAssertions.assertResultInDBMS(new SQL("pessoaexploracao-check.sql").addParam("cpf", form.produtorFormList.get(i).proprietarioForm.getDocumentoProprietario()),
						form.produtorFormList.get(i).proprietarioForm.getNomeProprietario(),
						TestUtils.removerTudoNaoNumerico(form.produtorFormList.get(i).proprietarioForm.getDocumentoProprietario())
				);
			}
		}
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Método que cadastra uma nova exploração pecuária, faz a busca, edita e busca novamente para checar os resultados.",
			createdAt = "14/01/2026",
			sprint = 11,
			cards = {3721, 3725, 3730, 3641, 3746, 3747})
	@Clean({"ExploracaoPecuaria:5300100213",
			"DivisaoMunicipal:DivisaoEstabelecimento",
			"EstabelecimentoAgropecuario:Casa Boa Esperança",
			"PessoaFisica:85215246840",
			"PessoaJuridica:27692911000183",
			"Especie:5300100213"})
	public void testFluxoSimples() {
		LOGGER.trace("Cria as entidades complementares pelo back-end.");
		createCommonSetup();

		LOGGER.trace("Criando nova exploração pecuária");
		ExploracaoPecuariaForm createForm = TestUtils.fromJson(ExploracaoPecuariaForm.class, FILE_PATH + "create.json");

		LOGGER.trace("Submetendo exploração: {}", createForm.estabelecimentoAgropecuarioForm.nomeEstabelecimento);
		create(view, createForm);

		LOGGER.trace("Coloca a exploração recém criada em modo de edição.");
		putOnEditMode(view, createForm.toSearchForm());

		LOGGER.trace("Edita um dos campos da exploração e espera e verifica a mensagem.");
		view.fill("unidade-medida-select", createForm.informacoesdeAreaForm.unidadeMedida);
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Exploração Pecuária atualizada com sucesso");
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Método que tenta fazer o cadastro de uma nova exploração com produtor que não seja do tipo 'Proprietário' sem o contrato e espera erro.",
			createdAt = "14/01/2026",
			sprint = 11,
			cards = {3712, 3723})
	@Clean({"ExploracaoPecuaria:5300100213",
			"DivisaoMunicipal:DivisaoEstabelecimento",
			"EstabelecimentoAgropecuario:Casa Boa Esperança",
			"PessoaFisica:85215246840",
			"PessoaJuridica:27692911000183",
			"Especie:5300100213"})
	public void testContratoVinculo() {
		LOGGER.trace("Cria entidades complementares");
		createCommonSetup();

		LOGGER.trace("Criando nova exploração pecuária.");
		ExploracaoPecuariaForm createForm = TestUtils.fromJson(ExploracaoPecuariaForm.class, FILE_PATH + "create.json");
		createForm.produtorFormList.forEach(produtor -> produtor.tipoProdutor = "Inquilino");
		createForm.contratodeVinculoForm = null;

		LOGGER.trace("Preenche o formulário e espera uma mensagem de erro");
		openMenu(view, Menu.EXPLORACAO_PECUARIA);
		view.click(Botao.ADICIONAR_NOVO);
		fillForm(view, createForm);
		view.click(Botao.ADICIONAR);
		view.assertDialogMessageContains("Por favor, verifique todos os campos obrigatórios do formulário");
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Método que verifica a unicidade de exploração pecuária, assegurando que o sistema impeça cadastros duplicados para o mesmo produtor, espécie e estabelecimento.",
			createdAt = "14/01/2026",
			sprint = 11)
	@Clean({"ExploracaoPecuaria:5300100213",
			"DivisaoMunicipal:DivisaoEstabelecimento",
			"EstabelecimentoAgropecuario:Casa Boa Esperança",
			"PessoaFisica:85215246840",
			"PessoaJuridica:27692911000183",
			"Especie:5300100213"})
	public void testValidacaoUnicidade() {
		LOGGER.trace("Cria as entidades complementares pelo back-end.");
		createCommonSetup();

		LOGGER.trace("Criando nova exploração pecuária.");
		ExploracaoPecuariaForm createForm = TestUtils.fromJson(ExploracaoPecuariaForm.class, FILE_PATH + "create.json");

		LOGGER.trace("Submetendo exploração: {}", createForm.estabelecimentoAgropecuarioForm.nomeEstabelecimento);
		create(view, createForm);

		LOGGER.trace("Preenche novamente o formulário com os mesmos dados e espera uma mensagem de erro.");
		openMenu(view, Menu.EXPLORACAO_PECUARIA);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, createForm);

		view.click(Botao.ADICIONAR);
		view.assertDialogMessageContains(String.format("O produtor '%s' já possui uma exploração pecuária da espécie '%s' para o estabelecimento '%s'",
				createForm.produtorFormList.get(0).proprietarioForm.getNomeProprietario() ,
				createForm.especieForm.especie, createForm.estabelecimentoAgropecuarioForm.nomeEstabelecimento)
		);
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Método que tenta fazer o cadastro de uma nova exploração sem espécie e espera erro.",
			createdAt = "16/01/2026",
			sprint = 11)
	@Clean({"ExploracaoPecuaria:5300100213",
			"DivisaoMunicipal:DivisaoEstabelecimento",
			"EstabelecimentoAgropecuario:Casa Boa Esperança",
			"PessoaFisica:85215246840",
			"PessoaJuridica:27692911000183",
			"Especie:5300100213"})
	public void testValidacaoEspecie() {
		LOGGER.trace("Cria entidades complementares");
		createCommonSetup();

		LOGGER.trace("Criando nova exploração pecuária sem espécie.");
		ExploracaoPecuariaForm createForm = TestUtils.fromJson(ExploracaoPecuariaForm.class, FILE_PATH + "create.json");
		createForm.especieForm = null;

		LOGGER.trace("Preenche o formulário e espera uma mensagem de erro.");
		openMenu(view, Menu.EXPLORACAO_PECUARIA);
		view.click(Botao.ADICIONAR_NOVO);
		fillForm(view, createForm);
		view.click(Botao.ADICIONAR);
		view.assertDialogMessageContains("Por favor, verifique todos os campos obrigatórios do formulário");
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida as regras de vínculo entre exploração pecuária pai e subexploração.",
			createdAt = "27/01/2026",
			sprint = 11,
			cards = {3737, 3902})
	@Clean({"ExploracaoPecuaria:5300100212",
			"DivisaoMunicipal:DivisaoEstabelecimento",
			"EstabelecimentoAgropecuario:Casa Boa Esperança",
			"PessoaFisica:85215246840",
			"PessoaJuridica:27692911000183",
			"Especie:5300100212",
			"Especie:5300100213"})
	public void testValidacaoSubExploracao() {
		LOGGER.trace("Cria uma Exploração Pecuária Pai para ser utilizada como referência de subexploração.");
		JSONObject exploracaoPai = ExploracaoPecuariaAPITestCase.novo(TestUtils.jsonFromFile(FILE_PATH + "create.json"));
		Integer exploracaoPaiId = exploracaoPai.getInt("id");
		assertNotNull(exploracaoPaiId);

		LOGGER.trace("Obtém os dados da Exploração Pai para vinculação na criação da Exploração Filha.");
		JSONObject exploracaoPaiGetResult = get(ExploracaoPecuariaAPITestCase.API_PATH + "/" + exploracaoPaiId, 200, null, JSONObject.class);

		LOGGER.trace("Cria uma Exploração Pecuária Filha vinculada à Exploração Pai existente.");
		ExploracaoPecuariaForm createForm = TestUtils.fromJson(ExploracaoPecuariaForm.class, FILE_PATH + "create-sub-exploracao.json");
		createForm.subExploracaoForm.exploracaoPai = exploracaoPaiGetResult.getJSONObject("estabelecimentoAgropecuario").getString("nomeEstabelecimento");

		LOGGER.trace("Submetendo exploração: {}", createForm.estabelecimentoAgropecuarioForm.nomeEstabelecimento);
		openMenu(view, Menu.EXPLORACAO_PECUARIA);
		view.click(Botao.ADICIONAR_NOVO);
		fillForm(view, createForm);

		view.click(Botao.ADICIONAR);
		view.assertMessageContains("Exploração Pecuária adicionada com sucesso");

		LOGGER.trace("Coloca a Exploração filha em modo de edição.");
		putOnEditMode(view, createForm.toSearchForm());

		LOGGER.trace("Valida que a Exploração Filha deve ter a mesma espécie da Exploração Pai.");
		view.click("nome-especie-button-0");
		fillModalForm(view, "ESPÉCIE", EspecieAPITestCase.novo(TestUtils.jsonFromFile(EspecieAPITestCase.FILE_PATH + "create-especie-exploracao.json")).getString("nomeEspecie"));
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Exploração pecuária pai e exploração filha não podem ser a mesma");

		LOGGER.trace("Restaura a espécie original da Exploração Filha e finaliza a edição com sucesso.");
		view.click("nome-especie-button-0");
		fillModalForm(view, "ESPÉCIE", createForm.especieForm.especie);
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Exploração Pecuária atualizada com sucesso");
	}
}
