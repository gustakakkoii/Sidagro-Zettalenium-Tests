package br.ima.test.web.cases;

import java.util.List;

import br.ima.test.api.cases.*;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONObject;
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

public class EventoPecuarioWebTestCase extends IMAWebTestCase {
	private static final Logger LOGGER = LogManager.getLogger(EventoPecuarioWebTestCase.class);
	private static final String FILE_PATH = "eventopecuario/";

	public static class EventoPecuarioForm {
		private InformacoesBasicasForm informacoesBasicasForm;
		private List<EspecieDoEventoForm> especieDoEventoFormList;
		private PromotoraForm promotoraForm;
		private RecintoEstabelecimentoForm recintoEstabelecimentoForm;
		private EstabelecimentoAgropecuarioApoioForm estabelecimentoAgropecuarioApoioForm;
		private List<ResponsavelTecnicoForm> responsavelTecnicoFormList;
		private String observacoes;
		private CaracterizacaoForm caracterizacaoForm;

		public static class InformacoesBasicasForm {
			private String nomeEvento;
			private String periodoDe;
			private String periodoAte;
		}

		public static class EspecieDoEventoForm {
			private String especie;
		}

		public static class CaracterizacaoForm {
			private String tipoEventoPecuario;
			private String atividadeEvento;
			private String tipoLeilao;
		}

		public static class PromotoraForm {
			private String nomePromotora;
		}

		public static class RecintoEstabelecimentoForm {
			private String nomeRecinto;
		}

		public static class EstabelecimentoAgropecuarioApoioForm {
			private Boolean possuiApoio;
			private String nomeEstabelecimento;
		}

		public static class ResponsavelTecnicoForm {
			private String nomeResponsavel;
		}

		public EventoPecuarioSearchForm toSearchForm() {
			return EventoPecuarioSearchForm.builder()
					.nomeEvento(this.informacoesBasicasForm.nomeEvento)
					.estabelecimento(this.recintoEstabelecimentoForm.nomeRecinto)
					.nomePromotora(this.promotoraForm.nomePromotora)
					.responsavelTecnico(this.responsavelTecnicoFormList.get(0).nomeResponsavel)
					.tipoEventoPecuario(this.caracterizacaoForm.tipoEventoPecuario)
					.atividade(this.caracterizacaoForm.atividadeEvento)
					.periodoDeInicio(this.informacoesBasicasForm.periodoDe)
					.periodoFim(this.informacoesBasicasForm.periodoAte)
					.situacao("Ativo")
					.build();
		}
	}

	@Builder
	public static class EventoPecuarioSearchForm {
		private String nomeEvento;
		private String estabelecimento;
		private String nomePromotora;
		private String municipio;
		private String responsavelTecnico;
		private String tipoEventoPecuario;
		private String atividade;
		private String periodoDeInicio;
		private String periodoFim;
		private String situacao;
	}

	private static void createCommonSetup() {
		LOGGER.trace("Salva uma nova pessoa física.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase
				.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva um novo profissional da área animal.");
		ProfissionalAnimalAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "profissional-animal.json"),
				Pair.of("pessoaFisica.id", pessoaFisicaCreate.getInt("id")));

		LOGGER.trace("Salva uma nova pessoa jurídica.");
		JSONObject pessoaJuridicaCreate = PessoaJuridicaAPITestCase.novo(
				TestUtils.jsonFromFile(SHARED_JSON_PATH + "pj1.json"),
				Pair.of("representanteLegalList[0].pessoaFisica.id", pessoaFisicaCreate.getInt("id")));

		LOGGER.trace("Salva uma nova promotora de eventos pecuários.");
		PromotoraEventosPecuariosAPITestCase.novo(
				TestUtils.jsonFromFile(PromotoraEventosPecuariosAPITestCase.FILE_PATH + "create.json"),
				Pair.of("proprietario.id", pessoaJuridicaCreate.getInt("id")));

