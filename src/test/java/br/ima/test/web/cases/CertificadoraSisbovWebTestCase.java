package br.ima.test.web.cases;

import br.ima.test.api.cases.PessoaFisicaAPITestCase;
import br.ima.test.api.cases.PessoaJuridicaAPITestCase;
import br.ima.test.api.cases.ProfissionalAnimalAPITestCase;
import br.ima.test.web.Botao;
import br.ima.test.web.IMAFrontEnd;
import br.ima.test.web.IMAWebTestCase;
import br.ima.test.web.Menu;
import br.zettalenium.test.core.TestUtils;
import br.zettalenium.test.core.db.Clean;
import br.zettalenium.test.core.db.SQL;
import br.zettalenium.test.core.documentation.ZettaTest;
import br.zettalenium.test.core.web.ZettaAssertions;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONObject;
import org.testng.annotations.Test;
import lombok.Builder;

import java.util.List;

public class CertificadoraSisbovWebTestCase extends IMAWebTestCase {
	private static final Logger LOGGER = LogManager.getLogger(CertificadoraSisbovWebTestCase.class);
	private static final String FILE_PATH = "certificadorasisbov/";

	@Builder(toBuilder = true)
	public static class CertificadoraForm {
		private InformacoesBasicasForm informacoesBasicasForm;
		private EnderecoForm enderecoForm;
		private ProprietarioForm proprietarioForm;
		private ProprietarioForm responsavelForm;
		private ProprietarioForm certificadoraEscritorioForm;
		private List<AnexoForm> anexoFormList;
		private Boolean certificadoraEscritorio;

		public CertificadoraSearchForm toSearchForm() {
			return CertificadoraSearchForm.builder()
					.nome(this.informacoesBasicasForm.nome)
					.proprietarioForm(this.proprietarioForm)
					.responsavelForm(this.responsavelForm)
					.statusCertificadora(this.informacoesBasicasForm.situacaoCertificadora)
					.situacao(this.informacoesBasicasForm.situacao).build();
		}

		@Builder
		public static class InformacoesBasicasForm {
			private String nome;
			private String credenciamento;
			private String situacaoCertificadora;
			private String situacao;
		}

		@Builder
		public static class EnderecoForm {
			private String cep;
			private String estado;
			private String municipio;
			private String endereco;
			private String numero;
			private String bairro;
			private String complemento;
		}
	}

	@Builder
	public static class CertificadoraSearchForm {
		ProprietarioForm proprietarioForm;
		ProprietarioForm responsavelForm;
		private String nome;
		private String statusCertificadora;
		private String estado;
		private String situacao;
		private String municipio;
	}


	public static void create(final IMAFrontEnd view, final CertificadoraForm form) {
		LOGGER.trace("Criando nova Certificadora.");
		openMenu(view, Menu.CERTIFICADORA_SISBOV);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);

		view.click(Botao.ADICIONAR);
		view.assertMessageContains("Certificadora adicionada com sucesso");

