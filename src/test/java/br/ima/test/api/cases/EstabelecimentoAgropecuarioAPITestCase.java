package br.ima.test.api.cases;

import br.ima.test.api.IMAAPITestCase;
import br.zettalenium.test.core.TestUtils;
import br.zettalenium.test.core.db.Clean;
import br.zettalenium.test.core.db.CleanIgnored;
import br.zettalenium.test.core.documentation.ZettaTest;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONObject;
import org.testng.annotations.Test;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

import static br.zettalenium.test.core.BasicRest.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class EstabelecimentoAgropecuarioAPITestCase extends IMAAPITestCase {
	private static final Logger LOGGER = LogManager.getLogger(EstabelecimentoAgropecuarioAPITestCase.class);

	public final static String API_PATH = "/estabelecimentoagropecuario";
	public final static String FILE_PATH = "estabelecimentoagropecuario/";

	@SafeVarargs
	public static JSONObject novo(JSONObject estabelecimentoAgropecuario, Pair<String,Object>... others) {
		LOGGER.trace("Caso 'others' seja diferente de null, sobrescreve o JSON.");
		TestUtils.applyOverrides(estabelecimentoAgropecuario, others);

		LOGGER.trace("Salva um novo Estabelecimento Agropecuário.");
		return post(API_PATH, 201, estabelecimentoAgropecuario, JSONObject.class);
	}

	public static String pegarCodigoIma(String nomeEstabelecimento) {
		String nomeCodificado = URLEncoder.encode(nomeEstabelecimento, StandardCharsets.UTF_8);
		JSONObject response = get(String.format("%s?nomeEstabelecimento=%s", API_PATH, nomeCodificado), 200, null, JSONObject.class);
		if (response == null || response.getJSONArray("content").getJSONObject(0).isNull("codigoIma")) {
			return null;
		}

		return response.getJSONArray("content").getJSONObject(0).getString("codigoIma");
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Verifica se a busca por id retorna os mesmo resultados da busca por todos.",
			sprint = 8,
			createdAt = "18/11/2025")
	@CleanIgnored
	public void testFluxoFindAllAndCheck() {
		LOGGER.trace("Busca todos os estabelecimentos de uma só vez e depois busca um a um. Deve vir os mesmos dados.");
		super.testFluxoFindAllAndCheck(API_PATH, Optional.of("content"));
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida o fluxo básico de criação, consulta e edição de um estabelecimento agropecuário.",
			createdAt = "18/11/2025",
			sprint = 8,
			cards = {2608, 2796})
	@Clean({"PessoaFisica:85215246840",
			"PessoaJuridica:91900830000120",
			"EstabelecimentoAgropecuario:Fazenda Vaca Nervosa"})
	public void testFluxoSimples() {
		LOGGER.trace("Salva uma nova Pessoa Física que será vinculada à Pessoa Jurídica.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva uma nova Pessoa Jurídica que será vinculada ao Estabelecimento.");
		JSONObject pessoaJuridicaCreate = PessoaJuridicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pj1.json"),
				Pair.of("representanteLegalList[0].pessoaFisica.id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Salva um novo estabelecimento agropecuário.");
		JSONObject estabelecimentoAgropecuario = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		JSONObject resultCreate = novo(estabelecimentoAgropecuario,
				Pair.of("pessoaList[0]", pessoaFisicaCreate),
				Pair.of("pessoaList[1]", pessoaJuridicaCreate)
		);
		Integer createdId = resultCreate.optInt("id");
		LOGGER.debug("Created Id: {}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Busca e verifica os dados.");
		JSONObject expectedResult = TestUtils.jsonFromFile(FILE_PATH + "create-result.json");
		expectedResult.put("id", createdId);
		JSONObject resultGet = get(API_PATH + "/" + createdId, 200, null, JSONObject.class);
		this.assertJsonContains(resultGet, expectedResult);

		LOGGER.trace("Edita dados do estabelecimento agropecuário e verifica se a edição foi feita como esperado.");
		resultGet.put("nomeEstabelecimento", "Vaca Nervosa");
		resultGet.put("tipoEstabelecimento", "FAZENDA");
		JSONObject resultPut = put(API_PATH + "/" + createdId, 202, resultGet, JSONObject.class);
		expectedResult.put("version", 1);
		expectedResult.put("tipoEstabelecimento", "FAZENDA");
		expectedResult.put("nomeEstabelecimento", "Fazenda Vaca Nervosa");
		this.assertJsonContains(resultPut, expectedResult);
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida se o sistema impede o cadastro de estabelecimentos sem proprietários ou sem endereço, retornando as mensagens de erro esperadas em ambos os cenários.",
			createdAt = "18/11/2025",
			sprint = 8,
			cards = {2573})
	@Clean({"PessoaFisica:85215246840",
			"PessoaJuridica:27692911000183",
			"EstabelecimentoAgropecuario:Casa Boa Esperança"})
	public void testCamposObrigatorios() {
		LOGGER.trace("Tenta salvar um estabelecimento sem proprietários e espera que retorne erro.");
		JSONObject estabelecimentoAgropecuario = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		String errorMessage = post(API_PATH, 400,  estabelecimentoAgropecuario, JSONObject.class).getJSONArray("errors").getJSONObject(0).getString("message");
		assertContainsOrER(errorMessage,"Estabelecimento agropecuário deve ter pelo menos um produtor/proprietário relacionado");

		LOGGER.trace("Vincula uma pessoa ao estabelecimento.");
		JSONArray pessoaList = new JSONArray();
		pessoaList.put(PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json")));
		estabelecimentoAgropecuario.put("pessoaList", pessoaList);

		LOGGER.trace("Tenta fazer o cadastro sem endereço e espera que retorne erro.");
		estabelecimentoAgropecuario.remove("endereco");
		errorMessage = post(API_PATH, 400, estabelecimentoAgropecuario, JSONObject.class).getJSONArray("errors").getJSONObject(0).getString("message");
		assertContainsOrER(errorMessage, "Endereço é obrigatório");
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida a consistência entre coordenadas e município no cadastro de estabelecimento, garantindo erro quando divergentes e sucesso após a correção.",
			createdAt = "18/11/2025",
			sprint = 8,
			cards = {2490})
	@Clean({"PessoaFisica:09668406079",
			"PessoaJuridica:27692911000183",
			"EstabelecimentoAgropecuario:Casa Boa Esperança"})
	public void testChecagemCoordenadas() {
		LOGGER.trace("Tenta salvar um estabelecimento com coordenadas e município divergentes e espera que retorne erro.");
		JSONArray pessoaList = new JSONArray();
		pessoaList.put(PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create.json")));

		LOGGER.trace("Salva um novo estabelecimento agropecuário.");
		JSONObject estabelecimentoAgropecuario = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		estabelecimentoAgropecuario.put("pessoaList", pessoaList);
		estabelecimentoAgropecuario.getJSONObject("endereco").getJSONObject("localizacao").put("latitude", 40);
		String errorMessage = post(API_PATH, 409, estabelecimentoAgropecuario, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, "As coordenadas informadas não correspondem ao município selecionado");

		LOGGER.trace("Faz a correção das coordenadas e finaliza o cadastro.");
		estabelecimentoAgropecuario.getJSONObject("endereco").getJSONObject("localizacao").put("latitude", -20.39);
		assertNotNull(post(API_PATH, 201, estabelecimentoAgropecuario, JSONObject.class));
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida a regra que impede cadastrar estabelecimentos com área produtiva maior que a área total, garantindo erro e permitindo o cadastro após a correção.",
			createdAt = "18/11/2025",
			sprint = 8,
			cards = {2570, 2572, 2784})
	@Clean({"PessoaFisica:09668406079",
			"PessoaJuridica:27692911000183",
			"EstabelecimentoAgropecuario:Casa Boa Esperança"})
	public void testValidacaoAreaTotal() {
		LOGGER.trace("Tenta salvar um estabelecimento com área total menor que a área produtiva e espera que retorne erro.");
		JSONArray pessoaList = new JSONArray();
		pessoaList.put(PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(PessoaFisicaAPITestCase.FILE_PATH + "create.json")));

		LOGGER.trace("Salva um novo estabelecimento agropecuário.");
		JSONObject estabelecimentoAgropecuario = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		estabelecimentoAgropecuario.put("pessoaList", pessoaList);
		estabelecimentoAgropecuario.put("areaTotal", 100);
		String errorMessage = post(API_PATH, 400, estabelecimentoAgropecuario, JSONObject.class).getJSONArray("errors").getJSONObject(0).getString("message");
		assertContainsOrER(errorMessage, "A área produtiva não pode ser maior do que a área total");

		LOGGER.trace("Faz a correção da área e finaliza o cadastro.");
		estabelecimentoAgropecuario.put("areaTotal", 5000000);
		assertNotNull(post(API_PATH, 201, estabelecimentoAgropecuario, JSONObject.class));
	}

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Verifica a regra que impede inativar uma pessoa vinculada a um estabelecimento ativo, permitindo a inativação somente após o estabelecimento também ser desativado.",
			createdAt = "18/11/2025",
			sprint = 8,
			cards = {2581, 2582})
	@Clean({"PessoaFisica:85215246840",
			"PessoaFisica:09668406079",
			"EstabelecimentoAgropecuario:Casa Boa Esperança"})
	public void testValidacaoVinculoProdutorEstabelecimento() {
		LOGGER.trace("Salva uma nova Pessoa Física que será vinculada ao Estabelecimento Agropecuário.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva um novo estabelecimento agropecuário.");
		JSONObject resultCreate = novo(TestUtils.jsonFromFile(FILE_PATH + "create.json"),
				Pair.of("pessoaList[0].id", pessoaFisicaCreate.getInt("id")),
				Pair.of("pessoaList[0].version", pessoaFisicaCreate.getInt("version")));
		Integer createdId = resultCreate.optInt("id");

		LOGGER.debug("Created Id: {}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Faz a busca pela pessoa vinculada ao estabelecimento.");
		Integer pessoaId = resultCreate.getJSONArray("pessoaList").getJSONObject(0).optInt("id");
		assertNotNull(pessoaId);
		JSONObject pessoaFisica = get(PessoaFisicaAPITestCase.API_PATH + "/" + pessoaId, 200, null, JSONObject.class);
		assertEquals(pessoaFisica.get("id"), pessoaId);

		LOGGER.trace("Tenta desativar a pessoa e espera erro.");
		pessoaFisica.put("status","INATIVO");
		String errorMessage = put(PessoaFisicaAPITestCase.API_PATH + "/" + pessoaId, 409, pessoaFisica, JSONObject.class).getString("message");
		this.assertContainsOrER(errorMessage,"Não é possível inativar a Pessoa Física. Ela está associada a um ou mais Estabelecimentos Agropecuários que se encontram ATIVOS");

		LOGGER.trace("Desativa o estabelecimento.");
		JSONObject estabelecimentoAgropecuario = get(API_PATH + "/" + createdId, 200, null, JSONObject.class);
		estabelecimentoAgropecuario.put("nomeEstabelecimento", "Boa Esperança");
		estabelecimentoAgropecuario.put("status","INATIVO");
		put(API_PATH + "/" + createdId, 202, estabelecimentoAgropecuario, JSONObject.class);

		LOGGER.trace("Desativa a pessoa, dessa vez, esperando sucesso.");
		assertNotNull(put(PessoaFisicaAPITestCase.API_PATH + "/" + pessoaId, 200, pessoaFisica, JSONObject.class));
	}
}
