package br.ima.test.web.cases;

import br.ima.test.api.cases.PessoaFisicaAPITestCase;
import br.ima.test.util.EstadoEnum;
import br.zettalenium.test.core.db.SQL;
import br.zettalenium.test.core.web.ZettaAssertions;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONObject;
import org.testng.annotations.Test;

import br.ima.test.api.cases.PessoaJuridicaAPITestCase;
import br.ima.test.web.Botao;
import br.ima.test.web.IMAFrontEnd;
import br.ima.test.web.IMAWebTestCase;
import br.ima.test.web.Menu;
import br.zettalenium.test.core.TestUtils;
import br.zettalenium.test.core.db.Clean;
import br.zettalenium.test.core.documentation.ZettaTest;
import lombok.Builder;

public class PromotoraEventosPecuariosWebTestCase extends IMAWebTestCase {
	private static  final Logger LOGGER = LogManager.getLogger(PromotoraEventosPecuariosWebTestCase.class);
	private final static String FILE_PATH = "promotoraeventospecuarios/";

	@Builder(toBuilder = true)
	public static class PromotoraEventosPecuariosForm {
		private InformacoesBasicas informacoesBasicas;
		private OpcaoRecolhimento opcaoRecolhimento;
		private ProprietarioForm proprietarioForm;
		private InformacoesEnderecoForm enderecoForm;
		private InformacoesContato informacoesContatoForm;
		private String status;

		public PromotoraEventosPecuariosSearchForm toSearchForm() {
			return PromotoraEventosPecuariosSearchForm.builder()
					.nomePromotora(this.informacoesBasicas.nomePromotora)
					.proprietario(this.proprietarioForm)
					.municipio(this.enderecoForm.getMunicipio())
					.estado(this.enderecoForm.getEstado())
					.status(this.status)
					.build();
		}
	}

	public static class InformacoesBasicas {
		private String nomePromotora;
	}

	public static class OpcaoRecolhimento {
		private Boolean recolhimento;
	}

	public static class InformacoesContato {
		private String email;
		private String telefone;
	}

	@Builder
	public static class PromotoraEventosPecuariosSearchForm {
		private String nomePromotora;
		private ProprietarioForm proprietario;
		private EstadoEnum estado;
		private String municipio;
		private String status;
	}

	public static void create(final IMAFrontEnd view, final PromotoraEventosPecuariosForm form) {
		LOGGER.trace("Criando uma nova Promotora de Eventos Pecuários.");
		openMenu(view, Menu.PROMOTORA_EVENTOS_PECUARIOS);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);

		view.click(Botao.ADICIONAR);
		view.assertMessageContains("Promotora de Eventos Pecuários adicionada com sucesso");

