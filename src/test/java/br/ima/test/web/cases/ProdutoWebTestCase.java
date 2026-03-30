package br.ima.test.web.cases;

import br.ima.test.api.cases.UnidadeMedidaAPITestCase;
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

public class ProdutoWebTestCase extends IMAWebTestCase {
    private static final Logger LOGGER = LogManager.getLogger(ProdutoWebTestCase.class);

    private final static String FILE_PATH = "produto/";

    public static class ProdutoForm {
        private String nome;
        private String tipoProduto;
        private String unidadeMedida;
        private AreaAtuacaoForm areaAtuacaoForm;
        private ClassificacaoProdutivaForm classificacaoProdutivaForm;
        private String status;

        public class AreaAtuacaoForm {
            private Boolean carne;
            private Boolean leite;
            private Boolean mel;
            private Boolean ovos;
            private Boolean pescados;
        }

        public class ClassificacaoProdutivaForm {
            private Boolean materiaPrima;
            private Boolean produtoFinal;
        }
    }


    public static void create(final IMAFrontEnd view, final ProdutoForm form) {
        LOGGER.trace("Cria uma nova unidade de medida pelo backend.");
        UnidadeMedidaAPITestCase.novo(TestUtils.jsonFromFile(UnidadeMedidaAPITestCase.FILE_PATH + "create.json"));

        LOGGER.trace("Criando um novo produto");
        openMenu(view, Menu.PRODUTO);
        view.click(Botao.ADICIONAR_NOVO);

        fillForm(view, form);

        view.click(Botao.ADICIONAR);
        view.assertMessageContains("Produto adicionado com sucesso!");
        view.click(Botao.CANCELAR);

        ZettaAssertions.assertResultInDBMS(
                new SQL("produto-check.sql").addParam("nomeProduto", form.nome),
                form.status.toUpperCase(), form.unidadeMedida, form.tipoProduto);
    }


    public static void find(final IMAFrontEnd view, final ProdutoForm searchForm) {
        LOGGER.trace("Buscando um novo Produto");
        openMenu(view, Menu.PRODUTO);

        view.click(Botao.FILTRAR);

        view.fill("search-input", searchForm.nome);
        view.fill("tipo-produto-select", searchForm.tipoProduto);
        view.fill("situacao-select", searchForm.status);

        view.click("search-icon");
        view.assertListSizeOnResultTable(1);

        view.assertResultsOnResultTable(Pair.of("Nome do produto", searchForm.nome),
                Pair.of("Tipo", searchForm.tipoProduto.toUpperCase()),
                Pair.of("Situação", searchForm.status.toUpperCase())
		);
    }


    public static void putOnEditMode(final IMAFrontEnd view, final ProdutoForm form) {
        LOGGER.trace("Faz a busca por um produto e caso encontre clica no botão para editar");
        find(view, form);

        view.selectOnResultTable(Pair.of("Nome do Produto", form.nome),
                Pair.of("Tipo", form.tipoProduto.toUpperCase()),
                Pair.of("Situação", form.status.toUpperCase())
		);

		view.waitUntilIsVisible("produto-input");
    }


    public static void fillForm(final IMAFrontEnd view, final ProdutoForm form) {
        LOGGER.trace("Preenche os campos do produto");
        if (form != null) {
            view.fill("produto-input", form.nome);
            view.fill("tipo-produto-select", form.tipoProduto);
            if ("Animal".equals(form.tipoProduto)) {
                if (form.areaAtuacaoForm != null) {
                    view.fill("area-atuacao-CARNE", form.areaAtuacaoForm.carne);
                    view.fill("area-atuacao-LEITE", form.areaAtuacaoForm.leite);
                    view.fill("area-atuacao-MEL", form.areaAtuacaoForm.mel);
                    view.fill("area-atuacao-OVOS", form.areaAtuacaoForm.ovos);
                    view.fill("area-atuacao-PESCADO", form.areaAtuacaoForm.pescados);
                }
                if (form.classificacaoProdutivaForm != null) {
                    view.fill("classificacao-produtiva-MATERIA_PRIMA", form.classificacaoProdutivaForm.materiaPrima);
                    view.fill("classificacao-produtiva-PRODUTO_FINAL", form.classificacaoProdutivaForm.produtoFinal);
                }
            }
            view.click("nome-unidade-medida-button-0");
            fillModalForm(view, "Nome", form.unidadeMedida);
        }
    }


    @Test
    @ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Testa o fluxo completo de criação e edição de um produto via interface, validando que a atualização dos dados ocorre corretamente e é confirmada com sucesso.",
			sprint = 4,
			createdAt = "11/07/2025")
    @Clean({"Produto:Cachaça",
            "UnidadeMedida:Quilograma"})
    public void testFluxoSimples() {
        LOGGER.trace("Cria um novo produto");
        ProdutoForm form = TestUtils.fromJson(ProdutoForm.class, FILE_PATH + "create.json");

        create(view, form);

        LOGGER.trace("Coloca o novo produto em modo de edição e o inativa.");
        putOnEditMode(view, form);
        this.disableEntity(view);

        LOGGER.trace("Verifica se a edição foi atualizada com sucesso.");
        view.assertDialogMessageContains("Produto atualizado com sucesso");
    }


    @Test
    @ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Verifica se o sistema impede o cadastro e a edição de produtos duplicados, exibindo mensagens de erro adequadas ao tentar reutilizar um nome já existente.",
			sprint = 4,
			createdAt = "11/07/2025")
    @Clean({"Produto:Cachaça",
            "Produto:Café",
            "UnidadeMedida:Quilograma"})
    public void testCadastroDuplicado() {
        LOGGER.trace("Cria um novo produto");
        ProdutoForm form = TestUtils.fromJson(ProdutoForm.class, FILE_PATH + "create.json");
        create(view, form);

        LOGGER.trace("Tenta cadastrar o mesmo produto novamente e espera que o sistema exiba uma mensagem de erro");
        openMenu(view, Menu.PRODUTO);
		view.click(Botao.ADICIONAR_NOVO);
        fillForm(view, form);

		view.click(Botao.ADICIONAR);
		view.assertDialogMessageContains("Já existe um produto com o nome: " + form.nome);
		view.click("header-back-button");

        LOGGER.trace("Cria um produto com nome diferente");
        form.nome = "Café";
        openMenu(view, Menu.PRODUTO);
        view.click(Botao.ADICIONAR_NOVO);
        fillForm(view, form);

        view.click(Botao.ADICIONAR);
        view.assertMessageContains("Produto adicionado com sucesso");
        view.click(Botao.CANCELAR);

        LOGGER.trace("Coloca o novo produto em modo de edição e preenche o formulário.");
        putOnEditMode(view, form);
        form.nome = "Cachaça";
        form.areaAtuacaoForm.carne = false;
        form.classificacaoProdutivaForm.materiaPrima = true;
        fillForm(view, form);

        LOGGER.trace("Faz a edição e verifica e espera que retorne erro de duplicidade.");
		view.click(Botao.SALVAR);
		view.click(Botao.CONFIRMAR);
		view.assertDialogMessageContains(String.format("Já existe um produto com o nome: %s", form.nome));
    }
}