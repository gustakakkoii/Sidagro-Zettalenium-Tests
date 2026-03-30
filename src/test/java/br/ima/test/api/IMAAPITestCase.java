package br.ima.test.api;

import static br.zettalenium.test.core.BasicRest.get;

import java.util.Iterator;
import java.util.Optional;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;
import org.testng.Assert;

import br.zettalenium.test.core.api.BaseAPITestCase;

/**
 * Classe responsável por conter métodos auxiliares aos testes de API do projeto
 * em específico.
 * 
 * @author Terra
 */
public abstract class IMAAPITestCase extends BaseAPITestCase {

	protected void testFluxoFindAllAndCheck(final String apiPath, Optional<String> entityPath) {
		LOGGER.trace("Busca todos Analistas de uma só vez e depois busca uma a uma. Deve vir os mesmos dados");
		Object resultRetrieveAll = get(apiPath, 200, null, JSONTokener.class).nextValue();

		if (entityPath.isEmpty() && resultRetrieveAll instanceof JSONObject) {
			Assert.fail("O retorno do findAll é um JSONObject e não foi informado o caminho para o array a ser iterado");
		} else if (entityPath.isPresent() && resultRetrieveAll instanceof JSONArray) {
			Assert.fail("O retorno do findAll é um JSONArray e foi informado o caminho para o array a ser iterado (isto é, há a suposição de ser um JSONObject");
		}

		Iterator<Object> itResultRetrieveAll = null;
		if (resultRetrieveAll instanceof JSONObject) {
			itResultRetrieveAll = ((JSONObject) resultRetrieveAll).getJSONArray(entityPath.get()).iterator();
		} else if (resultRetrieveAll instanceof JSONArray) {
			itResultRetrieveAll = ((JSONArray) resultRetrieveAll).iterator();
		}

		for (; itResultRetrieveAll.hasNext();) {
			JSONObject jsonObject = (JSONObject) itResultRetrieveAll.next();
			final Integer id = jsonObject.getInt("id");
			LOGGER.trace("Buscando entidade com ID {}", id);
			JSONObject resultRetrieveOne = get(apiPath + "/" + id, 200, null, JSONObject.class);
			this.assertJsonEquals(jsonObject, resultRetrieveOne);
		}
	}

}