		LOGGER.trace("Confirma no BD se a alteração foi de fato persistida.");
		checkOnDataBase(form);
	}

	public static void find(final IMAFrontEnd view, final PromotoraEventosPecuariosSearchForm form) {
		LOGGER.trace("Buscando uma nova Promotora de Eventos.");
		openMenu(view, Menu.PROMOTORA_EVENTOS_PECUARIOS);
		view.click(Botao.FILTRAR);

		LOGGER.trace("Preenchendo modal de busca de proprietários.");
		fillModalByNome(view,"proprietario-button", form.proprietario);

		LOGGER.trace("Preenchendo o restante dos campos de busca.");
		view.fill("estado-select", form.estado.getExtenso());
		view.fill("municipio-input", form.municipio);
		view.fill("situacao-select", form.status);

		view.click("pesquisar-button");

		view.assertListSizeOnResultTable(1);

		view.assertResultsOnResultTable(
				Pair.of("Nome", form.nomePromotora),
				Pair.of("Proprietário", String.format("%s -\n%s", TestUtils.formatCnpjWithMask(
						form.proprietario.getDocumentoProprietario()), form.proprietario.getNomeProprietario())),
				Pair.of("Município - UF", String.format("%s - %s", form.municipio, form.estado.getSigla())),
				Pair.of("Situação", form.status)
		);
	}

	public static void putOnEditMode(final IMAFrontEnd view, final PromotoraEventosPecuariosSearchForm searchForm) {
		LOGGER.trace("Editando uma nova Promotora de Eventos.");
		find(view, searchForm);
		view.selectOnResultTable(
				Pair.of("Nome", searchForm.nomePromotora),
				Pair.of("Proprietário", String.format("%s -\n%s", TestUtils.formatCnpjWithMask(
						searchForm.proprietario.getDocumentoProprietario()), searchForm.proprietario.getNomeProprietario())),
				Pair.of("Município - UF", String.format("%s - %s", searchForm.municipio, searchForm.estado.getSigla())),
				Pair.of("Situação", searchForm.status)
		);

		view.assertFieldValue("nome-promotora-input", searchForm.nomePromotora);
	}

	public static void fillForm(final IMAFrontEnd view, final PromotoraEventosPecuariosForm form) {
		LOGGER.trace("Preenche os campos de Promotora de Eventos.");
		if (form.informacoesBasicas != null) {
			view.fill("nome-promotora-input", form.informacoesBasicas.nomePromotora);
		}
		if (form.opcaoRecolhimento != null) {
			view.fill("fundo-privado-radio", TestUtils.toSimNao(form.opcaoRecolhimento.recolhimento));
		}
		if (form.proprietarioForm != null) {
			fillModalByNome(view, "nome-pessoa-juridica-button-0", form.proprietarioForm);
		}

		fillEnderecoForm(view, form.enderecoForm);

		if (form.informacoesContatoForm != null ) {
			view.fill("email-contato-input-obrigatorio-0", form.informacoesContatoForm.email);
			view.fill("numero-contato-input-obrigatorio-1", form.informacoesContatoForm.telefone);
		}
	}

	public static void checkOnDataBase(PromotoraEventosPecuariosForm form) {
		ZettaAssertions.assertResultInDBMS(
				new SQL("promotoraeventospecuarios-check.sql").addParam("cnpj",form.proprietarioForm.getDocumentoProprietario()),
				form.informacoesBasicas.nomePromotora,
				form.proprietarioForm.getNomeProprietario(),
				form.enderecoForm.getMunicipio(),
				form.enderecoForm.getEstado().getSigla(),
				form.enderecoForm.getEndereco(),
				form.enderecoForm.getBairro(),
				form.enderecoForm.getZona().toUpperCase(),
				form.enderecoForm.getNumero()
		);
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Verifica o fluxo completo de criação, busca e edição de uma promotora de eventos pecuários, garantindo que a atualização dos dados seja concluída com sucesso.",
			createdAt = "15/12/2025",
			sprint = 10,
			cards = {3102, 3219, 3222, 3248, 3280})
	@Clean({"PromotoraEventosPecuarios:27692911000183",
			"PessoaFisica:09668406079",
			"PessoaJuridica:27692911000183"})
	public void testFluxoSimples() {
		LOGGER.trace("Salva uma nova Pessoa Física que será vinculada à Promotora de Eventos.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Salva uma nova Pessoa Jurídica que será vinculada à Promotora de Eventos.");
		PessoaJuridicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaJuridicaAPITestCase.FILE_PATH + "create.json"),
				Pair.of("representanteLegalList[0].pessoaFisica.id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Cria uma nova Promotora de Eventos.");
		PromotoraEventosPecuariosForm createForm = TestUtils.fromJson(PromotoraEventosPecuariosForm.class, FILE_PATH + "create.json");
		create(view, createForm);

		LOGGER.trace("Coloca a nova promotora de Eventos em modo de edição e preenche o formulário.");
		putOnEditMode(view, createForm.toSearchForm());

		PromotoraEventosPecuariosForm editFormData = TestUtils.fromJson(PromotoraEventosPecuariosForm.class, FILE_PATH + "edit.json");
		fillForm(view, editFormData);

		LOGGER.trace("Faz a edição e verifica se a edição foi atualizada com sucesso.");
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Promotora atualizada com sucesso");
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Verifica a validação de unicidade ao tentar cadastrar novamente uma promotora já existente.",
			createdAt = "16/12/2025",
			sprint = 10)
	@Clean({"PromotoraEventosPecuarios:27692911000183",
			"PessoaFisica:09668406079",
			"PessoaJuridica:27692911000183"})
	public void testValidacaoUnicidade() {
		LOGGER.trace("Salva uma nova Pessoa Física que será vinculada à Promotora de Eventos.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Salva uma nova Pessoa Jurídica que será vinculada à Promotora de Eventos.");
		PessoaJuridicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaJuridicaAPITestCase.FILE_PATH + "create.json"),
				Pair.of("representanteLegalList[0].pessoaFisica.id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Criando uma nova Promotora de Eventos.");
		PromotoraEventosPecuariosForm form = TestUtils.fromJson(PromotoraEventosPecuariosForm.class, FILE_PATH + "create.json");
		create(view, form);

		LOGGER.trace("Tenta cadastrar a mesma Promotora de Eventos.");
		openMenu(view, Menu.PROMOTORA_EVENTOS_PECUARIOS);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);
		view.click(Botao.ADICIONAR);
		view.assertDialogMessageContains(String.format("Já existe uma promotora ATIVA cadastrada para o CNPJ %s. " +
				"O cadastro deve ser único enquanto o registro estiver ATIVO", form.proprietarioForm.getDocumentoProprietario())
		);
	}

	@Test
	@ZettaTest(qaAnalyst = "Maria Vitória Sousa",
			description = "Verifica a regra em que a Promotora deve conter no mínimo um proprietário.",
			createdAt = "16/12/2025",
			sprint = 10)
	@Clean({"PromotoraEventosPecuarios:27692911000183",
			"PessoaFisica:09668406079",
			"PessoaJuridica:27692911000183"})
	public void testProprietario() {
		LOGGER.trace("Salva uma nova Pessoa Física que será vinculada à Promotora de Eventos.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Salva uma nova Pessoa Jurídica que será vinculada à Promotora de Eventos.");
		PessoaJuridicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaJuridicaAPITestCase.FILE_PATH + "create.json"),
				Pair.of("representanteLegalList[0].pessoaFisica.id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Preenche o cadastro de Promotora de Eventos sem adicionar o propietário.");
		PromotoraEventosPecuariosForm createForm = TestUtils.fromJson(PromotoraEventosPecuariosForm.class, FILE_PATH + "create.json");
		createForm.proprietarioForm = null;
		openMenu(view, Menu.PROMOTORA_EVENTOS_PECUARIOS);
		view.click(Botao.ADICIONAR_NOVO);
		fillForm(view, createForm);

		LOGGER.trace("Tenta finalizar o cadastro e espera mensagem de erro.");
		view.click(Botao.ADICIONAR);
		view.assertRequiredField("nome-pessoa-juridica");
		view.assertDialogMessageContains("Por favor, verifique os campos do formulário");

		LOGGER.trace("Preenche os campos de produtor e finaliza o cadastro.");
		createForm = TestUtils.fromJson(PromotoraEventosPecuariosForm.class, FILE_PATH + "create.json");
		create(view, createForm);
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Verifica a validação de vínculos ao inativar uma promotora de eventos pecuários," +
					" impedindo a inativação da pessoa jurídica enquanto o vínculo estiver ativo e permitindo após a inativação da promotora.",
			createdAt = "08/12/2025",
			sprint = 10)
	@Clean({"PromotoraEventosPecuarios:27692911000183",
			"PessoaFisica:09668406079",
			"PessoaJuridica:27692911000183"})
	public void testValidacaoVinculos() {
		LOGGER.trace("Salva uma nova Pessoa Física que será vinculada à Promotora de Eventos.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Salva uma nova Pessoa Jurídica que será vinculada à Promotora de Eventos.");
		PessoaJuridicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaJuridicaAPITestCase.FILE_PATH + "create.json"),
				Pair.of("representanteLegalList[0].pessoaFisica.id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Cria uma nova Promotora de Eventos.");
		PromotoraEventosPecuariosForm createForm = TestUtils.fromJson(PromotoraEventosPecuariosForm.class, FILE_PATH + "create.json");
		create(view, createForm);

		LOGGER.trace("Tenta inativar a Pessoa Jurídica vinculada à promotora e verifica mensagem de erro.");
		PessoaJuridicaWebTestCase.PessoaJuridicaSearchForm pjSearchForm = TestUtils.fromJson(PessoaJuridicaWebTestCase.PessoaJuridicaSearchForm.class, FILE_PATH + "pessoajuridica-search.json");
		PessoaJuridicaWebTestCase.putOnEditMode(view, pjSearchForm);
		disableEntity(view);
		view.assertDialogMessageContains("Não é possível inativar a Pessoa Jurídica, pois ela está vinculada a uma Promotora de Eventos Pecuários com status ATIVO");

		LOGGER.trace("Inativa a Promotora de Eventos.");
		putOnEditMode(view, createForm.toSearchForm());
		disableEntity(view);
		view.assertDialogMessageContains("Promotora atualizada com sucesso");

		LOGGER.trace("Inativa a Pessoa Jurídica, dessa vez esperando que funcione.");
		PessoaJuridicaWebTestCase.putOnEditMode(view, pjSearchForm);
		disableEntity(view);
		view.assertDialogMessageContains("Pessoa Jurídica atualizada com sucesso");
	}
}
