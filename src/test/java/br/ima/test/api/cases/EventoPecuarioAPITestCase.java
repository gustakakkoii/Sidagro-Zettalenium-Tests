package br.ima.test.api.cases;

import static br.zettalenium.test.core.BasicRest.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Optional;

import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONObject;
import org.testng.annotations.Test;

import br.ima.test.api.IMAAPITestCase;
import br.zettalenium.test.core.TestUtils;
import br.zettalenium.test.core.db.Clean;
import br.zettalenium.test.core.db.CleanIgnored;
import br.zettalenium.test.core.documentation.ZettaTest;

public class EventoPecuarioAPITestCase extends IMAAPITestCase {
	private static final Logger LOGGER = LogManager.getLogger(EventoPecuarioAPITestCase.class);

	public final static String API_PATH = "/eventopecuario";
	public final static String FILE_PATH = "eventopecuario/";

	@SafeVarargs
	public static JSONObject novo(JSONObject eventoPecuario, Pair<String,Object>... others) {
		LOGGER.trace("Caso 'others' seja diferente de null, sobrescreve o JSON.");
		TestUtils.applyOverrides(eventoPecuario, others);

		LOGGER.trace("Salva um novo Evento Pecuário.");
		return post(API_PATH, 201, eventoPecuario, JSONObject.class);
	}

	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinícius Pereira",
			description = "Método que busca todos e confere se o busca individual retorna os mesmos resultados",
			createdAt = "05/02/2026",
			sprint = 12)
	@CleanIgnored()
	public void testFluxoFindAllAndCheck() {
		LOGGER.trace("Buscando todos os eventos e depois buscando individualmente para comparar os resultados.");
		super.testFluxoFindAllAndCheck(API_PATH, Optional.of("content"));
	}

	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinícius Pereira",
			description = "Valida o fluxo básico de criação, consulta e edição de um evento pecuário.",
			createdAt = "05/02/2026",
			sprint = 12)
	@Clean({"EventoPecuario:Evento Editado via API",
			"RecintoEventosPecuarios:ExpoLavras Teste API",
			"PromotoraEventosPecuarios:91900830000120",
			"ProfissionalAreaAnimal:85215246840",
			"Especie:5300100212",
			"PessoaFisica:85215246840",
			"PessoaJuridica:91900830000120",
			"EstabelecimentoAgropecuario:Casa Boa Esperança"})
	public void testFluxoSimples() {
		LOGGER.trace("Salva uma nova pessoa física.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva um novo profissional da área animal.");
		JSONObject profissionalAnimalCreate = ProfissionalAnimalAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "profissional-animal.json"),
				Pair.of("pessoaFisica.id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Salva uma nova pessoa jurídica");
		JSONObject pessoaJuridicaCreate = PessoaJuridicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pj1.json"),
				Pair.of("representanteLegalList[0].pessoaFisica.id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Salva uma nova promotora de eventos pecuários.");
		JSONObject promotoraEventosCreate = PromotoraEventosPecuariosAPITestCase.novo(TestUtils.jsonFromFile(PromotoraEventosPecuariosAPITestCase.FILE_PATH + "create.json"),
				Pair.of("proprietario.id", pessoaJuridicaCreate.getInt("id"))
		);

		LOGGER.trace("Salva um novo recinto de eventos pecuários.");
		JSONObject recintoEventosCreate = RecintoEventosPecuariosAPITestCase.novo(TestUtils.jsonFromFile(RecintoEventosPecuariosAPITestCase.FILE_PATH + "create.json"),
				Pair.of("pessoaList[0].id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Salva um novo estabelecimento agropecuário.");
		JSONObject estabelecimentoAgropecuarioCreate = EstabelecimentoAgropecuarioAPITestCase.novo(TestUtils.jsonFromFile(EstabelecimentoAgropecuarioAPITestCase.FILE_PATH + "create.json"),
				Pair.of("pessoaList[0]", pessoaFisicaCreate)
		);

		LOGGER.trace("Salva uma nova espécie.");
		JSONObject especieCreate = EspecieAPITestCase.novo(TestUtils.jsonFromFile(EspecieAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Criando o Evento Pecuário.");
		JSONObject resultCreate = novo(TestUtils.jsonFromFile(FILE_PATH + "create-evento-pecuario.json"),
				Pair.of("promotoraEventosPecuarios.id", promotoraEventosCreate.getInt("id")),
				Pair.of("recintoEventoPecuario.id", recintoEventosCreate.getInt("id")),
				Pair.of("estabelecimentoAgropecuario.id", estabelecimentoAgropecuarioCreate.getInt("id")),
				Pair.of("profissionalAreaAnimal[0].id", profissionalAnimalCreate.getInt("id")),
				Pair.of("especie[0].id", especieCreate.getInt("id"))
		);
		Integer createdId = resultCreate.optInt("id");
		LOGGER.debug("Evento Pecuário criado com id={}", createdId);
		assertNotNull(createdId);

		LOGGER.trace("Busca e verifica os dados");
		JSONObject expectedResult = TestUtils.jsonFromFile(FILE_PATH + "create-evento-result.json");
		expectedResult.put("id", createdId);
		expectedResult.getJSONObject("promotoraEventosPecuarios").put("id", resultCreate.getJSONObject("promotoraEventosPecuarios").getInt("id"));
		expectedResult.getJSONObject("recintoEventoPecuario").put("id", resultCreate.getJSONObject("recintoEventoPecuario").getInt("id"));
		expectedResult.getJSONArray("especie").getJSONObject(0).put("id", resultCreate.getJSONArray("especie").getJSONObject(0).getInt("id"));
		expectedResult.getJSONArray("profissionalAreaAnimal").getJSONObject(0).put("id", resultCreate.getJSONArray("profissionalAreaAnimal").getJSONObject(0).getInt("id"));
		JSONObject resultGet = get(API_PATH + "/" + createdId, 200, null, JSONObject.class);
		this.assertJsonContains(resultGet, expectedResult);

		LOGGER.trace("Editando o Evento Pecuário alterando o nome do evento.");
		JSONObject updateJson = TestUtils.jsonFromFile(FILE_PATH + "create-evento-pecuario.json");
		updateJson.put("id", createdId);
		updateJson.getJSONObject("promotoraEventosPecuarios").put("id", resultCreate.getJSONObject("promotoraEventosPecuarios").getInt("id"));
		updateJson.getJSONObject("recintoEventoPecuario").put("id", resultCreate.getJSONObject("recintoEventoPecuario").getInt("id"));
		updateJson.getJSONArray("especie").getJSONObject(0).put("id", resultCreate.getJSONArray("especie").getJSONObject(0).getInt("id"));
		updateJson.getJSONArray("profissionalAreaAnimal").getJSONObject(0).put("id", resultCreate.getJSONArray("profissionalAreaAnimal").getJSONObject(0).getInt("id"));
		String novoNome = "Evento Editado via API";
		updateJson.put("nomeEvento", novoNome);
		JSONObject resultPut = put(API_PATH + "/" + createdId, 202, updateJson, JSONObject.class);

		LOGGER.trace("Validando se a edição foi realizada corretamente.");
		JSONObject expectedPut = new JSONObject();
		expectedPut.put("id", createdId).put("version", 1).put("nomeEvento", novoNome);
		this.assertJsonContains(resultPut, expectedPut);
	}


	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinícius Pereira",
			description = "Valida que não é possível cadastrar o mesmo Evento Pecuário duas vezes.",
			createdAt = "06/02/2026",
			sprint = 12)
	@Clean({"EventoPecuario:Torneio de Pássaros Teste API",
			"RecintoEventosPecuarios:ExpoLavras Teste API",
			"PromotoraEventosPecuarios:91900830000120",
			"ProfissionalAreaAnimal:85215246840",
			"Especie:5300100212",
			"PessoaFisica:85215246840",
			"PessoaJuridica:91900830000120",
			"EstabelecimentoAgropecuario:Casa Boa Esperança"})
	public void testValidacaoEventoPecuarioDuplicado() {
		LOGGER.trace("Salva uma nova pessoa física.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva um novo profissional da área animal.");
		JSONObject profissionalAnimalCreate = ProfissionalAnimalAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "profissional-animal.json"),
				Pair.of("pessoaFisica.id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Salva uma nova pessoa jurídica");
		JSONObject pessoaJuridicaCreate = PessoaJuridicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pj1.json"),
				Pair.of("representanteLegalList[0].pessoaFisica.id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Salva uma nova promotora de eventos pecuários.");
		JSONObject promotoraEventosCreate = PromotoraEventosPecuariosAPITestCase.novo(TestUtils.jsonFromFile(PromotoraEventosPecuariosAPITestCase.FILE_PATH + "create.json"),
				Pair.of("proprietario.id", pessoaJuridicaCreate.getInt("id"))
		);

		LOGGER.trace("Salva um novo recinto de eventos pecuários.");
		JSONObject recintoEventosCreate = RecintoEventosPecuariosAPITestCase.novo(TestUtils.jsonFromFile(RecintoEventosPecuariosAPITestCase.FILE_PATH + "create.json"),
				Pair.of("pessoaList[0].id", pessoaFisicaCreate.getInt("id"))
		);

		LOGGER.trace("Salva um novo estabelecimento agropecuário.");
		JSONObject estabelecimentoAgropecuarioCreate = EstabelecimentoAgropecuarioAPITestCase.novo(TestUtils.jsonFromFile(EstabelecimentoAgropecuarioAPITestCase.FILE_PATH + "create.json"),
				Pair.of("pessoaList[0]", pessoaFisicaCreate)
		);

		LOGGER.trace("Salva uma nova espécie.");
		JSONObject especieCreate = EspecieAPITestCase.novo(TestUtils.jsonFromFile(EspecieAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Criando o Evento Pecuário.");
		JSONObject resultCreate = novo(TestUtils.jsonFromFile(FILE_PATH + "create-evento-pecuario.json"),
				Pair.of("promotoraEventosPecuarios.id", promotoraEventosCreate.getInt("id")),
				Pair.of("recintoEventoPecuario.id", recintoEventosCreate.getInt("id")),
				Pair.of("estabelecimentoAgropecuario.id", estabelecimentoAgropecuarioCreate.getInt("id")),
				Pair.of("profissionalAreaAnimal[0].id", profissionalAnimalCreate.getInt("id")),
				Pair.of("especie[0].id", especieCreate.getInt("id"))
		);
		Integer createdId = resultCreate.optInt("id");
		assertNotNull(createdId);

		LOGGER.trace("Tenta salvar novamente e espera que o sistema retorne erro.");
		resultCreate.remove("id");

		LOGGER.trace("Validando se a mensagem de erro de duplicidade é retornada corretamente.");
		String errorMessage = post(API_PATH, 409, resultCreate, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, "Já existe um Evento Pecuário cadastrado com o mesmo nome e período");
	}


	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinícius Pereira",
			description = "Valida que em Evento com Atividade 'Leilão' e espécie do grupo 'Bovídeos', o campo 'Tipo de Leilão' é obrigatório e, ao preencher, a edição ocorre corretamente.",
			createdAt = "06/02/2026",
			sprint = 12)
	@Clean({"EventoPecuario:Torneio de Pássaros Teste API",
			"RecintoEventosPecuarios:ExpoLavras Teste API",
			"PromotoraEventosPecuarios:91900830000120",
			"ProfissionalAreaAnimal:85215246840",
			"Especie:5300100212",
			"PessoaFisica:85215246840",
			"PessoaJuridica:91900830000120",
			"EstabelecimentoAgropecuario:Casa Boa Esperança"})
	public void testTipoLeilaoObrigatorio() {
		LOGGER.trace("Salva uma nova pessoa física.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva um novo profissional da área animal.");
		JSONObject profissionalAnimalCreate = ProfissionalAnimalAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "profissional-animal.json"),
				Pair.of("pessoaFisica.id", pessoaFisicaCreate.getInt("id")),
				Pair.of("pessoaFisica.version", pessoaFisicaCreate.getInt("version"))
		);

		LOGGER.trace("Salva uma nova pessoa jurídica");
		JSONObject pessoaJuridicaCreate = PessoaJuridicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pj1.json"),
				Pair.of("representanteLegalList[0].pessoaFisica.id", pessoaFisicaCreate.getInt("id")),
				Pair.of("representanteLegalList[0].pessoaFisica.version", pessoaFisicaCreate.getInt("version"))
		);

		LOGGER.trace("Salva uma nova promotora de eventos pecuários.");
		JSONObject promotoraEventosCreate = PromotoraEventosPecuariosAPITestCase.novo(TestUtils.jsonFromFile(PromotoraEventosPecuariosAPITestCase.FILE_PATH + "create.json"),
				Pair.of("proprietario.id", pessoaJuridicaCreate.getInt("id")),
				Pair.of("proprietario.version", pessoaJuridicaCreate.getInt("version"))
		);

		LOGGER.trace("Salva um novo recinto de eventos pecuários.");
		JSONObject recintoEventosCreate = RecintoEventosPecuariosAPITestCase.novo(TestUtils.jsonFromFile(RecintoEventosPecuariosAPITestCase.FILE_PATH + "create.json"),
				Pair.of("pessoaList[0].id", pessoaFisicaCreate.getInt("id")),
				Pair.of("pessoaList[0].version", pessoaFisicaCreate.getInt("version"))
		);

		LOGGER.trace("Salva um novo estabelecimento agropecuário.");
		JSONObject estabelecimentoAgropecuarioCreate = EstabelecimentoAgropecuarioAPITestCase.novo(TestUtils.jsonFromFile(EstabelecimentoAgropecuarioAPITestCase.FILE_PATH + "create.json"),
				Pair.of("pessoaList[0]", pessoaFisicaCreate)
		);

		LOGGER.trace("Salva uma nova espécie.");
		JSONObject especieCreate = EspecieAPITestCase.novo(TestUtils.jsonFromFile(EspecieAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Criando o Evento Pecuário.");
		JSONObject resultCreate = novo(TestUtils.jsonFromFile(FILE_PATH + "create-evento-pecuario.json"),
				Pair.of("promotoraEventosPecuarios.id", promotoraEventosCreate.getInt("id")),
				Pair.of("promotoraEventosPecuarios.version", promotoraEventosCreate.getInt("version")),
				Pair.of("recintoEventoPecuario.id", recintoEventosCreate.getInt("id")),
				Pair.of("recintoEventoPecuario.version", recintoEventosCreate.getInt("version")),
				Pair.of("estabelecimentoAgropecuario.id", estabelecimentoAgropecuarioCreate.getInt("id")),
				Pair.of("estabelecimentoAgropecuario.version", estabelecimentoAgropecuarioCreate.getInt("version")),
				Pair.of("profissionalAreaAnimal[0].id", profissionalAnimalCreate.getInt("id")),
				Pair.of("profissionalAreaAnimal[0].version", profissionalAnimalCreate.getInt("version")),
				Pair.of("especie[0].id", especieCreate.getInt("id")),
				Pair.of("especie[0].version", especieCreate.getInt("version"))
		);
		Integer createdId = resultCreate.optInt("id");
		assertNotNull(createdId);

		LOGGER.trace("Buscando o Evento criado para obter a versão e os dados atuais para edição.");
		JSONObject resultGet = get(API_PATH + "/" + createdId, 200, null, JSONObject.class);

		LOGGER.trace("Criando a Espécie do grupo Bovídeos para ativar a regra de obrigatoriedade do Tipo de Leilão.");
		JSONObject especieBovideo = EspecieAPITestCase.novo(TestUtils.jsonFromFile(EspecieAPITestCase.FILE_PATH + "create-especie-exploracao.json"));

		LOGGER.trace("Preparando o JSON de atualização para configurar o cenário de leilão + bovideos e remover o Tipo de Leilão.");
		JSONObject updateJson = new JSONObject(resultGet.toString());
		updateJson.put("tipoEventoPecuario", "COM_FINALIDADE_COMERCIAL");
		updateJson.put("atividadeEventoComercial", "LEILAO");
		updateJson.getJSONArray("especie").getJSONObject(0).put("id", especieBovideo.getInt("id")).put("version", especieBovideo.getInt("version"));
		updateJson.remove("tipoLeilao");

		LOGGER.trace("Tentando editar e esperando erro por ausência do Tipo de Leilão.");
		String errorMessage = put(API_PATH + "/" + createdId, 409, updateJson, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, "O tipo do leilão não pode ser nulo quando a atividade do evento comercial for leilão");

		LOGGER.trace("Preenchendo o Tipo de Leilão e tentando editar novamente esperando sucesso.");
		updateJson.put("tipoLeilao", "CORTE");
		JSONObject resultPut = put(API_PATH + "/" + createdId, 202, updateJson, JSONObject.class);

		LOGGER.trace("Validando se a edição foi realizada corretamente.");
		JSONObject expectedPut = new JSONObject();
		expectedPut.put("id", createdId).put("version", 1).put("tipoLeilao", "CORTE");
		this.assertJsonContains(resultPut, expectedPut);

		LOGGER.trace("Buscando novamente o Evento para validar persistência do cenário.");
		JSONObject resultGetFinal = get(API_PATH + "/" + createdId, 200, null, JSONObject.class);
		this.assertJsonContains(resultGetFinal, new JSONObject().put("id", createdId));
		this.assertJsonContains(resultGetFinal, new JSONObject().put("atividadeEventoComercial", "LEILAO"));
		this.assertJsonContains(resultGetFinal, new JSONObject().put("tipoLeilao", "CORTE"));
	}


	@Test
	@ZettaTest(qaAnalyst = "Marcos Vinícius Pereira",
			description = "Valida que não é possível inativar Promotora, Recinto, Profissional ou Espécie vinculados a um Evento Ativo. Após inativar o Evento, permite inativar as demais entidades.",
			createdAt = "06/02/2026",
			sprint = 12)
	@Clean({"EventoPecuario:Torneio de Pássaros Teste API",
			"RecintoEventosPecuarios:ExpoLavras Teste API",
			"PromotoraEventosPecuarios:91900830000120",
			"ProfissionalAreaAnimal:85215246840",
			"Especie:5300100212",
			"PessoaFisica:85215246840",
			"PessoaJuridica:91900830000120",
			"EstabelecimentoAgropecuario:Casa Boa Esperança"})
	public void testInativacaoEntidadesVinculadas() {
		LOGGER.trace("Salva uma nova pessoa física.");
		JSONObject pessoaFisicaCreate = PessoaFisicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pf1.json"));

		LOGGER.trace("Salva um novo profissional da área animal.");
		JSONObject profissionalAnimalCreate = ProfissionalAnimalAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "profissional-animal.json"),
				Pair.of("pessoaFisica.id", pessoaFisicaCreate.getInt("id")),
				Pair.of("pessoaFisica.version", pessoaFisicaCreate.getInt("version"))
		);

		LOGGER.trace("Salva uma nova pessoa jurídica");
		JSONObject pessoaJuridicaCreate = PessoaJuridicaAPITestCase.novo(TestUtils.jsonFromFile(SHARED_JSON_PATH + "pj1.json"),
				Pair.of("representanteLegalList[0].pessoaFisica.id", pessoaFisicaCreate.getInt("id")),
				Pair.of("representanteLegalList[0].pessoaFisica.version", pessoaFisicaCreate.getInt("version"))
		);

		LOGGER.trace("Salva uma nova promotora de eventos pecuários.");
		JSONObject promotoraEventosCreate = PromotoraEventosPecuariosAPITestCase.novo(TestUtils.jsonFromFile(PromotoraEventosPecuariosAPITestCase.FILE_PATH + "create.json"),
				Pair.of("proprietario.id", pessoaJuridicaCreate.getInt("id")),
				Pair.of("proprietario.version", pessoaJuridicaCreate.getInt("version"))
		);

		LOGGER.trace("Salva um novo recinto de eventos pecuários.");
		JSONObject recintoEventosCreate = RecintoEventosPecuariosAPITestCase.novo(TestUtils.jsonFromFile(RecintoEventosPecuariosAPITestCase.FILE_PATH + "create.json"),
				Pair.of("pessoaList[0].id", pessoaFisicaCreate.getInt("id")),
				Pair.of("pessoaList[0].version", pessoaFisicaCreate.getInt("version"))
		);

		LOGGER.trace("Salva um novo estabelecimento agropecuário.");
		JSONObject estabelecimentoAgropecuarioCreate = EstabelecimentoAgropecuarioAPITestCase.novo(TestUtils.jsonFromFile(EstabelecimentoAgropecuarioAPITestCase.FILE_PATH + "create.json"),
				Pair.of("pessoaList[0]", pessoaFisicaCreate)
		);

		LOGGER.trace("Salva uma nova espécie.");
		JSONObject especieCreate = EspecieAPITestCase.novo(TestUtils.jsonFromFile(EspecieAPITestCase.FILE_PATH + "create.json"));

		LOGGER.trace("Criando o Evento Pecuário.");
		JSONObject resultCreate = novo(TestUtils.jsonFromFile(FILE_PATH + "create-evento-pecuario.json"),
				Pair.of("promotoraEventosPecuarios.id", promotoraEventosCreate.getInt("id")),
				Pair.of("promotoraEventosPecuarios.version", promotoraEventosCreate.getInt("version")),
				Pair.of("recintoEventoPecuario.id", recintoEventosCreate.getInt("id")),
				Pair.of("recintoEventoPecuario.version", recintoEventosCreate.getInt("version")),
				Pair.of("estabelecimentoAgropecuario.id", estabelecimentoAgropecuarioCreate.getInt("id")),
				Pair.of("estabelecimentoAgropecuario.version", estabelecimentoAgropecuarioCreate.getInt("version")),
				Pair.of("profissionalAreaAnimal[0].id", profissionalAnimalCreate.getInt("id")),
				Pair.of("profissionalAreaAnimal[0].version", profissionalAnimalCreate.getInt("version")),
				Pair.of("especie[0].id", especieCreate.getInt("id")),
				Pair.of("especie[0].version", especieCreate.getInt("version"))
		);
		Integer createdId = resultCreate.optInt("id");
		assertNotNull(createdId);

		LOGGER.trace("Buscando o evento para obter os IDs das entidades vinculadas.");
		JSONObject resultGet = get(API_PATH + "/" + createdId, 200, null, JSONObject.class);
		int promotoraId = resultGet.getJSONObject("promotoraEventosPecuarios").getInt("id");
		int recintoId = resultGet.getJSONObject("recintoEventoPecuario").getInt("id");
		int profissionalId = resultGet.getJSONArray("profissionalAreaAnimal").getJSONObject(0).getInt("id");
		int especieId = resultGet.getJSONArray("especie").getJSONObject(0).getInt("id");

		LOGGER.trace("Carregando os payloads completos das entidades.");
		JSONObject promotora = get(PromotoraEventosPecuariosAPITestCase.API_PATH + "/" + promotoraId, 200, null, JSONObject.class);
		JSONObject recinto = get(RecintoEventosPecuariosAPITestCase.API_PATH + "/" + recintoId, 200, null, JSONObject.class);
		JSONObject profissional = get(ProfissionalAnimalAPITestCase.API_PATH + "/" + profissionalId, 200, null, JSONObject.class);
		JSONObject especie = get(EspecieAPITestCase.API_PATH + "/" + especieId, 200, null, JSONObject.class);

		LOGGER.trace("Tentando inativar a Promotora vinculada e esperando erro.");
		promotora.put("status", "INATIVO");
		String errorMessage = put(PromotoraEventosPecuariosAPITestCase.API_PATH + "/" + promotoraId, 409, promotora, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, "Não é possível inativar a Promotora de Eventos Pecuários, pois ela está vinculada a um ou mais Eventos Pecuários ATIVOS");

		LOGGER.trace("Tentando inativar o Recinto vinculado e esperando erro.");
		recinto.put("status", "INATIVO");
		errorMessage = put(RecintoEventosPecuariosAPITestCase.API_PATH + "/" + recintoId, 409, recinto, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, "Não é possível inativar o Recinto de Evento Pecuário, pois ele está vinculado a um Evento Pecuário ATIVO");

		LOGGER.trace("Tentando inativar o Profissional vinculado e esperando erro.");
		profissional.put("status", "INATIVO");
		errorMessage = put(ProfissionalAnimalAPITestCase.API_PATH + "/" + profissionalId, 409, profissional, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, "Não é possível inativar o profissional da área animal, pois ele está associado a um Evento Pecuário ativo");

		LOGGER.trace("Tentando inativar a Espécie vinculada e esperando erro.");
		especie.put("status", "INATIVO");
		errorMessage = put(EspecieAPITestCase.API_PATH + "/" + especieId, 409, especie, JSONObject.class).getString("message");
		assertContainsOrER(errorMessage, String.format("Operação não permitida: A espécie '%s' possui vínculo com um ou mais eventos pecuários ATIVOS", especie.getString("nomeEspecie")));

		LOGGER.trace("Inativando o Evento Pecuário.");
		resultGet.put("status", "INATIVO");
		JSONObject resultPut = put(API_PATH + "/" + createdId, 202, resultGet, JSONObject.class);

		JSONObject expectedPut = new JSONObject();
		expectedPut.put("id", createdId).put("version", 1).put("status", "INATIVO");
		this.assertJsonContains(resultPut, expectedPut);

		LOGGER.trace("Inativando a Promotora agora esperando sucesso.");
		promotora.put("status", "INATIVO");
		put(PromotoraEventosPecuariosAPITestCase.API_PATH + "/" + promotoraId, 202, promotora, JSONObject.class);

		LOGGER.trace("Inativando o Recinto agora esperando sucesso.");
		recinto.put("status", "INATIVO");
		put(RecintoEventosPecuariosAPITestCase.API_PATH + "/" + recintoId, 200, recinto, JSONObject.class);

		LOGGER.trace("Inativando o Profissional agora esperando sucesso.");
		profissional.put("status", "INATIVO");
		put(ProfissionalAnimalAPITestCase.API_PATH + "/" + profissionalId, 202, profissional, JSONObject.class);

		LOGGER.trace("Inativando a Espécie agora esperando sucesso.");
		especie.put("status", "INATIVO");
		put(EspecieAPITestCase.API_PATH + "/" + especieId, 202, especie, JSONObject.class);
	}
}