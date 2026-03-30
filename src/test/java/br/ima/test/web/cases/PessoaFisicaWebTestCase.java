package br.ima.test.web.cases;

import java.time.LocalDate;
import java.util.List;

import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.Test;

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

public class PessoaFisicaWebTestCase extends IMAWebTestCase {
	private static final Logger LOGGER = LogManager.getLogger(PessoaFisicaWebTestCase.class);
	protected static final String FILE_PATH = "pessoafisica/";

	@Builder(toBuilder = true)
	public static class PessoaFisicaForm {
		private InformacoesBasicasForm informacoesBasicasForm;
		private EnderecoPostalForm enderecoPostalForm;
		private EnderecoResidencialForm enderecoResidencialForm;
		private PessoaFisicaContato informacoesContatoForm;
		private String situacao;
		private LocalDate dataNascimento;
		private List<RepresentanteLegalForm> representantesLegaisFormList;
		private List<AnexoForm> anexoFormList;

		public PessoaFisicaSearchForm toSearchForm() {
			return PessoaFisicaSearchForm.builder()
					.cpf(this.informacoesBasicasForm.cpf)
					.estado(this.enderecoPostalForm.estado)
					.municipio(this.enderecoPostalForm.municipio)
					.status(this.situacao)
					.build();
		}

		@Builder
		public static class InformacoesBasicasForm {
			private String cpf;
			private String nome;
			private String nomeEsperado;
			private String apelido;
			private LocalDate dataNascimento;
			private String situacaoIndividuo;
			private String estadoCivil;
			private String sexo;
			private String sexoEsperado;
		}

		@Builder
		public static class EnderecoPostalForm {
			private String cep;
			private String estado;
			private String municipio;
			private String endereco;
			private Integer numero;
			private String bairro;
			private String complemento;
			private Boolean enderecoResidencial;
		}

		@Builder
		public static class EnderecoResidencialForm {
			private String zona;
			private String estado;
			private String municipio;
			private String endereco;
		}

		@Builder
		public static class PessoaFisicaContato {
			private String email;
			private String telefone;
			private String obeservacaoTelefone;
		}
	}

	@Builder
	public static class PessoaFisicaSearchForm {
		private String cpf;
		private String estado;
		private String municipio;
		private String status;
	}


	public static void create(final IMAFrontEnd view, final PessoaFisicaForm form) {
		LOGGER.trace("Criando uma nova pessoa física");
		openMenu(view, Menu.PESSOA_FISICA);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);

		view.click(Botao.ADICIONAR);
		view.assertMessageContains("Pessoa Física Adicionada com sucesso");

