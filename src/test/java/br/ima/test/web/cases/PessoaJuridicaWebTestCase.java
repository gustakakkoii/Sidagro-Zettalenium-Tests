package br.ima.test.web.cases;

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

public class PessoaJuridicaWebTestCase extends IMAWebTestCase {
	private static final Logger LOGGER = LogManager.getLogger(PessoaJuridicaWebTestCase.class);
	private static final String FILE_PATH = "pessoajuridica/";

	@Builder(toBuilder = true)
	public static class PessoaJuridicaForm {
		private InformacoesBasicasForm informacoesBasicasForm;
		private EnderecoPostalForm enderecoPostalForm;
		private EnderecoResidencialForm enderecoResidencialForm;
		private PessoaJuridicaContato informacoesContatoForm;
		private List<RepresentanteLegalForm> representantesLegaisFormList;
		private List<AnexoForm> anexoFormList;

		public PessoaJuridicaSearchForm toSearchForm() {
			return PessoaJuridicaSearchForm.builder()
					.cnpj(informacoesBasicasForm.cnpj)
					.nomeFantasia(informacoesBasicasForm.nomeFantasia)
					.estado(enderecoPostalForm.estado)
					.municipio(enderecoPostalForm.municipio)
					.razaoSocial(informacoesBasicasForm.razaoSocialEsperado)
					.status("Ativo")
					.build();
		}

		@Builder
		public static class InformacoesBasicasForm {
			private String cnpj;
			private String razaoSocial;
			private String razaoSocialEsperado;
			private String nomeFantasia;
			private String situacao;
		}

		@Builder
		public static class EnderecoPostalForm {
			private String cep;
			private String estado;
			private String municipio;
			private String endereco;
			private String numero;
			private String bairro;
			private String complemento;
		}

		@Builder
		public static class EnderecoResidencialForm {
			private String zona;
			private String estado;
			private String municipio;
			private String endereco;
			private String bairro;
		}

		@Builder
		public static class PessoaJuridicaContato {
			private String email;
			private String telefone;
			private String obeservacaoTelefone;
		}
	}

	@Builder
	public static class PessoaJuridicaSearchForm {
		private String cnpj;
		private String nomeFantasia;
		private String razaoSocial;
		private String estado;
		private String municipio;
		private String status;
	}

	public static void create(final IMAFrontEnd view, final PessoaJuridicaForm form) {
		LOGGER.trace("Criando uma nova Pessoa Jurídica");
		openMenu(view, Menu.PESSOA_JURIDICA);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);

		view.click(Botao.ADICIONAR);
		view.assertMessageContains("Pessoa Jurídica Adicionada com sucesso");
		view.click(Botao.CONFIRMAR);

