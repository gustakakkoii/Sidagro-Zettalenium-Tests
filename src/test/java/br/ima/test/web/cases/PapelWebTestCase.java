package br.ima.test.web.cases;

import java.util.HashMap;
import java.util.Map;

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

public class PapelWebTestCase extends IMAWebTestCase {
    private static final Logger LOGGER = LogManager.getLogger(PapelWebTestCase.class);

    private final static String FILE_PATH = "papeis/";

    @Builder(toBuilder = true)
    public static class PapelForm {
        private InformacoesBasicasForm informacoesBasicasForm;
        private ModulosForm modulosForm;
        private String status;

        public static class InformacoesBasicasForm {
            private String nome;
            private String tipo;
        }

        public static class ModulosForm {
            private Boolean animal;
            private Boolean controle;
            private Boolean geral;
            private Boolean servicos;
            private Boolean vegetal;
        }

        public PapelSearchForm toSearchForm() {
            return PapelSearchForm.builder()
                    .nome(this.informacoesBasicasForm.nome)
                    .tipo(this.informacoesBasicasForm.tipo)
                    .status(this.status)
                    .build();
        }
    }

    @Builder
    public static class PapelSearchForm {
        private String nome;
        private String tipo;
        private String status;
    }

    public static void create(final IMAFrontEnd view, final PapelForm form) {
        LOGGER.trace("Criando um novo papel");
        openMenu(view, Menu.PAPEL);
        view.click(Botao.ADICIONAR_NOVO);

        fillForm(view, form);

        view.click(Botao.ADICIONAR);
        view.assertMessageContains("Papel adicionado com sucesso");
        view.click(Botao.CONFIRMAR);

        LOGGER.trace("Checa se os dados foram persistidos corretamente no banco de dados");
        checkOnDataBase(form);
    }

    public static void fillForm(final IMAFrontEnd view, final PapelForm form) {
        LOGGER.trace("Preenche os campos de papéis.");

        if (form.informacoesBasicasForm != null) {
            view.fill("nome-papel-input", form.informacoesBasicasForm.nome);
        }

        if (form.modulosForm != null) {
            PapelForm.ModulosForm mod = form.modulosForm;

            Map<String, Boolean> modulos = new HashMap<>();
            modulos.put("animal-checkbox",  Boolean.TRUE.equals(mod.animal));
            modulos.put("controle-checkbox", Boolean.TRUE.equals(mod.controle));
            modulos.put("geral-checkbox",    Boolean.TRUE.equals(mod.geral));
            modulos.put("servicos-checkbox", Boolean.TRUE.equals(mod.servicos));
            modulos.put("vegetal-checkbox",  Boolean.TRUE.equals(mod.vegetal));

            modulos.forEach(view::fill);
        }
    }

    public static void find(final IMAFrontEnd view, final PapelSearchForm searchForm) {
        LOGGER.trace("Buscando um papel");
        openMenu(view, Menu.PAPEL);

        view.click(Botao.FILTRAR);

        view.fill("search-input", searchForm.nome);
        view.fill("tipo-papel-select", searchForm.tipo);
        view.fill("situacao-select", searchForm.status);

        view.click("search-icon");
        view.assertListSizeOnResultTable(1);

        view.assertResultsOnResultTable(
                Pair.of("Nome do Papel", searchForm.nome),
                Pair.of("Tipo de Papel", searchForm.tipo.toUpperCase()),
                Pair.of("Situação", searchForm.status.toUpperCase())
        );
    }

    public static void putOnEditMode(final IMAFrontEnd view, final PapelSearchForm searchForm) {
        LOGGER.trace("Faz a busca por um papel e caso encontre clica no botão para editar");
        find(view, searchForm);

        view.selectOnResultTable(
                Pair.of("Nome do Papel", searchForm.nome),
                Pair.of("Tipo de Papel", searchForm.tipo.toUpperCase()),
                Pair.of("Situação", searchForm.status.toUpperCase())
        );

        view.assertFieldValue("nome-papel-input", searchForm.nome);
    }

    public static void checkOnDataBase(final PapelForm form) {
        ZettaAssertions.assertResultInDBMS(
                new SQL("papel-check.sql").addParam("nome", form.informacoesBasicasForm.nome),
                form.informacoesBasicasForm.tipo.toUpperCase(),
                form.status.toUpperCase()
        );
    }

