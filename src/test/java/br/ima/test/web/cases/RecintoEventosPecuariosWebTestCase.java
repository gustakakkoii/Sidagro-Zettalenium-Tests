package br.ima.test.web.cases;

import br.ima.test.api.cases.PessoaFisicaAPITestCase;
import br.ima.test.db.Consultas;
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

import java.util.List;
import java.util.Map;

public class RecintoEventosPecuariosWebTestCase extends IMAWebTestCase {
    private final static Logger LOGGER = LogManager.getLogger(RecintoEventosPecuariosWebTestCase.class);
    private final static String FILE_PATH = "recintoeventospecuarios/";

    @Builder(toBuilder = true)
    public static class RecintoEventosPecuariosForm {
        private InformacoesBasicasForm informacoesBasicasForm;
        private List<ProprietarioForm> proprietarioFormList;
        private InformacoesEnderecoForm informacoesEnderecoForm;
        private List<InformacoesContatoForm> informacoesContatoFormList;
        private List<AnexoForm> anexoFormList;
        private String codigoIBGE;
        private String status;

        public static class InformacoesBasicasForm {
            private String nomeRecinto;
            private String tipoRecinto;
            private String outro;
            private String unidadeMedidaAreas;
            private Double areaAlojamentoAnimais;
            private Double capacidadeLotacaoBovinos;
            private Boolean aptoDescansoAnimal;
        }

        public static class InformacoesContatoForm {
            private String tipoContato;
            private String contato;
        }

        public RecintoEventosPecuariosSearchForm toSearchForm() {
            return RecintoEventosPecuariosSearchForm.builder()
                    .nomeRecinto(this.informacoesBasicasForm.nomeRecinto)
                    .tipoRecinto(this.informacoesBasicasForm.tipoRecinto)
                    .proprietarioForm(this.proprietarioFormList.get(0))
                    .codigoIBGE(this.codigoIBGE)
                    .status(this.status)
                    .build();
        }
    }

    private static final Map<String, String> MAP = Map.of(
            "Parque de Exposição", "PARQUE_EXPOSICAO",
            "Tatersal para Leilões", "TARTERSAL_LEILOES",
            "Outro", "OUTRO"
    );

    @Builder
    public static class RecintoEventosPecuariosSearchForm {
        private String nomeRecinto;
        private String tipoRecinto;
        private ProprietarioForm proprietarioForm;
        private String codigoIBGE;
        private String status;
    }

    private static String gerarCodigoImaRecinto(String codigoIBGE, Long id) {
        return codigoIBGE + String.format("%03d", id);
    }

    public static void create(final IMAFrontEnd view, final RecintoEventosPecuariosForm form) {
        LOGGER.trace("Criando um novo Recinto de Eventos Pecuários.");
        openMenu(view, Menu.RECINTO_EVENTOS_PECUARIOS);
        view.click(Botao.ADICIONAR_NOVO);

        fillForm(view, form);

        view.click(Botao.ADICIONAR);
        view.assertMessageContains("Estabelecimento/Recinto de Eventos Pecuários Adicionado com Sucesso");

        checkOnDataBase(form);
    }

    public static void find(final IMAFrontEnd view, final RecintoEventosPecuariosSearchForm form) {
        LOGGER.trace("Buscando um novo Recinto de Eventos Pecuários.");
        openMenu(view, Menu.RECINTO_EVENTOS_PECUARIOS);

        view.click(Botao.FILTRAR);

        view.fill("search-input", form.nomeRecinto);
        view.fill("tipo-estabelecimento-select", form.tipoRecinto);
        fillModalByNome(view, "proprietario-button", form.proprietarioForm);
        view.fill("situacao-select", form.status);

        view.click("pesquisar-button");
        view.assertListSizeOnResultTable(1);

        view.assertResultsOnResultTable(
                Pair.of("Nome", form.nomeRecinto),
                Pair.of("Proprietários", String.format("%s - %s", TestUtils.formatCpfWithMask(form.proprietarioForm.getDocumentoProprietario()), form.proprietarioForm.getNomeProprietario())),
                Pair.of("Situação", form.status)
        );
    }

    public static void putOnEditMode(final IMAFrontEnd view, final RecintoEventosPecuariosSearchForm form) {
        LOGGER.trace("Faz a busca pelo Recinto de Eventos Pecuários e, caso encontre, clica para editar.");
        find(view, form);

        view.selectOnResultTable(
                Pair.of("Nome", form.nomeRecinto),
                Pair.of("Proprietários", String.format("%s - %s", TestUtils.formatCpfWithMask(form.proprietarioForm.getDocumentoProprietario()), form.proprietarioForm.getNomeProprietario())),
                Pair.of("Situação", form.status)
        );

        view.assertFieldValue("codigo-ima-input", gerarCodigoImaRecinto(form.codigoIBGE, Consultas.obterIdRecintoEventoPecuarioPeloCampoNome(form.nomeRecinto)));
    }