		LOGGER.trace("Confirma no BD se alteração foi de fato persistida");
		checkOnDatabase(form);
	}


	public static void find(final IMAFrontEnd view, final PessoaFisicaSearchForm form) {
		LOGGER.trace("Buscando uma nova pessoa física");
		openMenu(view, Menu.PESSOA_FISICA);

		view.click(Botao.FILTRAR);

		view.fill("search-input", form.cpf);
		view.fill("estado-select", form.estado);
		view.fill("municipio-input", form.municipio);
		view.fill("situacao-select", form.status);
		view.click("pesquisar-button");

		view.assertListSizeOnResultTable(1);

		view.assertResultsOnResultTable(
				Pair.of("CPF", form.cpf),
				Pair.of("Estado", form.estado),
				Pair.of("Município", form.municipio),
				Pair.of("Situação", form.status));
	}

	public static void putOnEditMode(final IMAFrontEnd view, final PessoaFisicaSearchForm searchForm) {
		LOGGER.trace("Colocando pessoa física em modo de edição");
		find(view, searchForm);

		view.selectOnResultTable(
				Pair.of("CPF", searchForm.cpf),
				Pair.of("Município", searchForm.municipio),
				Pair.of("Situação", searchForm.status)
		);

		view.assertFieldValue("usuario-cpf-input", TestUtils.formatCpfWithMask(searchForm.cpf));
	}

	public static void fillForm(final IMAFrontEnd view, final PessoaFisicaForm form) {
		if(form.informacoesBasicasForm != null) {
			view.fill("usuario-cpf-input", form.informacoesBasicasForm.cpf);
			view.fill("apelido-input", form.informacoesBasicasForm.apelido);
			view.fill("nome-input", form.informacoesBasicasForm.nome);
			view.fill("data-nascimento-pf-input", form.informacoesBasicasForm.dataNascimento);
			view.fill("estado-civil-select", form.informacoesBasicasForm.estadoCivil);
		}

		if (form.enderecoPostalForm != null) {
			view.fill("postal-bairro-input", form.enderecoPostalForm.bairro);
			view.fill("postal-endereco-input", form.enderecoPostalForm.endereco);
			view.fill("postal-numero-input", form.enderecoPostalForm.numero);
			view.fill("postal-complemento-input", form.enderecoPostalForm.complemento);
			view.fill("postal-cep-input", form.enderecoPostalForm.cep);
			view.fill("mesmo-endereco-radio", TestUtils.toSimNao(form.enderecoPostalForm.enderecoResidencial));

			if (!form.enderecoPostalForm.enderecoResidencial && form.enderecoResidencialForm != null ) {
				view.fill("residencial-zona-select", form.enderecoResidencialForm.zona);
				view.fill("residencial-estado-select", form.enderecoResidencialForm.estado);
				view.fill("residencial-municipio-input", form.enderecoResidencialForm.municipio);
				view.fill("residencial-endereco-input", form.enderecoResidencialForm.endereco);
			}
		}

		if (form.representantesLegaisFormList != null) {
			view.click("adicionar-representante-button");
			fillRepresentanteLegalForm(view, form.representantesLegaisFormList);
		}

		if (form.informacoesContatoForm != null) {
			view.fill("email-contato-input-obrigatorio-0", form.informacoesContatoForm.email);
			view.fill("numero-contato-input-obrigatorio-1", form.informacoesContatoForm.telefone);
		}

		fillAnexoForm(view, form.anexoFormList);
	}

	private static void checkOnDatabase(final PessoaFisicaForm form) {
		ZettaAssertions.assertResultInDBMS(
				new SQL("pessoafisica-check.sql").addParam("cpf", TestUtils.removerTudoNaoNumerico(form.informacoesBasicasForm.cpf)),
				form.informacoesBasicasForm.situacaoIndividuo.toUpperCase(),
				form.informacoesBasicasForm.estadoCivil.toUpperCase(),
				form.informacoesBasicasForm.sexoEsperado.toUpperCase(),
				form.informacoesBasicasForm.apelido
		);
		ZettaAssertions.assertResultInDBMS(
				new SQL("usuario-check.sql").addParam("cpf", TestUtils.removerTudoNaoNumerico(form.informacoesBasicasForm.cpf)),
				form.informacoesBasicasForm.nomeEsperado,
				form.informacoesContatoForm.email,
				form.situacao.toUpperCase()
		);
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Valida o fluxo completo de criação, edição e busca de uma Pessoa Física, garantindo que as alterações sejam salvas e exibidas corretamente.",
			createdAt = "31/10/2025",
			sprint = 7,
			cards = {2169, 2186, 2240, 2242, 2258, 2274, 2398, 2454, 2185})
	@Clean({"PessoaFisica:09668406079",
			"PessoaFisica:01234567890"})
	public void testFluxoSimples() {
		LOGGER.trace("Salvando um novo representante legal pelo backend");
		PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(FILE_PATH + "create.json"));

		LOGGER.trace("Criando uma nova nova pessoa física");
		PessoaFisicaForm createForm = TestUtils.fromJson(PessoaFisicaForm.class, FILE_PATH + "create.json");

		LOGGER.trace("Submetendo pessoa física: {}", createForm.informacoesBasicasForm.cpf);
		create(view, createForm);

		LOGGER.trace("Editando Pessoa Fisica");
		putOnEditMode(view, createForm.toSearchForm());
		view.fill("apelido-input", "Apelido Editado");
		view.fill("estado-civil-select", "Divorciado(a)");

		LOGGER.trace("Verifica se dados trazidos automaticamente estão corretos corretamente");
		view.assertFieldValue("cpf-input", TestUtils.formatCpfWithMask(createForm.informacoesBasicasForm.cpf));
		view.assertFieldValue("postal-municipio-input", createForm.enderecoPostalForm.municipio);

		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Pessoa Física atualizada com sucesso");
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida o preenchimento dos campos obrigatórios no cadastro de Pessoa Física, garantindo que erros sejam exibidos quando informações essenciais estiverem ausentes.",
			createdAt = "31/10/2025",
			sprint = 7,
			cards = {2272})
	@Clean({"PessoaFisica:09668406079",
			"PessoaFisica:01234567890"})
	public void testCamposObrigatorios() {
		LOGGER.trace("Salvando um novo representante legal pelo backend");
		PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(FILE_PATH + "create.json"));

		LOGGER.trace("Tenta criar uma pessoa sem o endereço postal e espera que retorne erro.");
		PessoaFisicaForm createForm = TestUtils.fromJson(PessoaFisicaForm.class, FILE_PATH + "create.json");
		PessoaFisicaForm.EnderecoPostalForm enderecoPostalForm = createForm.enderecoPostalForm;
		createForm.enderecoPostalForm = null;
		createForm.representantesLegaisFormList = null;

		openMenu(view, Menu.PESSOA_FISICA);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, createForm);

		view.click(Botao.ADICIONAR);
		view.assertDialogMessageContains("Por favor, verifique os campos do formulário");

		LOGGER.trace("Preenche o campo de endereço, mas tenta fazer o cadastro sem o e-mail e também espera erro.");
		createForm.enderecoPostalForm = enderecoPostalForm;

		fillForm(view, createForm);
		view.clearInput("email-contato-input-obrigatorio-0");

		view.click(Botao.ADICIONAR);
		view.assertDialogMessageContains("Por favor, verifique os campos do formulário");

		LOGGER.trace("Preenche o e-mail e conclui o cadastro.");
		view.fill("email-contato-input-obrigatorio-0", createForm.informacoesContatoForm.email);
		view.click(Botao.ADICIONAR);
		view.assertMessageContains("Pessoa Física Adicionada com sucesso");
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida a restrição de inativação de Pessoa Física vinculada como representante legal de outra pessoa ativa, exibindo a mensagem de erro correspondente.",
			createdAt = "31/10/2025",
			sprint = 7,
			cards = {2241, 2268})
	@Clean({"PessoaFisica:09668406079",
			"PessoaFisica:01234567890"})
	public void testVinculoRepresentanteLegal() {
		LOGGER.trace("Salvando um novo representante legal pelo backend");
		PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(FILE_PATH + "create.json"));

		LOGGER.trace("Cria uma nova nova pessoa física");
		PessoaFisicaForm createForm = TestUtils.fromJson(PessoaFisicaForm.class, FILE_PATH + "create.json");
		PessoaFisicaSearchForm representanteForm = TestUtils.fromJson(PessoaFisicaSearchForm.class, FILE_PATH + "search-representante.json");

		LOGGER.trace("Submetendo pessoa física: {}", createForm.informacoesBasicasForm.cpf);
		create(view, createForm);

		LOGGER.trace("Tenta desativar o representante legal e espera erro");
		putOnEditMode(view, representanteForm);
		view.click(Botao.INATIVAR);
		view.click(Botao.CONFIRMAR);
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Não é possível inativar a Pessoa Física, pois ela está vinculada a um ou mais cadastros de Representante Legal");

		LOGGER.trace("Remove o representante legal");
		putOnEditMode(view, createForm.toSearchForm());
		view.click("remove-representante-button-0");
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Pessoa Física atualizada com sucesso");

		LOGGER.trace("Conclui a inativação do representante legal");
		putOnEditMode(view, representanteForm);
		view.click(Botao.INATIVAR);
		view.click(Botao.CONFIRMAR);
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Pessoa Física atualizada com sucesso");
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Verifica a unicidade do cadastro de Pessoa Física, garantindo que não seja possível criar um novo registro com o mesmo CPF já existente.",
			createdAt = "31/10/2025",
			sprint = 7)
	@Clean({"PessoaFisica:09668406079",
			"PessoaFisica:01234567890"})
	public void testUnicidade() {
		LOGGER.trace("Salvando um novo representante legal pelo backend");
		PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(FILE_PATH + "create.json"));

		LOGGER.trace("Criando uma nova nova pessoa física");
		PessoaFisicaForm createForm = TestUtils.fromJson(PessoaFisicaForm.class, FILE_PATH + "create.json");

		LOGGER.trace("Submetendo pessoa física: {}", createForm.informacoesBasicasForm.cpf);
		create(view, createForm);

		LOGGER.trace("Tenta criar novamente com os mesmos dados e espera que retorne erro.");
		createForm.informacoesContatoForm.email = null;
		openMenu(view, Menu.PESSOA_FISICA);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, createForm);

		view.click(Botao.ADICIONAR);
		view.assertDialogMessageContains(String.format("Já existe um cadastro de Pessoa Física para o usuário de CPF: %s", createForm.informacoesBasicasForm.cpf));
	}
}