		LOGGER.trace("Salva um novo recinto de eventos pecuários.");
		RecintoEventosPecuariosAPITestCase.novo(
				TestUtils.jsonFromFile(RecintoEventosPecuariosAPITestCase.FILE_PATH + "create.json"),
				Pair.of("pessoaList[0].id", pessoaFisicaCreate.getInt("id")));

		LOGGER.trace("Salva um novo estabelecimento agropecuário.");
		EstabelecimentoAgropecuarioAPITestCase.novo(
				TestUtils.jsonFromFile(SHARED_JSON_PATH + "estabelecimento-agropecuario.json"),
				Pair.of("pessoaList[0]", pessoaFisicaCreate));

		LOGGER.trace("Salva uma nova espécie.");
		EspecieAPITestCase.novo(TestUtils.jsonFromFile(EspecieAPITestCase.FILE_PATH + "create.json"));
	}

	public static void find(final IMAFrontEnd view, final EventoPecuarioSearchForm form) {
		LOGGER.trace("Buscando um evento pecuário.");
		openMenu(view, Menu.EVENTO_PECUARIO);

		view.click("filter-button");
		view.fill("search-input", form.nomeEvento);

		view.click("estabelecimento-evento-button");
		fillModalForm(view, "NOME", form.estabelecimento);

		view.click("promotora-evento-button");
		fillModalForm(view, "NOME", form.nomePromotora);

		view.click("responsavel-tecnico-button");
		fillModalForm(view, "NOME", form.responsavelTecnico);

		view.fill("tipo-evento-pecuario-select", form.tipoEventoPecuario);

		view.fill("periodo-evento-select", "Selecione");
		view.fill("de-input", form.periodoDeInicio);
		view.fill("ate-input", form.periodoFim);

		view.fill("situacao-select", form.situacao);
		view.click("pesquisar-button");

		view.assertListSizeOnResultTable(1);
		view.assertResultsOnResultTable(Pair.of("Nome", form.nomeEvento), Pair.of("Promotora", form.nomePromotora));
	}

	public static void create(final IMAFrontEnd view, final EventoPecuarioForm form) {
		LOGGER.trace("Criando um novo evento pecuário.");
		openMenu(view, Menu.EVENTO_PECUARIO);
		view.click(Botao.ADICIONAR_NOVO);

		fillForm(view, form);

		view.click(Botao.ADICIONAR);
		view.assertMessageContains("Evento Pecuário adicionado com sucesso");

		LOGGER.trace("Fechando a modal para retornar à listagem.");
		view.click(Botao.CANCELAR);

		LOGGER.trace("Faz a validação no banco de dados.");
		checkOnDatabase(form);
	}

	public static void fillForm(final IMAFrontEnd view, final EventoPecuarioForm form) {
		if (form.informacoesBasicasForm != null) {
			LOGGER.trace("Preenchendo os campos de Informações Básicas.");
			view.fill("nome-evento-input", form.informacoesBasicasForm.nomeEvento);
			view.fill("periodoDe", form.informacoesBasicasForm.periodoDe);
			view.fill("periodoAte", form.informacoesBasicasForm.periodoAte);
		}

		if (form.especieDoEventoFormList != null) {
			LOGGER.trace("Preenchendo as Espécies do Evento.");
			for (int i = 0; i < form.especieDoEventoFormList.size(); i++) {
				view.click(String.format("especie-nome-btn-%d", i));
				fillModalForm(view, "ESPÉCIE", form.especieDoEventoFormList.get(i).especie);
			}
		}

		if (form.caracterizacaoForm != null) {
			LOGGER.trace("Preenchendo os campos de Caracterização do Evento.");
			view.fill("tipoEventoPecuario", form.caracterizacaoForm.tipoEventoPecuario);
			view.fill("atividadeDoEvento", form.caracterizacaoForm.atividadeEvento);
			view.fill("tipoLeilao", form.caracterizacaoForm.tipoLeilao);
		}

		if (form.promotoraForm != null) {
			LOGGER.trace("Preenchendo o modal de Promotora.");
			view.click("nome-promotora-input-button-0");
			fillModalForm(view, "NOME", form.promotoraForm.nomePromotora);
		}

		if (form.recintoEstabelecimentoForm != null) {
			LOGGER.trace("Preenchendo o modal de Recinto/Estabelecimento do Evento.");
			view.click("nome-recinto-button-0");
			fillModalForm(view, "NOME", form.recintoEstabelecimentoForm.nomeRecinto);
		}

		if (form.estabelecimentoAgropecuarioApoioForm != null) {
			LOGGER.trace("Preenchendo o campo de Estabelecimento Agropecuário de apoio.");
			view.fill("possui-alojamento-radio",
					TestUtils.toSimNao(form.estabelecimentoAgropecuarioApoioForm.possuiApoio));
			if (Boolean.TRUE.equals(form.estabelecimentoAgropecuarioApoioForm.possuiApoio)) {
				view.click("nome-estabelecimento-button-0");
				fillModalForm(view, "NOME", form.estabelecimentoAgropecuarioApoioForm.nomeEstabelecimento);
			}
		}

		if (form.responsavelTecnicoFormList != null) {
			LOGGER.trace("Preenchendo os Responsáveis Técnicos.");
			for (int i = 0; i < form.responsavelTecnicoFormList.size(); i++) {
				view.click(String.format("responsavel-nome-btn-%d", i));
				fillModalForm(view, "NOME", form.responsavelTecnicoFormList.get(i).nomeResponsavel);
			}
		}

		if (form.observacoes != null) {
			LOGGER.trace("Preenchendo o campo de Observações.");
			view.fill("observacoes-textarea", form.observacoes);
		}
	}

	public static void putOnEditMode(final IMAFrontEnd view, final EventoPecuarioSearchForm form) {
		LOGGER.trace("Editando um evento pecuário.");
		find(view, form);
		view.selectOnResultTable(Pair.of("Nome", form.nomeEvento), Pair.of("Promotora", form.nomePromotora));
	}

	private static void checkOnDatabase(EventoPecuarioForm form) {
		if (form.informacoesBasicasForm != null) {
			ZettaAssertions.assertResultInDBMS(
					new SQL("eventopecuario-check.sql").addParam("nomeEvento", form.informacoesBasicasForm.nomeEvento),
					form.informacoesBasicasForm.nomeEvento,
					TestUtils.removeAccentsAndToUpper(form.caracterizacaoForm.tipoEventoPecuario),
					form.promotoraForm.nomePromotora);
		}
	}

	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinícius Pereira",
			description = "Valida o cadastro de um novo evento pecuário, faz a busca, entra em edição e salva, validando mensagem de sucesso.",
			createdAt = "20/02/2026",
			sprint = 12,
			cards = {4403, 4407, 3980})
	@Clean({"EventoPecuario:Torneio de Pássaros Teste API",
			"EstabelecimentoAgropecuario:Fazenda Campo Belo",
			"RecintoEventosPecuarios:ExpoLavras Teste API",
			"PromotoraEventosPecuarios:91900830000120",
			"ProfissionalAreaAnimal:85215246840",
			"Especie:5300100212",
			"PessoaFisica:85215246840",
			"PessoaJuridica:91900830000120"})
	public void testFluxoSimples() {
		LOGGER.trace("Cria as entidades complementares pelo back-end.");
		createCommonSetup();

		LOGGER.trace("Criando novo evento pecuário.");
		EventoPecuarioForm createForm = TestUtils.fromJson(EventoPecuarioForm.class, FILE_PATH + "create.json");

		LOGGER.trace("Submetendo evento: {}", createForm.informacoesBasicasForm.nomeEvento);
		create(view, createForm);

		LOGGER.trace("Coloca o evento recém criado em modo de edição.");
		putOnEditMode(view, createForm.toSearchForm());

		LOGGER.trace("Edita um dos campos do evento e verifica a mensagem de sucesso.");
		view.fill("observacoes-textarea", "Evento pecuario atualizado devido a alteração no cronograma.");
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Evento Pecuário atualizado com sucesso");
	}

	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinícius Pereira",
			description = "Verifica que o sistema impede o cadastro de evento pecuário duplicado com mesmo nome e período.",
			createdAt = "26/02/2026",
			sprint = 12,
			cards = {4482})
	@Clean({"EventoPecuario:Torneio de Pássaros Teste API",
			"EstabelecimentoAgropecuario:Casa Boa Esperança",
			"RecintoEventosPecuarios:ExpoLavras Teste API",
			"PromotoraEventosPecuarios:91900830000120",
			"ProfissionalAreaAnimal:85215246840",
			"Especie:5300100212",
			"PessoaFisica:85215246840",
			"PessoaJuridica:91900830000120"})
	public void testValidacaoUnicidade() {
		LOGGER.trace("Cria as entidades complementares pelo back-end.");
		createCommonSetup();

		LOGGER.trace("Criando novo evento pecuário.");
		EventoPecuarioForm createForm = TestUtils.fromJson(EventoPecuarioForm.class, FILE_PATH + "create.json");

		LOGGER.trace("Submetendo evento: {}", createForm.informacoesBasicasForm.nomeEvento);
		create(view, createForm);

		LOGGER.trace("Preenche novamente o formulário com os mesmos dados e espera uma mensagem de erro.");
		openMenu(view, Menu.EVENTO_PECUARIO);
		view.click(Botao.ADICIONAR_NOVO);
		fillForm(view, createForm);
		view.click(Botao.ADICIONAR);
		view.assertDialogMessageContains("Já existe um Evento Pecuário cadastrado com o mesmo nome e período");
	}

	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinícius Pereira",
			description = "Valida o fluxo simples de criação e edição de evento pecuário de leilão comercial verificando se o campo Tipo de Leilão aparece corretamente.",
			createdAt = "11/03/2026",
			sprint = 12,
			cards = {4478})
	@Clean({"EventoPecuario:Leilão Bovino Teste API",
			"EstabelecimentoAgropecuario:Campo Belo",
			"RecintoEventosPecuarios:ExpoLavras Teste API",
			"PromotoraEventosPecuarios:91900830000120",
			"ProfissionalAreaAnimal:85215246840",
			"Especie:5300100212",
			"Especie:5300100213",
			"PessoaFisica:85215246840",
			"PessoaJuridica:91900830000120"})
	public void testFluxoTipoLeilao() {
		LOGGER.trace("Cria as entidades complementares pelo back-end.");
		createCommonSetup();

		LOGGER.trace("Cria uma espécie do grupo Bovídeos utilizada no leilão.");
		EspecieAPITestCase.novo(TestUtils.jsonFromFile("especie/create-especie-exploracao.json"));

		LOGGER.trace("Carrega o formulário de leilão comercial a partir do JSON.");
		EventoPecuarioForm createForm = TestUtils.fromJson(EventoPecuarioForm.class, FILE_PATH + "create-leilao.json");

		LOGGER.trace("Submetendo evento de leilão: {}", createForm.informacoesBasicasForm.nomeEvento);
		create(view, createForm);

		LOGGER.trace("Coloca o evento recém criado em modo de edição.");
		putOnEditMode(view, createForm.toSearchForm());

		LOGGER.trace("Edita o campo de observações e verifica a mensagem de sucesso.");
		view.fill("observacoes-textarea", "Atualização simples de leilão.");
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Evento Pecuário atualizado com sucesso");
	}

	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinícius Pereira",
			description = "Valida que ao marcar apoio como Sim sem informar o estabelecimento agropecuário, o sistema exibe erro e após informar corretamente, o evento é salvo com sucesso.",
			createdAt = "11/03/2026",
			sprint = 12)
	@Clean({"EventoPecuario:Leilão Bovino Teste API",
			"EstabelecimentoAgropecuario:Fazenda Campo Belo",
			"RecintoEventosPecuarios:ExpoLavras Teste API",
			"PromotoraEventosPecuarios:91900830000120",
			"ProfissionalAreaAnimal:85215246840", "Especie:5300100212",
			"Especie:5300100213",
			"PessoaFisica:85215246840",
			"PessoaJuridica:91900830000120"})
	public void testEstabelecimentoQuandoPossuiApoioSim() {
		LOGGER.trace("Cria as entidades complementares pelo back-end.");
		createCommonSetup();

		LOGGER.trace("Cria uma espécie do grupo Bovídeos utilizada no leilão.");
		EspecieAPITestCase.novo(TestUtils.jsonFromFile("especie/create-especie-exploracao.json"));

		LOGGER.trace("Carrega o formulário de leilão comercial a partir do JSON.");
		EventoPecuarioForm createForm = TestUtils.fromJson(EventoPecuarioForm.class, FILE_PATH + "create-leilao.json");

		createForm.estabelecimentoAgropecuarioApoioForm.possuiApoio = true;
		createForm.estabelecimentoAgropecuarioApoioForm.nomeEstabelecimento = "Fazenda Campo Belo";

		LOGGER.trace("Abre a tela de cadastro de evento pecuário.");
		openMenu(view, Menu.EVENTO_PECUARIO);
		view.click(Botao.ADICIONAR_NOVO);

		LOGGER.trace("Preenche o formulário sem informar inicialmente o estabelecimento agropecuário de apoio.");
		view.fill("nome-evento-input", createForm.informacoesBasicasForm.nomeEvento);
		view.fill("periodoDe", createForm.informacoesBasicasForm.periodoDe);
		view.fill("periodoAte", createForm.informacoesBasicasForm.periodoAte);

		view.click("especie-nome-btn-0");
		fillModalForm(view, "ESPÉCIE", createForm.especieDoEventoFormList.get(0).especie);

		view.fill("tipoEventoPecuario", createForm.caracterizacaoForm.tipoEventoPecuario);
		view.fill("atividadeDoEvento", createForm.caracterizacaoForm.atividadeEvento);
		view.waitUntilIsVisible("tipoLeilao");
		view.fill("tipoLeilao", createForm.caracterizacaoForm.tipoLeilao);

		view.click("nome-promotora-input-button-0");
		fillModalForm(view, "NOME", createForm.promotoraForm.nomePromotora);

		view.click("nome-recinto-button-0");
		fillModalForm(view, "NOME", createForm.recintoEstabelecimentoForm.nomeRecinto);

		view.fill("possui-alojamento-radio", TestUtils.toSimNao(true));

		view.click("responsavel-nome-btn-0");
		fillModalForm(view, "NOME", createForm.responsavelTecnicoFormList.get(0).nomeResponsavel);

		view.fill("observacoes-textarea", createForm.observacoes);

		LOGGER.trace("Tenta salvar sem informar o estabelecimento agropecuário de apoio.");
		view.click(Botao.ADICIONAR);
		view.assertFieldValue("info-error", "Campo é obrigatório.");

		LOGGER.trace("Informa corretamente o estabelecimento agropecuário de apoio.");
		view.click("nome-estabelecimento-button-0");
		fillModalForm(view, "NOME", createForm.estabelecimentoAgropecuarioApoioForm.nomeEstabelecimento);

		LOGGER.trace("Salva novamente e valida mensagem de sucesso.");
		view.click(Botao.ADICIONAR);
		view.assertMessageContains("Evento Pecuário adicionado com sucesso");

		LOGGER.trace("Fechando a modal para retornar à listagem.");
		view.click(Botao.CANCELAR);

		LOGGER.trace("Faz a validação no banco de dados.");
		checkOnDatabase(createForm);
	}
}