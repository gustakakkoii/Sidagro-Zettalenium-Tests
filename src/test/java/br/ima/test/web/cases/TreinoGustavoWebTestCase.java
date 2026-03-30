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
import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.Test;

public class TreinoGustavoWebTestCase extends IMAWebTestCase {
    private static final Logger LOGGER = LogManager.getLogger(TreinoGustavoWebTestCase.class);

    private static final String FILE_PAPH = "praga/";

    public static class PragaForm{
        private String nomePopular;
        private String nomeCientifico;
        private String status;
    }

    //create:Executar o fluxo ponta a ponta de cadastrar uma nova Praga (praga list -> praga edit).
    public static void create(final IMAFrontEnd view, final PragaForm form){
        LOGGER.trace("Registrando uma nova praga");
        openMenu(view, Menu.PRAGA);
        view.click(Botao.ADICIONAR_NOVO);

        fillForm(view, form);

        view.click(Botao.ADICIONAR);
        view.assertMessageContains("Praga adicionada com sucesso!");

        ZettaAssertions.assertResultInDBMS(
                new SQL("praga-check.sql").addParam("nomeCientifico", form.nomeCientifico),
                form.nomePopular
        );


    }
    //find: Buscar e validar a presença de uma praga específica na listagem (praga list).
    public static void find(final IMAFrontEnd view, final PragaForm form, final Integer expectedSize){
        final int finalSize = (expectedSize == null) ? 1 : expectedSize;
        LOGGER.trace("Procurando uma nova Praga");
        openMenu(view, Menu.PRAGA);

        view.click(Botao.FILTRAR);

        view.fill("search-input", form.nomeCientifico);
        view.fill("situacao-cadastro-select", form.status);

        view.click("search-icon");

        view.assertListSizeOnResultTable(finalSize);
        if(finalSize > 0) {
            view.assertResultsOnResultTable(
                    Pair.of("Nome Científico", form.nomeCientifico),
                    Pair.of("Nome Popular", form.nomePopular),
                    Pair.of("Situação", form.status.toUpperCase())
            );
        } else {
            view.assertDialogMessageContains("Nenhum resultado encontrado para os filtros aplicados.");
        }
    }
    //putOnEditMode: Localizar uma praga existente e entrar na tela de edição (praga list -> praga edit).
    public static void putOnEditMode(final IMAFrontEnd view, final PragaForm form){
        find(view, form, 1);

        view.selectOnResultTable(
                Pair.of("Nome Científico", form.nomeCientifico),
                Pair.of("Nome Popular", form.nomePopular),
                Pair.of("Situação", form.status.toUpperCase())
        );

        view.waitUntilIsVisible("nome-cientifico-input");
    }
    //fillFrom: Isolar a ação de digitar dados na tela de edição/criação (praga edit).
    public static void fillForm(final IMAFrontEnd view, final PragaForm form){
        LOGGER.trace("Prenchendo os campos da praga");
        if (form != null){
            view.fill("nome-cientifico-input", form.nomeCientifico);
            view.fill("nome-popular-input", form.nomePopular);
        }
    }

    @Test
    @ZettaTest(
            qaAnalyst = "Gustavo Almeida",
            description = "Validar o caminho principal, garantindo que a praga é salva, encontrada e alterada com sucesso.",
            createdAt = "27/03/2026"
    )
    @Clean({"praga:AfídeosAutomatizados"})
    public void testFluxoCompletoDeVidaDaPraga(){
        LOGGER.trace("Preparando massa de dados para o teste");
        PragaForm praga = TestUtils.fromJson(TreinoGustavoWebTestCase.PragaForm.class, FILE_PAPH + "create-praga.json");
        create(view, praga);

        LOGGER.trace("Colocando a praga em modo de edição e preenchendo formulário");
        putOnEditMode(view, praga);
        praga.nomePopular = "Ex da Bruna Marquezine";
        fillForm(view, praga);

        LOGGER.trace("Salvando a edição e conferindo se a mensagem de confirmação apareceu");
        view.click(Botao.SALVAR);
        view.click(Botao.CONFIRMAR);
        view.assertDialogMessageContains("Praga atualizada com sucesso");

        LOGGER.trace("Conferindo no BD se os dados foram editados corretamente");
        ZettaAssertions.assertResultInDBMS(
                new SQL("praga-check.sql").addParam("nomeCientifico", praga.nomeCientifico),
                praga.nomePopular
        );
    }

