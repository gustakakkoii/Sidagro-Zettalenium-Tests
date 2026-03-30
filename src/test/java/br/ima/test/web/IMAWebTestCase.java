package br.ima.test.web;

import java.lang.reflect.Method;
import java.util.List;

import br.ima.test.util.EstadoEnum;
import br.zettalenium.test.core.Props;
import br.zettalenium.test.core.TestUtils;
import br.zettalenium.test.core.web.ZettaAssertions;
import lombok.Builder;
import lombok.Getter;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.BeforeMethod;

import br.zettalenium.test.core.web.BaseWebTestCase;

/**
 * Os métodos comuns de manipulação da tela vêm aqui.
 * Os métodos que acessam diretamente elementos do front como por exemplo, click() e fill(), continuam em IMAFrontEnd
 *
 * @author Terra e João
 */
public class IMAWebTestCase extends BaseWebTestCase<IMAFrontEnd> {
	private static final Logger LOGGER = LoggerFactory.getLogger(IMAWebTestCase.class);

	@Builder
	@Getter
	public static class InformacoesEnderecoForm {
		private String zona;
		private String cep;
		private EstadoEnum estado;
		private String municipio;
		private String bairro;
		private String endereco;
		private String numero;
		private String complemento;
		private Double latitude;
		private Double longitude;
		private String localidade;
		private String distrito;
	}

	@Builder
	@Getter
	public static class InformacoesContatoForm {
		private String tipoContato;
		private String contato;
		private String observacao;
	}

	@Builder
	@Getter
	public static class ProprietarioForm {
		private String tipoProprietario;
		private String nomeProprietario;
		private String documentoProprietario;
	}

	@Builder
	@Getter
	public static class EvaluateForm {
		private String avaliacao;
		private String parecer;
	}

	@Builder
	@Getter
	public static class RepresentanteLegalForm {
		private String representanteLegal;
		private String anexo;
	}

	@Builder
	@Getter
	public static class AnexoForm {
		private String nomeAnexo;
		private String descricaoAnexo;
	}

	protected IMAWebTestCase() {
		super(IMAFrontEnd.class);
	}

	@BeforeMethod(alwaysRun = true)
	public void setupMetodo(Method m) {
		super.setupMetodo(m);
		home(this.view);
	}

	public static void home(final IMAFrontEnd view) {
		view.openURL(Props.appUrl());
	}

	public static void login(final IMAFrontEnd view) {
		LOGGER.trace("Iniciando login.");
		Runnable attemptLogin = () -> {
			view.fill("cpf-input", Props.userCpf());
			view.click(Botao.ENTRAR);
			view.waitUntilIsVisible("senha-input");

			view.fill("senha-input", Props.userPassword());
			view.click(Botao.ENTRAR);

			view.waitUntilIsVisible("router-link-inicial");
		};
		ZettaAssertions.forceRetry(attemptLogin, "login");
	}


	public static void openMenu(final IMAFrontEnd view, Menu m) {
		if (view.existsById("criar-cpf-button")) {
			login(view);
		}

		LOGGER.trace("Acessando Menu.");
		home(view);
		view.click(m.getId());
	}

	public static void fillEnderecoForm(final IMAFrontEnd view, final InformacoesEnderecoForm form) {
		LOGGER.trace("Preenchendo formulário de endereço.");
		if (form != null) {
			view.fill("zona-select", form.zona);
			if ("Urbana".equals(form.zona)) {
				view.fill("endereco-cep-input", form.cep);
				view.fill("endereco-numero-input", form.numero);
				view.fill("endereco-bairro-input", form.bairro);
				view.fill("endereco-complemento-input", form.complemento);
				view.fill("endereco-distrito-input", form.distrito);
			}
			if (form.estado != null) {
				view.fill("endereco-estado-select", form.estado.getExtenso());
			}
			view.fill("endereco-municipio-input", form.municipio);
			view.fill("endereco-endereco-input", form.endereco);
		}
	}

