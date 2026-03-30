package br.ima.test.api.cases;

import br.ima.test.api.IMAAPITestCase;
import br.zettalenium.test.core.TestUtils;
import br.zettalenium.test.core.db.Clean;
import br.zettalenium.test.core.db.CleanIgnored;
import br.zettalenium.test.core.documentation.ZettaTest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONObject;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Optional;

import static br.zettalenium.test.core.BasicRest.*;

public class TreinoGustavoAPITestCase extends IMAAPITestCase {
    private static final Logger LOGGER = LogManager.getLogger(TreinoGustavoAPITestCase.class);

    protected final static String API_PATH = "/praga";
    protected final static String FILE_PATH = "praga/";

    @Test
    @ZettaTest(
            qaAnalyst = "Gustavo Almeida",
            description = "",
            createdAt = "26/03/2026",
            sprint = 0
    )
    @CleanIgnored
    public void testFluxoFindAllAndCheck(){
        LOGGER.trace("Busca todas as Pragas e depois busca uma a uma. Deve vir os mesmos dados");
        super.testFluxoFindAllAndCheck(API_PATH, Optional.of("content"));
    }

    @Test
    @ZettaTest(
            qaAnalyst = "Gustavo Almeida",
            description = "Teste de fluxo simples de praga: criar, buscar e editar",
            createdAt = "26/03/2026",
            sprint = 0
    )
    @Clean({"praga:Neymar Junior"})
    public void testeCicloDeVidaPraga(){
        LOGGER.trace("Cria o registro de uma nova praga");                                                  //Imprime no log
        JSONObject praga = TestUtils.jsonFromFile(FILE_PATH + "create.json");                   //busca o json na pasta rest e guarda numa variavel
        JSONObject resultPost = post(API_PATH, 201, praga, JSONObject.class);            //faz um post usando o json e experando o código 201
        Integer id = resultPost.optInt("id");                                                          //guarda o id da praga criada
        LOGGER.debug("Created id: {}", id);                                                        //imprime o id no log

        LOGGER.trace("Busca a praga criada e verifica se os dados estão corretos");
        JSONObject pragaEsperada = TestUtils.jsonFromFile(FILE_PATH + "create-result.json");
        pragaEsperada.put("id", id);
        JSONObject resultGet = get(API_PATH + '/' + id, 200, null, JSONObject.class);
        this.assertJsonContains(resultGet, pragaEsperada);

        LOGGER.trace("Altera campos e verifica se a alteração persistiu");
        praga.put("nomePopular", "Ex da Bruna Marquezine");
        praga.put("nomeCientifico", "Neymar Junior");
        praga.put("status", "INATIVO");
        JSONObject resultPut = put(API_PATH + '/' + id, 200, praga, JSONObject.class);
        this.assertJsonContains(resultPut, praga);
    }

    @Test
    @ZettaTest(
            qaAnalyst = "Gustavo Almeida",
            description = "Testa que não é possivel cadastrar duas pragas com o mesmo nome",
            createdAt = "26/03/2026",
            sprint = 0
    )
    @Clean({"praga:ExemplariusPragus"})
    public void deveBloquearPragasComMesmoNome(){
        LOGGER.trace("Cadastrando praga");
        JSONObject praga = TestUtils.jsonFromFile(FILE_PATH + "create.json");
        post(API_PATH, 201, praga, JSONObject.class);

        LOGGER.trace("Tentando Cadastrar outra praga com o mesmo nome cientifico");
        praga.put("nomePopular", "Ex da Bruna Marquezine");
        post(API_PATH, 409, praga, JSONObject.class);
    }

    @Test(dataProvider = "permutacoesInvalidas")
    @ZettaTest(
            qaAnalyst = "Gustavo Almeida",
            description = "Testando campos obrigatórios Inválidos",
            createdAt = "26/03/2026",
            sprint = 0
    )
    @CleanIgnored
    public void deveValidarCamposObrigatóriosEInvalidos(String campo, Object valorInvalido, Integer code) {
        LOGGER.trace("Testando campo [{}] com valor [{}]", campo, valorInvalido);
        JSONObject praga = TestUtils.jsonFromFile(FILE_PATH + "create.json");

        if (valorInvalido == null)
            praga.remove(campo); // Testa ausência do campo
        else
            praga.put(campo, valorInvalido); // Testa valor vazio "" ou "INVALIDO"

        post(API_PATH, code, praga, JSONObject.class);
    }

    //achei isso aqui na net achei um máximo kkk
    @DataProvider(name = "permutacoesInvalidas")
    public Object[][] gerarPermutacoes() {
        return new Object[][] {
                { "nomePopular", "", 400 },         // Vazio
                { "nomeCientifico", null, 400 },    // Ausente
                { "status", "INVALIDO", 500 },      // Valor fora do Enum/Regra
                { "status", "", 500 },              // Status vazio
        };
    }
}