		checkOnDataBase(form);
	}


	public static void checkOnDataBase(CertificadoraForm form) {
		LOGGER.trace("Verificando dados da certificadora no banco de dados.");
		ZettaAssertions.assertResultInDBMS(
				new SQL("certificadorasisbov-check.sql").addParam("cnpj", form.proprietarioForm.getDocumentoProprietario()),
				form.informacoesBasicasForm.nome,
				form.informacoesBasicasForm.credenciamento,
				TestUtils.removeAccentsAndToUpper(form.informacoesBasicasForm.situacaoCertificadora),
				form.informacoesBasicasForm.situacao.toUpperCase(),
				form.proprietarioForm.getDocumentoProprietario(),
				form.proprietarioForm.getNomeProprietario()
		);
	}


	public static void find(final IMAFrontEnd view, final CertificadoraSearchForm searchForm) {
		LOGGER.trace("Buscando Certificadora e preenchendo formulário de busca.");
		openMenu(view, Menu.CERTIFICADORA_SISBOV);
		view.click(Botao.FILTRAR);
		view.fill("search-input", searchForm.nome);

		fillModalByNome(view, "proprietario-button", searchForm.proprietarioForm);
		fillModalByNome(view, "responsavel-tecnico-button", searchForm.responsavelForm);
		view.fill("status-certificadora-select", searchForm.statusCertificadora);
		view.fill("estado-select", searchForm.estado);
		view.fill("municipio-input", searchForm.municipio);
		view.fill("situacao-select", searchForm.situacao);
		view.click("pesquisar-button");

		LOGGER.trace("Validando resultado da busca de certificadora na tabela.");
		view.assertListSizeOnResultTable(1);
		view.assertResultsOnResultTable(
				Pair.of("Proprietário", String.format("%s - %s", TestUtils.formatCnpjWithMask(searchForm.proprietarioForm.getDocumentoProprietario()), searchForm.proprietarioForm.getNomeProprietario())),
				Pair.of("Responsável Técnico", String.format("%s - %s", TestUtils.formatCpfWithMask(searchForm.responsavelForm.getDocumentoProprietario()), searchForm.responsavelForm.getNomeProprietario())),
				Pair.of("Status da Certificadora", searchForm.statusCertificadora),
				Pair.of("Munícipio - UF", searchForm.municipio),
				Pair.of("Situação", searchForm.situacao));
	}


	public static void putOnEditMode(final IMAFrontEnd view, final CertificadoraSearchForm searchForm) {
		LOGGER.trace("Colocando Certificadora em modo de edição.");
		find(view, searchForm);

		LOGGER.trace("Selecionando certificadora na tabela de resultados para edição.");
		view.selectOnResultTable(
				Pair.of("Proprietário", String.format("%s - %s", TestUtils.formatCnpjWithMask(searchForm.proprietarioForm.getDocumentoProprietario()), searchForm.proprietarioForm.getNomeProprietario())),
				Pair.of("Responsável Técnico", String.format("%s - %s", TestUtils.formatCpfWithMask(searchForm.responsavelForm.getDocumentoProprietario()), searchForm.responsavelForm.getNomeProprietario())),
				Pair.of("Status da Certificadora", searchForm.statusCertificadora),
				Pair.of("Situação", searchForm.situacao)
		);

		view.assertFieldValue("nome-certificadora-input", searchForm.nome);
	}


	public static void fillForm(final IMAFrontEnd view, final CertificadoraForm form) {
		LOGGER.trace("Preenchendo formulário de informações básicas de certificadora.");
		if (form.informacoesBasicasForm != null) {
			view.fill("nome-certificadora-input", form.informacoesBasicasForm.nome);
			view.fill("credenciamento-input", form.informacoesBasicasForm.credenciamento);
			view.fill("status-certificadora-select", form.informacoesBasicasForm.situacaoCertificadora);
		}

		LOGGER.trace("Preenchendo modal de proprietário.");
		if (form.proprietarioForm != null) {
			fillModalByNome(view, "nome-proprietario-button-0", form.proprietarioForm);
		}

		LOGGER.trace("Preenchendo o modal de Certificadora Escritório.");
		if (form.certificadoraEscritorioForm != null && Boolean.TRUE.equals(form.certificadoraEscritorio)) {
			view.fill("possui-certificadora-radio", TestUtils.toSimNao(form.certificadoraEscritorio));
			fillModalByNome(view, "nome-certificadora-button-0", form.certificadoraEscritorioForm);
		}

		LOGGER.trace("Preenchendo modal de responsável técnico.");
		if (form.responsavelForm != null) {
			fillModalByNome(view, "nome-responsavel-button-0", form.responsavelForm);
		}

		LOGGER.trace("Preenchendo os anexos do formulário.");
		fillAnexoForm(view, form.anexoFormList);
	}


	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinicius Pereira",
			description = "Verifica o fluxo de criação e edição de uma certificadora SISBOV quando os dados básicos são alterados e a atualização é concluída com sucesso.",
			createdAt = "10/12/2025",
			sprint = 10,
			cards = {3105, 3106, 3107, 3108, 3128, 3136, 3162, 3170, 3172, 3173, 3276})
	@Clean({"CertificadoraSisbov:91900830000120",
			"ProfissionalAreaAnimal:85215246840",
			"PessoaFisica:85215246840",
			"PessoaJuridica:91900830000120"})
	public void testFluxoSimples() {
		LOGGER.trace("Salva uma nova Pessoa Física para ser vinculada à Pessoa Jurídica.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva uma nova Pessoa Jurídica");
		PessoaJuridicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pj1.json"),
				Pair.of("representanteLegalList[0].pessoaFisica.id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Salva um novo Profissional de Área Animal.");
		ProfissionalAnimalAPITestCase.novo(TestUtils.jsonFromFile(ProfissionalAnimalAPITestCase.FILE_PATH + "create.json"),
				Pair.of("pessoaFisica.id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Cadastra uma nova certificadora.");
		CertificadoraForm createForm = TestUtils.fromJson(CertificadoraForm.class, FILE_PATH + "create.json");
		create(view, createForm);

		LOGGER.trace("Coloca a nova certificadora em modo de edição e preenche alguns campos.");
		putOnEditMode(view, createForm.toSearchForm());
		view.fill("credenciamento-input", "20268899");
		view.fill("observacao-textarea", "Certificadora atualizada via teste automatizado");

		LOGGER.trace("Finaliza a edição e valida mensagem de sucesso.");
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Certificadora SISBOV atualizada com sucesso");
	}

	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinicius Pereira",
			description = "Verifica a validação de unicidade ao tentar cadastrar uma certificadora já existente para a mesma pessoa jurídica.",
			createdAt = "11/12/2025",
			sprint = 10)
	@Clean({"CertificadoraSisbov:91900830000120",
			"ProfissionalAreaAnimal:85215246840",
			"PessoaFisica:85215246840",
			"PessoaJuridica:91900830000120"})
	public void testValidacaoUnicidade() {
		LOGGER.trace("Salva uma nova pessoa física para ser vinculada à pessoa jurídica");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva uma nova Pessoa Jurídica");
		PessoaJuridicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pj1.json"),
				Pair.of("representanteLegalList[0].pessoaFisica.id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Salva um novo Profissional de Área Animal.");
		ProfissionalAnimalAPITestCase.novo(TestUtils.jsonFromFile(ProfissionalAnimalAPITestCase.FILE_PATH + "create.json"),
				Pair.of("pessoaFisica.id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Cadastra uma nova Certificadora.");
		CertificadoraForm form = TestUtils.fromJson(CertificadoraForm.class, FILE_PATH + "create.json");
		create(view, form);

		openMenu(view, Menu.CERTIFICADORA_SISBOV);
		view.click(Botao.ADICIONAR_NOVO);

		LOGGER.trace("Tenta cadastrar novamente a mesma certificadora para validar regra de unicidade.");
		fillForm(view, form);
		view.click(Botao.ADICIONAR);

		view.assertDialogMessageContains("Já existe uma certificadora SISBOV cadastrada para a pessoa jurídica");
	}

	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinicius Pereira",
			description = "Verifica a alteração da situação da certificadora de Ativo para Inativo quando a entidade é desativada e a atualização é registrada com sucesso.",
			createdAt = "11/12/2025",
			sprint = 10)
	@Clean({"CertificadoraSisbov:91900830000120",
			"ProfissionalAreaAnimal:85215246840",
			"PessoaFisica:85215246840",
			"PessoaJuridica:91900830000120"})
	public void testAlteracaoSituacao() {
		LOGGER.trace("Salva uma nova pessoa física para ser vinculada à pessoa jurídica");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva uma nova Pessoa Jurídica");
		PessoaJuridicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pj1.json"),
				Pair.of("representanteLegalList[0].pessoaFisica.id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Salva um novo profissional de Área Animal.");
		ProfissionalAnimalAPITestCase.novo(TestUtils.jsonFromFile(ProfissionalAnimalAPITestCase.FILE_PATH + "create.json"),
				Pair.of("pessoaFisica.id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Cadastra uma nova certificadora.");
		CertificadoraForm form = TestUtils.fromJson(CertificadoraForm.class, FILE_PATH + "create.json");
		create(view, form);

		CertificadoraSearchForm searchForm = form.toSearchForm();
		putOnEditMode(view, searchForm);

		LOGGER.trace("Desativa a certificadora e valida mensagem de sucesso.");
		this.disableEntity(view);
		view.assertDialogMessageContains("Certificadora SISBOV atualizada com sucesso");

		LOGGER.trace("Confirma no banco que a situação foi alterada para Inativo.");
		form.informacoesBasicasForm.situacao = "Inativo";
		checkOnDataBase(form);
	}


	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinicius Pereira",
			description = "Verifica o cadastro de uma certificadora como escritório quando já existe uma certificadora principal.",
			createdAt = "11/12/2025",
			sprint = 10)
	@Clean({"CertificadoraSisbov:20308900000108",
			"CertificadoraSisbov:91900830000120",
			"ProfissionalAreaAnimal:85215246840",
			"PessoaFisica:85215246840",
			"PessoaJuridica:91900830000120",
			"PessoaJuridica:20308900000108"})
	public void testCadastroEscritorioCertificadora() {
		LOGGER.trace("Salva uma nova Pessoa Física para ser vinculada à Pessoa jurídica");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva uma nova Pessoa Jurídica");
		PessoaJuridicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pj1.json"),
				Pair.of("representanteLegalList[0].pessoaFisica.id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Salva uma segunda Pessoa Jurídica que será vinculada ao escritório.");
		PessoaJuridicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pj2.json"),
				Pair.of("representanteLegalList[0].pessoaFisica.id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Salva um novo Profissional de Área Animal.");
		ProfissionalAnimalAPITestCase.novo(TestUtils.jsonFromFile(ProfissionalAnimalAPITestCase.FILE_PATH + "create.json"),
				Pair.of("pessoaFisica.id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Cadastra uma nova Certificadora.");
		CertificadoraForm createForm = TestUtils.fromJson(CertificadoraForm.class, FILE_PATH + "create.json");
		create(view, createForm);

		LOGGER.trace("Cadastra uma segunda Certificadora marcada como escritório e vinculada à primeira.");
		CertificadoraForm createEscritorioForm = TestUtils.fromJson(CertificadoraForm.class, FILE_PATH + "create-escritorio-certificadora.json");
		openMenu(view, Menu.CERTIFICADORA_SISBOV);
		view.click(Botao.ADICIONAR_NOVO);
		fillForm(view, createEscritorioForm);

		view.click(Botao.ADICIONAR);
		view.assertMessageContains("Certificadora adicionada com sucesso");
	}
}