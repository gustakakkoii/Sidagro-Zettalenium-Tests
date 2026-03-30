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
import br.zettalenium.util.ZettaUtils;
import lombok.Builder;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONObject;
import org.testng.annotations.Test;

import java.util.Date;
import java.util.List;

public class EstabelecimentoAgroindustrialPovWebTestCase extends IMAWebTestCase {
	private static final Logger LOGGER = LogManager.getLogger(EstabelecimentoAgroindustrialPovWebTestCase.class);
	private static final String FILE_PATH = "estabelecimentoagroindustrialpov/";

	@Builder(toBuilder = true)
	public static class EstabelecimentoAgroIndustrialPovForm {
		private InformacoesBasicasForm informacoesBasicasForm;
		private List<ProprietarioForm> proprietarioFormList;
		private InspecaoForm inspecaoForm;
		private List<String> nomeProdutoList;
		private String nomeResponsavelTecnico;
		private EstabelecimentoAgropecuarioForm estabelecimentoAgropecuarioForm;
		private InformacoesEnderecoForm informacoesEnderecoForm;
		private InformacoesContatoForm informacoesContatoForm;
		private List<AnexoForm> anexoFormList;
		private String situacao;

		public static class InformacoesBasicasForm {
			private String nomeEstabelecimentoAgroindustrial;
			private Boolean possuiInsencaoInscricaoEstadual;
			private String numeroInscricaoEstadual;
		}

		public static class InspecaoForm {
			private String numeroRegistroFederal;
			private Date dataVencimentoRegistro;
			private Boolean produtorFabricanteCheckBox;
			private Boolean padronizador;
			private Boolean envasilhador;
			private Boolean atacadista;
			private Boolean exportador;
			private Boolean importador;
			private Boolean comercio;
			private Boolean outro;
		}

		public static class EstabelecimentoAgropecuarioForm {
			private Boolean possuiEstabelecimentoAgropecuario;
			private Boolean mesmaGeolocalizacao;
			private String nomeEstabelecimentoAgropecuario;
		}

		public static class InformacoesContatoForm {
			private Boolean utilizarContatoDeProprietarios;
			private List<String> proprietarioList;
			private String email;
			private String telefone;
		}

		public EstabelecimentoAgroindustrialPovSearchForm toSearchForm() {
			return EstabelecimentoAgroindustrialPovSearchForm.builder()
					.nomeEstabelecimentoAgroindustrial(this.informacoesBasicasForm.nomeEstabelecimentoAgroindustrial)
					.numeroRegistroFederal(this.inspecaoForm.numeroRegistroFederal)
					.proprietarioForm(this.proprietarioFormList.get(0))
					.situacao(this.situacao)
					.build();
		}
	}

	@Builder
	public static class EstabelecimentoAgroindustrialPovSearchForm {
		private String nomeEstabelecimentoAgroindustrial;
		private String numeroRegistroFederal;
		private ProprietarioForm proprietarioForm;
		private String situacao;
	}