    @Test
    @ZettaTest(
            qaAnalyst = "Gustavo Almeida",
            description = "xplorar a tela praga view, garantindo que os dados são apenas leitura e que as abas sanfonadas funcionam.",
            createdAt = "27/03/2026"
    )
    @Clean({"praga:AfídeosAutomatizados"})
    public void testValidacaoDaTelaDeVisualizacao(){
        LOGGER.trace("Preparando massa de dados para o teste");
        PragaForm praga = TestUtils.fromJson(TreinoGustavoWebTestCase.PragaForm.class, FILE_PAPH + "create-praga.json");
        create(view, praga);

        LOGGER.trace("Buscando a praga criada para acessar a visualização");
        find(view, praga, 1);

        LOGGER.trace("Acessando a tela de visualização a partir da tabela de resultados");
        view.click("view-button");

        view.assertFieldValue("nome-cientifico-input", praga.nomeCientifico);
        view.assertFieldValue("nome-popular-input", praga.nomePopular);
        view.assertFieldValue("status", praga.status);

        LOGGER.trace("Validando a interação com as abas sanfonadas (Acordeões)");
        view.clickByText("Informações Básicas");
        view.clickByText("Situação do Cadastro");
        view.clickByText("Alterações de Cadastro");

        view.assertElementNotExists("nome-cientifico-input");
        view.assertElementNotExists("status");

        LOGGER.trace("Testando o redirecionamento para o modo de edição via botão interno da view");
        view.click(Botao.EDITAR);

        LOGGER.trace("Validando se a tela transitou corretamente para o modo de edição");
        view.waitUntilIsVisible("nome-cientifico-input");

        view.assertFieldValue("nome-cientifico-input", praga.nomeCientifico);
        view.assertFieldValue("nome-popular-input", praga.nomePopular);
        view.assertFieldValue("status", praga.status);
    }

    @Test
    @ZettaTest(
            qaAnalyst = "Gustavo Almeida",
            description = "Testar os botões de \"Voltar\" e garantir que interrupções no fluxo não salvam dados acidentalmente.",
            createdAt = "27/03/2026"
    )
    @Clean({"praga:AfídeosAutomatizados"})
    public void testFluxoDeCancelamentoERetorno(){
        LOGGER.trace("Preparando massa de dados para o teste");
        PragaForm praga = TestUtils.fromJson(TreinoGustavoWebTestCase.PragaForm.class, FILE_PAPH + "create-praga.json");

        LOGGER.trace("Testando Tela de Edição");
        openMenu(view, Menu.PRAGA);
        view.click(Botao.ADICIONAR_NOVO);
        fillForm(view, praga);

        LOGGER.trace("Cancelando a criação pelo botão superior");
        view.click("header-back-button");
        view.assertElementExists("search-input");

        LOGGER.trace("Validando que os dados temporários não foram salvos no banco/tabela");
        find(view, praga, 0);

        LOGGER.trace("Criando um registro válido para testar a tela de visualização");
        create(view, praga);
        find(view, praga, 1);

        LOGGER.trace("Entrando na tela de Visualização (View)");
        view.click("view-button");
        view.assertElementExists("editar-button");
        view.click(Botao.EDITAR);

        praga.status = "Inativo";
        praga.nomeCientifico = "Neymar Jr";
        praga.nomePopular = "Ex da Bruna Marquezine";

        view.fill("nome-cientifico-input", praga.nomeCientifico);
        view.fill("nome-popular-input", praga.nomePopular);
        view.click("inativar-button");
        view.click(Botao.CONFIRMAR);
        view.assertFieldValue("status", "Inativo");
        view.click("ativar-button");
        view.click(Botao.CONFIRMAR);
        view.assertFieldValue("status", "Ativo");

        view.click(Botao.SALVAR);
        view.click(Botao.CANCELAR);

        view.assertDialogMessageContains("Não houve alterações, a Praga não foi atualizada.");

        LOGGER.trace("Retornando à lista através do botão Voltar");
        view.click("header-back-button");
        view.assertElementExists("search-input");

        ZettaAssertions.assertResultInDBMS(
                new SQL("praga-count.sql").addParam("nomeCientifico", praga.nomeCientifico),
                0.0
        );
    }

    @Test
    @ZettaTest(
            qaAnalyst = "Gustavo Costa Almeida",
            description = "Garantir que o sistema critica a tentativa de usar nomes idênticos.",
            createdAt = "30/03/2026"
    )
    @Clean({"praga:AfídeosAutomatizados"})
    public void testTentativaDeCadastroDuplicado(){
        LOGGER.trace("Preparando massa de dados para o teste");
        PragaForm praga = TestUtils.fromJson(TreinoGustavoWebTestCase.PragaForm.class, FILE_PAPH + "create-praga.json");

        create(view, praga);

        LOGGER.trace("Tentando registrar uma praga com mesmo nome científioc");
        openMenu(view, Menu.PRAGA);
        view.click(Botao.ADICIONAR_NOVO);

        praga.nomePopular = "Ex da Bruna Marquezine";

        fillForm(view, praga);

        view.click(Botao.ADICIONAR);
        view.assertDialogMessageContains("Já existe uma praga com o nome científico: "+ praga.nomeCientifico);

        ZettaAssertions.assertResultInDBMS(
                new SQL("praga-count.sql").addParam("nomeCientifico", praga.nomeCientifico),
                1
        );
    }
}