    public static void fillForm(final IMAFrontEnd view, final RecintoEventosPecuariosForm form) {
        LOGGER.trace("Preenchendo formulário de informações básicas.");
        if (form.informacoesBasicasForm != null) {
            view.fill("nome-input", form.informacoesBasicasForm.nomeRecinto);
            view.fill("tipo-estabelecimento-recinto-select", form.informacoesBasicasForm.tipoRecinto);
            view.fill("unidade-medida-area-select", form.informacoesBasicasForm.unidadeMedidaAreas);
            view.fill("area-alojamento-animais-input", form.informacoesBasicasForm.areaAlojamentoAnimais);
            view.fill("capacidade-lotação-bovideos-input", form.informacoesBasicasForm.capacidadeLotacaoBovinos);
            view.fill("recebimento-animais-descanso-radio", TestUtils.toSimNao(form.informacoesBasicasForm.aptoDescansoAnimal));
        }

        LOGGER.trace("Preenchendo formulário de Proprietŕarios.");
        if (!form.proprietarioFormList.isEmpty()) {
            for (int i = 0; i < form.proprietarioFormList.size(); i++) {
                LOGGER.trace("Abrindo e preenchendo modal de busca por nome");
                fillModalByNome(view, String.format("proprietario-nome-btn-%d", i), form.proprietarioFormList.get(i));
            }
        }

        LOGGER.trace("Preenchendo modal de Informações de Localização");
        fillEnderecoForm(view, form.informacoesEnderecoForm);

        LOGGER.trace("Preenchendo modal de Informações de Contato.");
        if (form.informacoesContatoFormList != null) {
            for (int i = 0; i < form.informacoesContatoFormList.size(); i++) {
                view.fill(String.format("tipo-contato-select-obrigatorio-%d", i), form.informacoesContatoFormList.get(i).tipoContato);
                view.fill(String.format("contato-input-obrigatorio-%d", i), form.informacoesContatoFormList.get(i).contato);

                LOGGER.trace("Caso não seja o primeiro nem o último registro, adiciona um novo contato.");
                if (i != 0 && i < form.informacoesContatoFormList.size() - 1) {
                    view.click("adicionar-contato-button");
                }
            }
        }

        LOGGER.trace("Anexando arquivo.");
        fillAnexoForm(view, form.anexoFormList);
    }

    public static void checkOnDataBase(RecintoEventosPecuariosForm form) {
        //TODO[Joao]: A entidade ainda não possui um campo para garantir a unicidade. Sabemos que vai ter, mas ainda não foi especificado qual será. Quando for definido vamos refazer essa função.
        Long idRecinto = Consultas.obterIdRecintoEventoPecuarioPeloCampoNome(form.informacoesBasicasForm.nomeRecinto);

        ZettaAssertions.assertResultInDBMS(
                new SQL("recintoeventopecuario-check.sql").addParam("codigoIma", gerarCodigoImaRecinto(form.codigoIBGE, idRecinto)),
                form.informacoesBasicasForm.nomeRecinto,
                MAP.get(form.informacoesBasicasForm.tipoRecinto),
                TestUtils.removeAccentsAndToUpper(form.informacoesBasicasForm.unidadeMedidaAreas),
                form.informacoesBasicasForm.areaAlojamentoAnimais,
                form.informacoesBasicasForm.capacidadeLotacaoBovinos,
                form.informacoesBasicasForm.aptoDescansoAnimal,
                form.status.toUpperCase()
                );
    }