	public static void fillForm(IMAFrontEnd view, EstabelecimentoAgroIndustrialPovForm form) {
		if (form.informacoesBasicasForm != null) {
			LOGGER.trace("Preenchendo formulário de informações básicas.");
			view.fill("nome-comercial-input", form.informacoesBasicasForm.nomeEstabelecimentoAgroindustrial);
			view.fill("possui-insencao-radio", TestUtils.toSimNao(form.informacoesBasicasForm.possuiInsencaoInscricaoEstadual));
			if (Boolean.FALSE.equals(form.informacoesBasicasForm.possuiInsencaoInscricaoEstadual)) {
				view.fill("numero-inscricao-input", form.informacoesBasicasForm.numeroInscricaoEstadual);
			}
		}

		if (!form.proprietarioFormList.isEmpty()) {
			LOGGER.trace("Preenchendo formulário de proprietários.");
			for (int i = 0; i < form.proprietarioFormList.size(); i++) {
				fillModalByNome(view, String.format("proprietario-nome-btn-%d", i), form.proprietarioFormList.get(i));
			}
		}

		if (form.inspecaoForm != null) {
			LOGGER.trace("Preenchendo formulário de inspeção.");
			view.fill("numero-registro-input", form.inspecaoForm.numeroRegistroFederal);
			view.fill("data-vencimento-input", ZettaUtils.formatarDataHoraBr(form.inspecaoForm.dataVencimentoRegistro));
			view.fill("produtor-fabricante-checkbox-input", form.inspecaoForm.produtorFabricanteCheckBox);
			view.fill("envasilhador-engarrafador-checkbox-input", form.inspecaoForm.envasilhador);
			view.fill("atacadista-checkbox-input", form.inspecaoForm.atacadista);
			view.fill("importador-checkbox-input", form.inspecaoForm.importador);
			view.fill("comercio-checkbox-input", form.inspecaoForm.comercio);
			view.fill("outro-checkbox-input", form.inspecaoForm.outro);
		}

		if (!form.nomeProdutoList.isEmpty()) {
			LOGGER.trace("Preenchendo formulário de produtos.");
			for (int i = 0; i < form.nomeProdutoList.size(); i++) {
				view.click(String.format("produto-nome-btn-%d",i));
				fillModalForm(view, "NOME", form.nomeProdutoList.get(i));

				if (i < form.nomeProdutoList.size() - 1) {
					LOGGER.trace("Caso não seja o último produto, clica no botão para adicionar novo.");
					view.click("adicionar-produto-button");
				}
			}
		}

		if (form.nomeResponsavelTecnico != null) {
			LOGGER.trace("Preenchendo formulário de responsável técnico.");
			view.click("adicionar-responsavel-tecnico-button");
			view.click("nome-responsavel-button");
			fillModalForm(view, "NOME", form.nomeResponsavelTecnico);
		}

		if (form.estabelecimentoAgropecuarioForm != null) {
			LOGGER.trace("Preenchendo formulário de estabelecimento agropecuário.");
			view.fill("estabelecimento-agroindustrial-radio", TestUtils.toSimNao(form.estabelecimentoAgropecuarioForm.possuiEstabelecimentoAgropecuario));
			if (Boolean.TRUE.equals(form.estabelecimentoAgropecuarioForm.possuiEstabelecimentoAgropecuario)) {
				view.click("estabelecimento-agropecuario-btn");
				fillModalForm(view, "NOME", form.estabelecimentoAgropecuarioForm.nomeEstabelecimentoAgropecuario);
				view.fill("mesma-geolocalização-radio", TestUtils.toSimNao(form.estabelecimentoAgropecuarioForm.mesmaGeolocalizacao));
			}
		}

		if (form.informacoesEnderecoForm != null) {
			fillEnderecoForm(view, form.informacoesEnderecoForm);
		}

		if (form.informacoesContatoForm != null){
			LOGGER.trace("Preenchendo formulário de informações de contato.");
			view.fill("contato-proprietario-radio", TestUtils.toSimNao(form.informacoesContatoForm.utilizarContatoDeProprietarios));
			if (Boolean.TRUE.equals(form.informacoesContatoForm.utilizarContatoDeProprietarios)) {
				view.click("buscar-contato-button");
				view.selectOnContactTable("nome-contato-proprietario-table", form.proprietarioFormList.get(0).getNomeProprietario());
				view.click("confirmar-button");
			} else {
				view.fill("email-contato-input-obrigatorio-0", form.informacoesContatoForm.email);
				view.fill("numero-contato-input-obrigatorio-1", form.informacoesContatoForm.telefone);
			}
		}

		fillAnexoForm(view, form.anexoFormList);
	}

	public static void find(IMAFrontEnd view, EstabelecimentoAgroindustrialPovSearchForm searchForm) {
		LOGGER.trace("Abrindo tela de busca.");
		openMenu(view, Menu.ESTABELECIMENTO_AGROINDUSTRIAL_POV);

		LOGGER.trace("Preenchendo filtros de busca.");
		view.fill("search-input", searchForm.nomeEstabelecimentoAgroindustrial);
		view.click("filter-button");
		view.fill("numero-registro-federal-input", searchForm.numeroRegistroFederal);
		view.fill("situacao-select", searchForm.situacao);
		fillModalByNome(view, "proprietario-button", searchForm.proprietarioForm);
		view.click("pesquisar-button");

		LOGGER.trace("Verificando a quantidade de resultados retornados.");
		view.assertListSizeOnResultTable(1);

		view.assertResultsOnResultTable(
				Pair.of("Nome", searchForm.nomeEstabelecimentoAgroindustrial),
				Pair.of("Número do Registro Federal", searchForm.numeroRegistroFederal),
				Pair.of("Proprietários", String.format("%s - %s", TestUtils.formatCpfWithMask(searchForm.proprietarioForm.getDocumentoProprietario()),searchForm.proprietarioForm.getNomeProprietario())),
				Pair.of("Situação", searchForm.situacao)
		);
	}

