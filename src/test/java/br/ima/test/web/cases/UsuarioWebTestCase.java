package br.ima.test.web.cases;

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
import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.Test;

public class UsuarioWebTestCase extends IMAWebTestCase {
	private static final Logger LOGGER = LogManager.getLogger(UsuarioWebTestCase.class);
	private final static String FILE_PATH = "usuario/";

	@Builder(toBuilder = true)
	public static class UsuarioForm {
		private String cpf;
		private String nome;
		private String email;
		private String status;
	}

	public static void create(final IMAFrontEnd view, final UsuarioForm form) {
		LOGGER.trace("Criando um novo usuário");
		openMenu(view, Menu.USUARIO);
		view.click("adicionar-button");

		fillForm(view, form);

		view.click(Botao.ADICIONAR);
		view.assertMessageContains("Usuário adicionado com sucesso");
		view.click(Botao.CONFIRMAR);

		ZettaAssertions.assertResultInDBMS(
				new SQL("usuario-check.sql").addParam("cpf", form.cpf),
				form.nome, form.email, form.status.toUpperCase());
	}

	public static void find(final IMAFrontEnd view, final UsuarioForm form) {
		LOGGER.trace("Buscando um novo usuário");
		openMenu(view, Menu.USUARIO);

		view.click(Botao.FILTRAR);

		view.fill("search-input", form.nome);
		view.fill("situacao-select", form.status);

		view.click("search-icon");
		view.assertListSizeOnResultTable(1);

		view.assertResultsOnResultTable(
				Pair.of("Nome", form.nome),
				Pair.of("CPF", form.cpf),
				Pair.of("Situação", form.status.toUpperCase())
		);
	}

	public static void putOnEditMode(final IMAFrontEnd view, final UsuarioForm form) {
		LOGGER.trace("Faz a busca por um usuário e caso encontre clica no botão para editar");
		find(view, form);

		view.selectOnResultTable(Pair.of("Nome", form.nome),
				Pair.of("CPF", form.cpf),
				Pair.of("Email", form.email),
				Pair.of("Situação", form.status.toUpperCase())
		);

		view.waitUntilIsVisible("email-usuario-input");
	}

	public static void fillForm(final IMAFrontEnd view, final UsuarioForm form) {
		LOGGER.trace("Preenche os campos do formulário de usuário");
		if (form != null) {
			view.fill("cpf-usuario-input", form.cpf);
			view.fill("email-usuario-input", form.email);
			view.fill("nome-usuario-input", form.nome);
		}
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida o fluxo completo de criação e edição de um usuário, garantindo que as alterações sejam salvas e persistidas corretamente.",
			createdAt = "05/11/2025",
			sprint = 7,
			cards = {2266,2262, 2350, 2351})
	@Clean({"Usuario:40984415009"})
	public void testFluxoSimples() {
		LOGGER.trace("Cria um novo usuário");
		UsuarioForm form = TestUtils.fromJson(UsuarioForm.class, FILE_PATH + "create.json");

		create(view, form);

		LOGGER.trace("Coloca o novo usuário em modo de edição e preenche o formulário.");
		putOnEditMode(view, form);
		view.fill("email-usuario-input", "testeautomatizado@email.com");

		LOGGER.trace("Faz a edição e verifica se a edição foi atualizada com sucesso.");
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains("Usuário atualizado com sucesso");
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Verifica o bloqueio de registros duplicados, validando mensagens de erro por CPF e e-mail repetidos e confirmando o sucesso após correção dos dados.",
			createdAt = "05/11/2025",
			sprint = 7,
			cards = {3778})
	@Clean({"Usuario:40984415009",
			"Usuario:57448184059"})
	public void testRegistroDuplicado() {
		LOGGER.trace("Cria um novo usuário");
		UsuarioForm form = TestUtils.fromJson(UsuarioForm.class, FILE_PATH + "create.json");
		create(view, form);

		LOGGER.trace("Tenta criar um usuário com os mesmo dados e espera que retorne erro.");
		openMenu(view, Menu.USUARIO);
		view.click("adicionar-button");

		fillForm(view, form);

		view.click(Botao.ADICIONAR);
		view.assertDialogMessageContains("Usuário com CPF ou e-mail já cadastrados");

		LOGGER.trace("Corrige o CPF e espera que retorne o mesmo erro, dessa vez para e-mail");
		form.cpf = "57448184059";
		view.fill("cpf-usuario-input", form.cpf);
		view.assertDialogMessageContains("Usuário com CPF ou e-mail já cadastrados");

		LOGGER.trace("Corrige o e-mail e espera que o cadastro seja realizado");
		form.email = "testeautomatizado@email.com";
		create(view, form);
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida se o sistema exibe validação de erro para CPF e e-mail inválidos e conclui o cadastro após correção.",
			createdAt = "05/11/2025",
			sprint = 7)
	@Clean({"Usuario:40984415009"})
	public void testValidacaoCampo() {
		LOGGER.trace("Preenche o formulário com CPF inválido e verifica a mensagem de erro.");
		UsuarioForm form = TestUtils.fromJson(UsuarioForm.class, FILE_PATH + "create.json");
		form.cpf = "1234567891";
		openMenu(view, Menu.USUARIO);
		view.click("adicionar-button");
		fillForm(view, form);
		ZettaAssertions.assertContainsOrER(view.getText("info-error"), "O campo não corresponde a um CPF válido");

		LOGGER.trace("Preenche o formulário com um e-mail inválido e verifica a mensagem de erro.");
		form.cpf = "40984415009";
		form.email = "emailinvalido@.com";
		fillForm(view, form);
		ZettaAssertions.assertContainsOrER(view.getText("info-error"), "O campo não é um e-mail válido");

		LOGGER.trace("Ajusta e-mail e CPF e finaliza o cadastro.");
		form.email = "emailvalido@email.com";
		create(view, form);
	}
}