    @Test
    @ZettaTest(qaAnalyst = "João Victor de Morais",
            description = "Verifica o fluxo de criação e edição de um recinto de eventos pecuários, garantindo que os dados atualizados sejam salvos com sucesso.",
            createdAt = "15/12/2025",
            sprint = 10,
            cards = {3174, 3202, 3208, 3221})
    @Clean({"RecintoEventosPecuarios:Recinto de Eventos Agropecuários Central",
            "PessoaFisica:09668406079"})
    public void testFluxoSimples() {
        LOGGER.trace("Criando uma Pessoa Física através da API.");
        PessoaFisicaAPITestCase.novo((TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create.json")));

        LOGGER.trace("Cria um novo recinto para eventos pecuários.");
        RecintoEventosPecuariosForm form = TestUtils.fromJson(RecintoEventosPecuariosForm.class, FILE_PATH + "create.json");
        create(view, form);

        LOGGER.trace("Coloca o novo Recinto em modo de edição e preenche o formulário.");
        putOnEditMode(view, form.toSearchForm());
        view.fill("unidade-medida-area-select", "Metros Quadrados");

        LOGGER.trace("Inativa o Recinto e verifica se a edição foi concluída.");
        this.disableEntity(view);
        view.assertDialogMessageContains("Estabelecimento/Recinto de Eventos Pecuários Atualizado com Sucesso");
    }

    @Test
    @ZettaTest(qaAnalyst = "João Victor de Morais",
            description = "Verifica a validação de vínculos ao tentar inativar uma pessoa física quando associada a um recinto de eventos pecuários ativo, permitindo a inativação somente após o recinto ser desativado.",
            createdAt = "16/12/2025",
            sprint = 10)
    @Clean({"RecintoEventosPecuarios:Recinto de Eventos Agropecuários Central",
            "PessoaFisica:09668406079"})
    public void testValidacaoVinculos() {
        LOGGER.trace("Criando uma Pessoa Física através da API.");
        PessoaFisicaAPITestCase.novo((TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create.json")));

        LOGGER.trace("Cria um novo recinto para eventos pecuários.");
        RecintoEventosPecuariosForm form = TestUtils.fromJson(RecintoEventosPecuariosForm.class, FILE_PATH + "create.json");
        create(view, form);

        LOGGER.trace("Tenta inativar a pessoa vinculada a ele e espera que retorne erro.");
        PessoaFisicaWebTestCase.PessoaFisicaSearchForm searchPessoa = TestUtils.fromJson(PessoaFisicaWebTestCase.PessoaFisicaSearchForm.class, PessoaFisicaWebTestCase.FILE_PATH + "search-representante.json");
        PessoaFisicaWebTestCase.putOnEditMode(view, searchPessoa);
        this.disableEntity(view);
        view.assertDialogMessageContains("Não é possível inativar a Pessoa Física. Ela está associada a um ou mais Recintos de Eventos Pecuários que se encontram ATIVOS.");

        LOGGER.trace("Inativa o novo recinto.");
        putOnEditMode(view, form.toSearchForm());
        this.disableEntity(view);
        view.assertDialogMessageContains("Estabelecimento/Recinto de Eventos Pecuários Atualizado com Sucesso");

        LOGGER.trace("Tenta novamente inativar a pessoa física vinculada ao recinto, dessa vez esperando mensagem de sucesso.");
        PessoaFisicaWebTestCase.putOnEditMode(view, searchPessoa);
        this.disableEntity(view);
        view.assertDialogMessageContains("Pessoa Física Atualizada com Sucesso");
    }

    @Test
    @ZettaTest(qaAnalyst = "João Victor de Morais",
            description = "Verifica a validação da obrigatoriedade de ao menos um produtor no cadastro de recinto de eventos pecuários, garantindo erro quando o produtor não é informado e sucesso após o preenchimento correto.",
            createdAt = "15/12/2025",
            sprint = 10)
    @Clean({"RecintoEventosPecuarios:Recinto de Eventos Agropecuários Central",
            "PessoaFisica:09668406079"})
    public void testCamposObrigatorios() {
        LOGGER.trace("Cria uma pessoa física através do backend.");
        PessoaFisicaAPITestCase.novo((TestUtils.jsonFromFile("pessoafisica/create.json")));

        LOGGER.trace("Tenta fazer o cadastro de um novo recinto para eventos pecuários sem o produtor e espera que retorne erro.");
        RecintoEventosPecuariosForm form = TestUtils.fromJson(RecintoEventosPecuariosForm.class, FILE_PATH + "create.json");
        ProprietarioForm proprietarioForm = form.proprietarioFormList.get(0);
        form.proprietarioFormList.remove(0);
        openMenu(view, Menu.RECINTO_EVENTOS_PECUARIOS);
        view.click(Botao.ADICIONAR_NOVO);
        fillForm(view, form);

        LOGGER.trace("Verifica se o sistema exibiu a mensagem de erro corretamente.");
        view.click(Botao.ADICIONAR);
        view.assertRequiredField("proprietario-nome-btn-0");

        LOGGER.trace("Preenche o campo e finaliza o cadastro.");
        fillModalByNome(view, "proprietario-nome-btn-0", proprietarioForm);
        view.click(Botao.ADICIONAR);
        view.assertMessageContains("Estabelecimento/Recinto de Eventos Pecuários Adicionado com Sucesso");
    }
}