	public static void putOnEditMode(final IMAFrontEnd view, final EstabelecimentoAgroindustrialPovSearchForm searchForm) {
		LOGGER.trace("Entrando em modo de edição.");
		find(view, searchForm);

		view.selectOnResultTable(
				Pair.of("Nome", searchForm.nomeEstabelecimentoAgroindustrial),
				Pair.of("Número do Registro Federal", searchForm.numeroRegistroFederal),
				Pair.of("Proprietários", String.format("%s - %s", TestUtils.formatCpfWithMask(searchForm.proprietarioForm.getDocumentoProprietario()),searchForm.proprietarioForm.getNomeProprietario())),
				Pair.of("Situação", searchForm.situacao)
		);

		view.assertFieldValueContains("proprietario-nome-btn-0", searchForm.proprietarioForm.getNomeProprietario());
	}

	private static void createCommonSetup() {
		LOGGER.trace("Salva uma nova Pessoa Física.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva uma nova Unidade Administrativa para ser vinculada ao Profissional.");
		JSONObject unidadeAdministrativaCreate = UnidadeAdministrativaAPITestCase.novo(TestUtils.jsonFromFile(UnidadeAdministrativaAPITestCase.FILE_PATH + "create-coordenadoria.json"));

		LOGGER.trace("Salva uma nova Praga que será vinculada ao Profissional Vegetal.");
		JSONObject pragaCreate = PragaAPITestCase.novo(TestUtils.jsonFromFile(PragaAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Salva uma nova Unidade de Medida.");
		JSONObject unidadeMedidaCreate = UnidadeMedidaAPITestCase.novo(TestUtils.jsonFromFile(UnidadeMedidaAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Salva um novo Produto de origem vegetal.");
		ProdutoAPITestCase.novo(TestUtils.jsonFromFile(ProdutoAPITestCase.FILE_PATH + "create-vegetal.json"),
				Pair.of("unidadeMedida.id", unidadeMedidaCreate.getInt("id"))
		);

		LOGGER.trace("Salva um novo Estabelecimento Agropecuário.");
		EstabelecimentoAgropecuarioAPITestCase.novo(TestUtils.jsonFromFile(EstabelecimentoAgropecuarioAPITestCase.FILE_PATH + "create.json"), Pair.of("pessoaList[0]", pessoaFisicaCreate));

		LOGGER.trace("Salva um novo Profissional da Área Vegetal que será vinculado ao Estabelecimento Agroindustrial.");
		ProfissionalVegetalAPITestCase.novo(TestUtils.jsonFromFile(ProfissionalVegetalAPITestCase.FILE_PATH + "create.json"),
				Pair.of("pessoaFisica.id", pessoaFisicaCreate.getInt("id")),
				Pair.of("coordenadoriaRegional.id", unidadeAdministrativaCreate.getInt("id")),
				Pair.of("profissionalAreaVegetalPragaList[0].praga", pragaCreate)
		);
	}

	public static void create(final IMAFrontEnd view, final EstabelecimentoAgroIndustrialPovForm form) {
		LOGGER.trace("Criando uma novo Estabelecimento Agroindustrial POV.");
		openMenu(view, Menu.ESTABELECIMENTO_AGROINDUSTRIAL_POV);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);

		view.click(Botao.ADICIONAR);
		view.assertMessageContains("Estabelecimento Agroindustrial Vegetal Adicionado com Sucesso");
		view.click(Botao.CONFIRMAR);

		LOGGER.trace("Confirma no BD se a criação foi de fato persistida.");
		checkOnDatabase(form);
	}

	private static void checkOnDatabase(EstabelecimentoAgroIndustrialPovForm form) {
		if (form.informacoesBasicasForm != null && form.estabelecimentoAgropecuarioForm != null && form.inspecaoForm != null) {
			ZettaAssertions.assertResultInDBMS(new SQL("estabelecimentoagroindustrialpov-check.sql").addParam("registroFederal", form.inspecaoForm.numeroRegistroFederal),
					form.informacoesBasicasForm.nomeEstabelecimentoAgroindustrial,
					form.informacoesBasicasForm.possuiInsencaoInscricaoEstadual,
					form.informacoesBasicasForm.numeroInscricaoEstadual,
					form.estabelecimentoAgropecuarioForm.possuiEstabelecimentoAgropecuario,
					form.estabelecimentoAgropecuarioForm.mesmaGeolocalizacao,
					form.situacao.toUpperCase()
			);
		}
		if (!form.proprietarioFormList.isEmpty()) {
			for (int i = 0; i < form.proprietarioFormList.size(); i++ ) {
				ZettaAssertions.assertResultInDBMS(new SQL("pessoaagroindustriapov-check.sql").addParam("cpf", form.proprietarioFormList.get(i).getDocumentoProprietario()),
						form.proprietarioFormList.get(i).getNomeProprietario(),
						TestUtils.removerTudoNaoNumerico(form.proprietarioFormList.get(i).getDocumentoProprietario())
				);
			}
		}
		if (!form.nomeProdutoList.isEmpty() && form.inspecaoForm != null) {
			for (int i = 0; i < form.nomeProdutoList.size(); i++ ) {
				ZettaAssertions.assertResultInDBMS(new SQL("produtoagroindustriapov-check.sql").addParam("registroFederal", form.inspecaoForm.numeroRegistroFederal),
						form.nomeProdutoList.get(i)
				);
			}
		}
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Método que cadastra um novo Estabelecimento Agroindustiral Produto Origem Vegetal, faz a busca, edita e busca novamente para checar os resultados.",
			createdAt = "28/02/2026",
			sprint = 12)
	@Clean({"EstabelecimentoAgroIndustrialPOV:RF-2026-0001",
			"ProfissionalAreaVegetal:85215246840",
			"UnidadeAdministrativa:Coordenadoria Regional Itaguara",
			"PessoaFisica:85215246840",
			"EstabelecimentoAgropecuario:Casa Boa Esperança",
			"Praga:ExemplariusPragus",
			"Produto:Alface",
			"UnidadeMedida:Quilograma"})
	public void testFluxoSimples() {
		LOGGER.trace("Cria as entidades complementares pela API.");
		createCommonSetup();

		LOGGER.trace("Criando novo Estabelecimento Agroindustrial POV.");
		EstabelecimentoAgroIndustrialPovForm createForm = TestUtils.fromJson(EstabelecimentoAgroIndustrialPovForm.class, FILE_PATH + "create.json");

		LOGGER.trace("Submetendo estabelecimento: {}", createForm.informacoesBasicasForm.nomeEstabelecimentoAgroindustrial);
		create(view, createForm);

		LOGGER.trace("Coloca a agroindústria recém criada em modo de edição.");
		putOnEditMode(view, createForm.toSearchForm());

		LOGGER.trace("Edita um dos campos da agroindústria e verifica a mensagem.");
		this.disableEntity(view);
		view.assertDialogMessageContains("Estabelecimento Agroindustrial Vegetal atualizado com sucesso");
	}


	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Método que cadastra um novo Estabelecimento Agroindustiral Produto Origem Vegetal na zona RURAL, o altera para zona URBANA e verifica se a alteração foi concluída.",
			createdAt = "28/02/2026",
			sprint = 12,
			cards = {4498})
	@Clean({"EstabelecimentoAgroIndustrialPOV:RF-2026-0001",
			"ProfissionalAreaVegetal:85215246840",
			"UnidadeAdministrativa:Coordenadoria Regional Itaguara",
			"PessoaFisica:85215246840",
			"EstabelecimentoAgropecuario:Casa Boa Esperança",
			"Praga:ExemplariusPragus",
			"Produto:Alface",
			"UnidadeMedida:Quilograma"})
	public void testEdicaoEndereco() {
		LOGGER.trace("Cria as entidades complementares pela API.");
		createCommonSetup();

		LOGGER.trace("Montando payload de criação a partir do JSON create-rural.json.");
		EstabelecimentoAgroIndustrialPovForm createForm = TestUtils.fromJson(EstabelecimentoAgroIndustrialPovForm.class, FILE_PATH + "create-rural.json");

		LOGGER.trace("Submetendo estabelecimento: {}", createForm.informacoesBasicasForm.nomeEstabelecimentoAgroindustrial);
		create(view, createForm);

		LOGGER.trace("Localizando registro recém-criado para edição.");
		putOnEditMode(view, createForm.toSearchForm());

		LOGGER.trace("Altera o endereço de zona rural para urbana.");
		view.fill("endereco-zona-select", "Urbana");
		view.fill("endereco-cep-input", "37200001");
		view.fill("endereco-numero-input", "295");
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Estabelecimento Agroindustrial Vegetal atualizado com sucesso");

		LOGGER.trace("Validando valores persistidos na tela após salvamento.");
		view.assertFieldValueContains("endereco-zona-select","Urbana");
		view.assertFieldValueContains("endereco-estado-select", "Minas Gerais");
		view.assertFieldValueContains("endereco-municipio-input", createForm.informacoesEnderecoForm.getMunicipio());
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida que o campo 'Número de Inscrição Estadual' é exibido quando 'Possui Isenção de Inscrição Estadual?' é definido como 'Não'.",
			createdAt = "04/03/2026",
			sprint = 12)
	public void testExibirCampoInscricaoEstadual() {
		LOGGER.trace("Acessando tela de cadastro de Estabelecimento Agroindustrial POV.");
		IMAWebTestCase.openMenu(view, Menu.ESTABELECIMENTO_AGROINDUSTRIAL_POV);
		view.click(Botao.ADICIONAR_NOVO);

		view.fill("possui-insencao-radio", "Não");
		view.assertElementExists("numero-inscricao-input");

		view.fill("possui-insencao-radio", "Sim");
		view.assertElementNotExists("numero-inscricao-input");
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Verifica que os dados de endereço do estabelecimento são preenchidos automaticamente e permanecem desabilitados ao realizar o vínculo no cadastro.",
			createdAt = "28/02/2026",
			sprint = 12)
	@Clean({"EstabelecimentoAgroIndustrialPOV:RF-2026-0001",
			"ProfissionalAreaVegetal:85215246840",
			"UnidadeAdministrativa:Coordenadoria Regional Itaguara",
			"PessoaFisica:85215246840",
			"EstabelecimentoAgropecuario:Casa Boa Esperança",
			"Praga:ExemplariusPragus",
			"Produto:Alface",
			"UnidadeMedida:Quilograma"})
	public void testPossuiEstabelecimento() {
		LOGGER.trace("Cria as entidades complementares pela API.");
		createCommonSetup();

		LOGGER.trace("Entrando na tela de cadastro e preenchendo os campos do formulário.");
		EstabelecimentoAgroIndustrialPovForm createForm = TestUtils.fromJson(EstabelecimentoAgroIndustrialPovForm.class, FILE_PATH + "create.json");
		IMAWebTestCase.openMenu(view, Menu.ESTABELECIMENTO_AGROINDUSTRIAL_POV);
		view.click(Botao.ADICIONAR_NOVO);
		fillForm(view, createForm);

		LOGGER.trace("Verifica se os campos de Estabelecimento estão preenchidos corretamente e desabilitados");
		view.assertDisabled("endereco-zona-select");
		view.assertFieldValue("endereco-zona-select", "Rural");

		view.assertDisabled("endereco-estado-select");
		view.assertFieldValue("endereco-estado-select", "Minas Gerais");

		view.assertDisabled("endereco-municipio-input");
		view.assertFieldValue("endereco-municipio-input", "Itaguara");

		view.assertDisabled("endereco-endereco-input");
		view.assertFieldValue("endereco-endereco-input", "Estrada da Fazenda Vale Verde");
	}
}