		LOGGER.trace("Confirma persistência no banco");
		checkOnDatabase(form);
	}

	public static void find(final IMAFrontEnd view, final PessoaJuridicaSearchForm form) {
		LOGGER.trace("Buscando Pessoa Jurídica");
		openMenu(view, Menu.PESSOA_JURIDICA);
		view.click(Botao.FILTRAR);

		view.fill("search-input", form.cnpj);
		view.fill("estado-select", form.estado);
		view.fill("municipio-input", form.municipio);
		view.fill("situacao-select", form.status);
		view.click("pesquisar-button");

		view.assertListSizeOnResultTable(1);
		view.assertResultsOnResultTable(
				Pair.of("CNPJ", form.cnpj),
				Pair.of("Nome Fantasia", form.nomeFantasia),
				Pair.of("Município", form.municipio),
				Pair.of("Estado", form.estado),
				Pair.of("Situação", form.status)
		);
	}

	public static void putOnEditMode(final IMAFrontEnd view, final PessoaJuridicaSearchForm searchForm) {
		LOGGER.trace("Colocando Pessoa Jurídica em modo de edição");
		find(view, searchForm);
		view.selectOnResultTable(
				Pair.of("CNPJ", searchForm.cnpj),
				Pair.of("Nome Fantasia", searchForm.nomeFantasia),
				Pair.of("Município", searchForm.municipio),
				Pair.of("Situação", searchForm.status)
		);
		view.assertFieldValue("razao-social-input", searchForm.razaoSocial);
	}

	public static void fillForm(final IMAFrontEnd view, final PessoaJuridicaForm form) {
		LOGGER.trace("Preenchendo formulário de Pessoa Jurídica");
		if (form.informacoesBasicasForm != null) {
			view.fill("cnpj-input", form.informacoesBasicasForm.cnpj);
			view.fill("nome-fantasia-input", form.informacoesBasicasForm.nomeFantasia);
			view.fill("razao-social-input", form.informacoesBasicasForm.razaoSocial);
		}

		if (form.representantesLegaisFormList != null) {
			fillRepresentanteLegalForm(view, form.representantesLegaisFormList);
		}

		if (form.enderecoPostalForm != null) {
			view.fill("postal-bairro-input", form.enderecoPostalForm.bairro);
			view.fill("postal-endereco-input", form.enderecoPostalForm.endereco);
			view.fill("postal-numero-input", form.enderecoPostalForm.numero);
			view.fill("postal-complemento-input", form.enderecoPostalForm.complemento);
			view.fill("postal-cep-input", form.enderecoPostalForm.cep);
		}

		if (form.enderecoResidencialForm != null) {
			view.fill("residencial-zona-select", form.enderecoResidencialForm.zona);
			view.fill("residencial-estado-select", form.enderecoResidencialForm.estado);
			view.fill("residencial-municipio-input", form.enderecoResidencialForm.municipio);
			view.fill("residencial-endereco-input", form.enderecoResidencialForm.endereco);
		}

		if (form.informacoesContatoForm != null) {
			view.fill("email-contato-input-obrigatorio-0", form.informacoesContatoForm.email);
			view.fill("numero-contato-input-obrigatorio-1", form.informacoesContatoForm.telefone);
			view.fill("observacao-textarea-obrigatorio-1", form.informacoesContatoForm.obeservacaoTelefone);
		}

		fillAnexoForm(view, form.anexoFormList);
	}

	private static void checkOnDatabase(final PessoaJuridicaForm form) {
		ZettaAssertions.assertResultInDBMS(
				new SQL("pessoajuridica-check.sql").addParam("cnpj", TestUtils.removerTudoNaoNumerico(form.informacoesBasicasForm.cnpj)),
				form.informacoesBasicasForm.nomeFantasia, form.informacoesBasicasForm.razaoSocialEsperado
		);
	}

	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinicius Pereira",
			description = "Executa um fluxo completo de criação e edição de uma Pessoa Jurídica, validando a mensagem de sucesso após a atualização dos dados de endereço.",
			createdAt = "05/11/2025",
			sprint = 7,
			cards = {2058, 2158, 2167, 2172, 2193, 2199, 2280, 2381, 2391})
	@Clean({"PessoaFisica:09668406079",
			"PessoaJuridica:35121979000130"})
	public void testFluxoSimples() {
		LOGGER.trace("Cria uma nova Pessoa Jurídica");
		PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create.json"));
		PessoaJuridicaForm createForm = TestUtils.fromJson(PessoaJuridicaForm.class, FILE_PATH + "create.json");

		create(view, createForm);

		LOGGER.trace("Coloca a nova jurídica em modo de edição e preenche o formulário.");
		putOnEditMode(view, createForm.toSearchForm());
		view.fill("postal-cep-input", 35488000);
		view.fill("postal-bairro-input", createForm.enderecoPostalForm.bairro);
		view.fill("postal-endereco-input", createForm.enderecoPostalForm.endereco);
		view.fill("postal-numero-input", createForm.enderecoPostalForm.numero);

		LOGGER.trace("Faz a edição e verifica se a mensagem de sucesso está correta.");
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Pessoa Jurídica atualizada com sucesso");
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida a obrigatoriedade do representante legal ao tentar criar uma Pessoa Jurídica sem esse dado," +
					" garantindo que o sistema exiba a mensagem de erro adequada e permita a criação após a correção.",
			createdAt = "05/11/2025",
			sprint = 7)
	@Clean({"PessoaFisica:09668406079",
			"PessoaJuridica:35121979000130"})
	public void testPessoaJuridicaSemRepresentante() {
		LOGGER.trace("Remove o representante legal dos dados de criação");
		PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create.json"));
		PessoaJuridicaForm form = TestUtils.fromJson(PessoaJuridicaForm.class, FILE_PATH + "create.json");
		RepresentanteLegalForm representantesLegaisForm = form.representantesLegaisFormList.remove(0);

		LOGGER.trace("Tenta criar uma pessoa jurídica sem representante e espera erro");
		openMenu(view, Menu.PESSOA_JURIDICA);
		view.click(Botao.ADICIONAR_NOVO);
		fillForm(view, form);
		view.click(Botao.ADICIONAR);
		view.assertDialogMessageContains("Por favor, verifique os campos obrigatórios.");

		LOGGER.trace("Retorna o representante à lista e finaliza a criação");
		form.representantesLegaisFormList.add(representantesLegaisForm);
		create(view, form);
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Verifica a restrição de unicidade de Pessoa Jurídica, " +
					"assegurando que o sistema impeça o cadastro duplicado para um mesmo CNPJ e apresente a mensagem de erro correspondente.",
			createdAt = "05/11/2025",
			sprint = 7)
	@Clean({"PessoaFisica:09668406079",
			"PessoaJuridica:35121979000130"})
	public void testUnicidadePessoaJuridica() {
		LOGGER.trace("Cria uma nova Pessoa Jurídica");
		PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create.json"));
		PessoaJuridicaForm createForm = TestUtils.fromJson(PessoaJuridicaForm.class, FILE_PATH + "create.json");
		create(view, createForm);

		LOGGER.trace("Tenta criar a mesma pessoa novamente e espera que retorne um erro");
		openMenu(view, Menu.PESSOA_JURIDICA);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, createForm);

		view.click(Botao.ADICIONAR);
		view.assertDialogMessageContains(String.format("Já existe um cadastro de pessoa jurídica para o CNPJ: %s", createForm.informacoesBasicasForm.cnpj));
	}
}