	public static void fillInformacoesContatoForm(final IMAFrontEnd view, final List<InformacoesContatoForm> form) {
		LOGGER.trace("Preenchendo formulário de contato.");
		if (form == null) {
			return;
		}

		for (int i = 0; i < form.size(); i++) {
			view.fill("tipo-contato-select-" + i, form.get(i).tipoContato);

			if ("E-mail".equals(form.get(i).tipoContato)) {
				view.fill("email-contato-input-" + i, form.get(i).contato);
			}
			if (i < form.size() - 1) {
				view.click("adicionar-contato-button");
			}
		}
	}

	public static void fillModalForm(final IMAFrontEnd view, final String nomeColuna, final String nomeEntidade) {
		LOGGER.trace("Preenchendo modal de busca.");
		view.fill("modal-search-input", nomeEntidade);
		view.click("modal-search-icon");
		view.selectOnModalTable(Pair.of(nomeColuna, nomeEntidade));
		view.click(Botao.CONFIRMAR);
	}

	public static void fillEvaluateForm(final IMAFrontEnd view, final EvaluateForm form) {
		LOGGER.trace("Preenchendo formulário de avaliação.");
		if (form == null) {
			return;
		}
		view.click(Botao.AVALIAR);
		view.fill("avaliacao-select", form.avaliacao);
		view.fill("parecer-modal-textarea", form.parecer);
		view.click(Botao.SALVAR);
	}

	public static void fillRepresentanteLegalForm(final IMAFrontEnd view, final List<RepresentanteLegalForm> form) {
		for (int i = 0; i < form.size(); i++) {
			view.click(String.format("nome-representante-button-%d", i));

			view.fill("search-input", form.get(i).representanteLegal);
			view.click("search-icon");
			view.selectOnModalTable(Pair.of("NOME", form.get(i).representanteLegal));

			view.click("confirmar-button");

			view.fill("arquivo-comprovante-input", TestUtils.getMultiPartFile(form.get(i).anexo).getAbsoluteFile());

			LOGGER.trace("Caso não seja o último da lista clica no botão para adicionar mais um.");
			if (i < form.size() - 1) {
				view.click("adicionar-representante-button");
			}
		}
	}

	public static void fillModalByNome(final IMAFrontEnd view, String labelId, ProprietarioForm proprietarioForm) {
		if (proprietarioForm == null) {
			return;
		}

		LOGGER.trace("Abrindo e preenchendo modal de busca por nome.");
		view.click(labelId);

		if (view.existsById("tipo-pessoa-select")) {
			view.fill("tipo-pessoa-select", proprietarioForm.tipoProprietario);
		}

		view.fill("modal-search-input", proprietarioForm.nomeProprietario);

		view.click("modal-search-icon");

		view.selectOnModalTable(Pair.of("NOME", proprietarioForm.nomeProprietario));
		view.click("confirmar-button");
	}

	public static void fillAnexoForm(final IMAFrontEnd view, List<AnexoForm> anexoFormList) {
		if (anexoFormList == null) {
			return;
		}
		for (int i = 0; i < anexoFormList.size(); i++) {
			view.fill(String.format("documento-input-%d", i), TestUtils.getMultiPartFile(anexoFormList.get(i).nomeAnexo).getAbsoluteFile());

			if (i < anexoFormList.size() - 1) {
				LOGGER.trace("Clica no botão para adicionar outro anexo caso não seja o último da lista.");
				view.click("adicionar-anexo-button");
			}
		}
	}

	public void disableEntity(final IMAFrontEnd view) {
		LOGGER.trace("Desativando entidade.");
		view.click(Botao.INATIVAR);
		view.assertMessageContains("Inativar");

		view.click(Botao.CONFIRMAR);
		view.assertFieldValue("status", "Inativo");

		view.click(Botao.SALVAR);
		view.assertMessageContains("Salvar");
		view.click(Botao.CONFIRMAR);
	}

}