    @Test
    @ZettaTest(qaAnalyst = "João Victor de Morais",
            description = "Verifica o fluxo completo de criação, busca e edição de um papel, assegurando que o sistema atualize os dados corretamente e registre a alteração no banco de dados.",
            createdAt = "24/11/2025",
            sprint = 9,
            cards = 2584)
    @Clean({"Papel:EditTestesAutomatizadosWeb"})
    public void testFluxoSimples() {
        LOGGER.trace("Cria um papel");
        PapelForm form = TestUtils.fromJson(PapelForm.class, FILE_PATH + "create.json");
        create(view, form);

        LOGGER.trace("Coloca o novo papel em modo de edição e preenche o formulário.");
        putOnEditMode(view, form.toSearchForm());
        view.fill("nome-papel-input", "EditTestesAutomatizadosWeb");

        LOGGER.trace("Faz a edição e verifica se a edição foi atualizada com sucesso.");
        view.click(Botao.SALVAR);
        view.click(Botao.CONFIRMAR);
        view.assertDialogMessageContains("Papel atualizado com sucesso");

        LOGGER.trace("Checa se a edição foi persistida no banco de dados");
        form.informacoesBasicasForm.nome = "EditTestesAutomatizadosWeb";
        checkOnDataBase(form);
    }

    @Test
    @ZettaTest(qaAnalyst = "João Victor de Morais",
            description = "Verifica o fluxo de criação de um novo papel através da cópia de um já existente no sistema",
            createdAt = "24/11/2025",
            sprint = 9,
            cards = {2583, 2585, 2620, 3139})
    @Clean({"Papel:TestesAutomatizadosWeb",
            "Papel:Cópia de TestesAutomatizadosWeb"})
    public void testCopiaPapel() {
        LOGGER.trace("Cria um papel");
        PapelForm form = TestUtils.fromJson(PapelForm.class, FILE_PATH + "create.json");
        create(view, form);

        LOGGER.trace("Busca pelo papel, faz uma cópia e verifica se o nome está correto.");
        find(view, form.toSearchForm());
        view.click("copy-button");
        view.assertFieldValue("nome-papel-input", "Cópia de TestesAutomatizadosWeb");

        LOGGER.trace("Finaliza o cadastro da cópia.");
        view.click(Botao.ADICIONAR);
        view.assertMessageContains("Papel adicionado com sucesso");
        view.click(Botao.CONFIRMAR);
    }

    @Test
    @ZettaTest(qaAnalyst = "João Victor de Morais",
            description = "Verifica o bloqueio de registros duplicados no cadastro e edição, validando a mensagem de erro por nome.",
            createdAt = "24/11/2025",
            sprint = 9,
            cards = 2626)
    @Clean({"Papel:TestesAutomatizadosWeb",
            "Papel:TestesAutomatizadosUnicidade"})
    public void testCadastroDuplicado() {
        LOGGER.trace("Cria um papel");
        PapelForm form = TestUtils.fromJson(PapelForm.class, FILE_PATH + "create.json");
        create(view, form);

        LOGGER.trace("Tenta criar outro papel com os mesmos dados e espera erro de unicidade.");
        openMenu(view, Menu.PAPEL);
        view.click(Botao.ADICIONAR_NOVO);

        fillForm(view, form);

        view.click(Botao.ADICIONAR);
        view.assertDialogMessageContains(String.format("Já existe um papel com o nome: %s", form.informacoesBasicasForm.nome));

        LOGGER.trace("Cria um outro papel com dados diferentes.");
        form.informacoesBasicasForm.nome = "TestesAutomatizadosUnicidade";
        create(view, form);

        LOGGER.trace("Tenta editar o novo papel para o nome de um já existente e espera que retorne erro.");
        putOnEditMode(view, form.toSearchForm());
        form.informacoesBasicasForm.nome = "TestesAutomatizadosWeb";
        view.fill("nome-papel-input", form.informacoesBasicasForm.nome);
        view.click(Botao.SALVAR);
        view.click(Botao.CONFIRMAR);
        view.assertDialogMessageContains(String.format("Já existe um papel com o nome: %s", form.informacoesBasicasForm.nome));
    }

    @Test
    @ZettaTest(qaAnalyst = "João Victor de Morais",
            description = "Verifica o bloqueio de registros duplicados no cadastro e edição, validando a mensagem de erro por nome.",
            createdAt = "24/11/2025",
            sprint = 9)
    @Clean({"Papel:TestesAutomatizadosWeb"})
    public void testCamposObrigatorios() {
        LOGGER.trace("Tenta criar um papel sem o campo nome espera que retorne erro de campos obrigatórios.");
        PapelForm form = TestUtils.fromJson(PapelForm.class, FILE_PATH + "create.json");
        form.informacoesBasicasForm.nome = null;
        openMenu(view, Menu.PAPEL);
        view.click(Botao.ADICIONAR_NOVO);

        fillForm(view, form);

        view.click(Botao.ADICIONAR);
        view.assertDialogMessageContains("Por favor, verifique todos os campos obrigatórios do formulário.");

        LOGGER.trace("Tenta criar um papel sem roles e espera que retorne erro de campos obrigatórios.");
        form.informacoesBasicasForm.nome = "TestesAutomatizadosWeb";
        form.modulosForm = null;
        openMenu(view, Menu.PAPEL);
        view.click(Botao.ADICIONAR_NOVO);

        fillForm(view, form);

        view.click(Botao.ADICIONAR);
        view.assertDialogMessageContains("Por favor, verifique todos os campos obrigatórios do formulário.");
    }
}
