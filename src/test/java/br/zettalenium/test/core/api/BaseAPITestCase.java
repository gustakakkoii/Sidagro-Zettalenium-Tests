package br.zettalenium.test.core.api;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.json.JSONArray;
import org.json.JSONObject;
import org.testng.Assert;

import br.zettalenium.test.core.BaseTestCase;
import br.zettalenium.test.core.TestUtils;

/**
 * Classe base para todos os testes do framework. Contém todos os métodos
 * que podem ser reusados entre os testcases.
 * 
 * Os métodos nesta classe são mais voltados a assertivas. Outros métodos
 * úteis podem ser encontrados na classe utilitária {@link TestUtils} 
 * 
 * @author Terra
 */
public abstract class BaseAPITestCase extends BaseTestCase {

	/**
     * Método que verifica se um JSON contém todas os elementos/valores contidos em um outro JSON.
     * @param source JSON que espera-se ter tudo do other.
     * @param other JSON a ser analisado. 
     * @author Terra
     */
    protected void assertJsonContains (JSONObject source, JSONObject other) {
        this.assertJsonContains("", source, other);
    }
    
    private void assertJsonContains (final String key, JSONObject origin, JSONObject other) {
        TestUtils.removeFields(origin);
        TestUtils.removeFields(other);
    
    	Map<String, Object> sourceMap = origin.toMap();
    	Map<String, Object> otherMap = other.toMap();
    	
    	for (final Entry<String, Object> e : otherMap.entrySet()) {
    		LOGGER.debug("{}: other[{}] e origin[{}]",
    						e.getKey(),
    						e.getValue(),
    						sourceMap.get(e.getKey())
            );
    		if (other.get(e.getKey()) instanceof JSONArray) {
    			this.assertJsonContains(e.getKey(), (JSONArray) other.get(e.getKey()), (JSONArray) other.getJSONArray(e.getKey()));
    		} else if (other.get(e.getKey()) instanceof JSONObject) {
    			this.assertJsonContains((key.isBlank() ? "" : ".") + e.getKey(), (JSONObject)origin.get(e.getKey()), (JSONObject) other.get(e.getKey()));
    		} else {
    			Assert.assertEquals(this.handleTypeFromValue(sourceMap.get(e.getKey())), this.handleTypeFromValue(e.getValue()), 
    					String.format("A propriedade `%s` não possui o mesmo valor (tipos: %s/%s)", (key.isBlank() ? "" : key + ".") + e.getKey(),
    							sourceMap.get(e.getKey()) != null ? sourceMap.get(e.getKey()).getClass() : null,
    							e.getValue() != null ? e.getValue().getClass() : null ));	
    		}
    	}
    }
    
    /**
     * Método que faz o tratamento específico para o tipo que precisar.
     * Por exemplo, tratar qualquer número como double para evitar 10 ser diferente de 10.0.
     * @param obj Objeto a ser tratado
     * @author Terra
     */
    private Object handleTypeFromValue(final Object obj) {
    	if (obj == null) {
    		return null;
    	}
    	
    	if (obj instanceof Number) {
    		return ((Number)obj).doubleValue();
    	}
    	
    	return obj;
    }
    
    
    /**
     * Método que verifica se um objeto esteja em uma lista de objetos.
     * @param sourceList A lista completa da origem
     * @param other O objeto que se espera que algum elemento da lista tenha.
     * @author Terra
     */
    private void assertJsonContains(String key, JSONArray sourceArray, JSONArray otherArray) {
    	LOGGER.trace("Verifica se se other for vazio e o outro não, é um erro.");
    	if (otherArray != null && !otherArray.isEmpty() && (sourceArray == null || sourceArray.isEmpty())) {
    		Assert.fail(String.format("O array `%s` não possuem o mesmo valor", key));
    	}
    	
    	LOGGER.trace("Verifica agora se se other NÃO for vazio e dentro não tiver JSONObject...");
    	LOGGER.trace("Verifica se os objetos internos do other estão contidos no source. Se não tiver, erro!");
    	if (otherArray != null && !otherArray.isEmpty() && !(otherArray.get(0) instanceof JSONObject) && !sourceArray.toList().containsAll(otherArray.toList())) {
    		Assert.fail(String.format("O array `%s` não possuem o mesmo valor", key));
    	}
    	
    	LOGGER.trace("Essa verificação deve ser feita se for garantido que trata-se de JSONObject dentro do array");
    	if (otherArray != null && !otherArray.isEmpty() && (otherArray.get(0) instanceof JSONObject)) {
	    	List<JSONObject> sourceList = 
	    		    IntStream.range(0, sourceArray.length())
	    		             .mapToObj(sourceArray::getJSONObject)
	    		             .collect(Collectors.toList());
	    	
	    	List<JSONObject> otherList = 
	    		    IntStream.range(0, otherArray.length())
	    		             .mapToObj(otherArray::getJSONObject)
	    		             .collect(Collectors.toList());
	    	
	    	for (JSONObject otherObj : otherList) {
				if (sourceList.stream().noneMatch(objSource -> {
					try {
						this.assertJsonContains(objSource, otherObj);
						return true;
					} catch(Throwable e) {
						return false;
					}
				})) {
					Assert.fail(String.format("O array `%s` não possui: %s", key, otherObj));
				}
	    	}
    	}
    }
    
    
    /**
     * Verifica a igualidade entre dois JSONs. Basicamente, um deve
     * conter tudo do outro e vice-versa.
     * @author Terra
     */
    protected void assertJsonEquals (JSONObject one, JSONObject two) {
    	this.assertJsonContains(one, two);
    	this.assertJsonContains(two, one);
    }
    
    
    /**
     * Método que verifica se um 'text' contém tudo dentro de um 'expectedFragment'
     * @param text Texto completo.
     * @param expectedFragment Fragmento a ser verificado.
     * @author Terra
     */
    protected void assertContainsOrER(String text, String expectedFragment) {
        assertNotNull("O texto original veio nulo", text);
        assertNotNull("O texto a verificar veio nulo", expectedFragment);
        String msg = String.format("assert :: '%s' contains '%s'", text, expectedFragment);
        LOGGER.trace(msg);
        assertTrue(TestUtils.ourContains(text,expectedFragment), msg);
    }
       
}