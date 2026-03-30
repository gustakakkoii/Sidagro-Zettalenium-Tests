package br.zettalenium.test.core.web;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.Callable;
import java.util.stream.Collectors;

import org.json.JSONObject;
import org.junit.jupiter.api.Assertions;
import org.postgresql.util.PGobject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.TestException;

import br.zettalenium.test.core.Props;
import br.zettalenium.test.core.TestUtils;
import br.zettalenium.test.core.db.Database;
import br.zettalenium.test.core.db.SQL;
import br.zettalenium.util.ZettaUtils;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ZettaAssertions extends Assertions {
    private static Logger LOGGER = LoggerFactory.getLogger(ZettaAssertions.class);

    public static  final void assertContains(String text, String desiredText) {
        assertNotNull("O texto original veio nulo", text);
        assertNotNull("O texto a verificar veio nulo", desiredText);
        String msg = String.format("assert :: '%s' contains '%s'", text, desiredText);
        LOGGER.trace(msg);
    	Runnable asserting = () -> { 
    		assertTrue(ourContains(text,desiredText), msg);
    	};
    	forceRetry(asserting, "assert");        
    }

    public static final boolean ourContains(String text, String desiredText) {
    	return text.trim().toUpperCase().replaceAll("\"", "").replaceAll("\\*", "").replaceAll(":", "")
                .contains(desiredText.trim().toUpperCase().replaceAll("\"", "").replaceAll("\\*", "").replaceAll(":", ""));
    }
    
    public static final boolean ourExact(String text, String desiredText) {
    	return text.trim().toUpperCase().replaceAll("\"", "").replaceAll("\\*", "").replaceAll(":", "")
                .equals(desiredText.trim().toUpperCase().replaceAll("\"", "").replaceAll("\\*", "").replaceAll(":", ""));
    }

    
    public static final void forceRetry(final Runnable r, final String command) {
    	final int numberOfTries = 2;
    	for (int i = 0; i <= numberOfTries; i++) {
        	try {
        		r.run(); //[Terra] não quero criar thread mesmo, por isso chamei run() e não start().
            	return;
            } catch (Throwable e) {
            	if (i == numberOfTries) {
            		LOGGER.warn("{} NOT SUCCESSFUL. We have tried {} times before this message.", command, i);
            		throw new TestException(e);
            	}
            	final double delayInSeconds = Math.pow(2, i);
            	LOGGER.warn("{} NOT READY to check. Going to next try ({} of {} retries) in {} seconds.", command, i+1, numberOfTries, delayInSeconds);
            	ZettaUtils.delay(delayInSeconds);
            }
        }
    }
    
    public static final void forceRetry(final Runnable r, final Runnable alternative, final String command) {
    	final int numberOfTries = 2;
    	for (int i = 0; i <= numberOfTries; i++) {
        	try {
        		r.run(); //[Terra] não quero criar thread mesmo, por isso chamei run() e não start().
            	return;
            } catch (Throwable e) {
            	if (i == numberOfTries) {
            		LOGGER.warn("{} NOT SUCCESSFUL. We have tried {} times before this message.", command, i);
            		LOGGER.warn("{} Forcing the alternative strategy.", command);
            		alternative.run();
            		return;
            	}
            	final double delayInSeconds = Math.pow(2, i);
            	LOGGER.warn("{} NOT READY to check. Going to next try ({} of {} retries) in {} seconds.", command, i+1, numberOfTries, delayInSeconds);
            	ZettaUtils.delay(delayInSeconds);
            }
        }
    }
    
    public static final <T> T forceRetry(final Callable<T> r, final String command) {
    	final int numberOfRetries = !ZettaUtils.isMethodInStackTrace("forceRetry") ? 2 : 0;
    	for (int i = 0; i <= numberOfRetries; i++) {
        	try {
        		return (T) r.call(); //[Terra] não quero criar thread mesmo, por isso chamei run() e não start().
            } catch (Throwable e) {
            	if (i == numberOfRetries) {
            		LOGGER.warn("{} NOT SUCCESSFUL. We have tried {} times before this message.", command, i);
            		throw new TestException(e);
            	}
            	final double delayInSeconds = Math.pow(2, i);
            	LOGGER.warn("{} NOT READY to check. Going to next try ({} of {} retries) in {} seconds.", command, i+1, numberOfRetries, delayInSeconds);
            	ZettaUtils.delay(delayInSeconds);
            }
        }
    	return null;
    }
    
    
    /**
     * Verifica para uma linha de resultado.
     */
    public static final void assertResultInDBMS(final SQL sql, final Object... expected) {
	    if (expected != null) {
	        assertResultInDBMS(sql,new Object[][] { expected });
	    } else {
	        assertResultInDBMS(sql, new Object[][] {});
	    }
	}

    /**
     * Verifica para uma ou mais linhas de resultado vindo como uma Collection de Object[].
     */
    public static final void assertResultInDBMS(final SQL sql, final Collection<? extends Object> expected) {
	    if (expected != null && !expected.isEmpty()) {
	        final Object[][] expectedArray;
	        if (expected.stream().findAny().get().getClass().isArray()) {
	            expectedArray = expected.toArray(new Object[0][]);
	        } else {
	            expectedArray = expected.stream().map(o -> new Object[] {o}).collect(Collectors.toList()).toArray(new Object[0][]);
	        }
	        assertResultInDBMS(sql,expectedArray);
	    }
    }

    /**
     * Verifica para uma ou mais linhas de resultado vindo como um arranjo de linhas (i.e., outro arranjo).
     */
    public static final void assertResultInDBMS(final SQL sql, final Object[]... expected) {
	    if (Props.databaseUrl().isBlank()) {
	    	LOGGER.warn("Verificação em Banco de Dados desativada");
	    	return;
	    }
		
	    final List<Object[]> notFoundResults = new ArrayList<>();
		final List<Object[]> originalResults = Database.sqlMultiple(sql);
		final List<Object[]> results = new LinkedList<>(originalResults);
		
		assertEquals(expected.length, results.size(), "O número de resultados SQL");
		
		
		/*Padronizando tipos antes*/
		for (Object[] arranjo :  expected) {
			for (int i=0; i<arranjo.length; i++) {
				arranjo[i] = handleType(arranjo[i]);
			}
		}		
		for (Object[] arranjo :  originalResults) {
			for (int i=0; i<arranjo.length; i++) {
				arranjo[i] = handleType(arranjo[i]);
			}
		}
		
		/*Para cada expected, tem algum registro igual?*/
		fororiginal:
		for (Object[] oe : expected) {
			/*Verifica na lista, se tiver, remove da lista e vai para o outro.*/
			for (Iterator<Object[]> it = results.iterator(); it.hasNext();) {
				Object[] r = it.next();
				if (Arrays.equals(oe, r)) {
					it.remove();
					continue fororiginal;
				}
			}
			notFoundResults.add(oe);
		}
		
		if (!notFoundResults.isEmpty()) {
			/*confere o tamanho das linhas de esperado/retornado primeiro*/
			if (expected[0].length != originalResults.get(0).length) {
				LOGGER.error("Os tamanhos dos arranjos divergem: esperado[{}], mas retornado[{}]",
						expected[0].length, originalResults.get(0).length);
				throw new AssertionError(
						String.format("Os tamanhos dos arranjos divergem: esperado[%d], mas retornado[%d]",
								expected[0].length, originalResults.get(0).length)
					);
			}
			
			
			/*Verificando tipos*/
			for (int i=0; i<expected[0].length;i++) {
				expected[0][i] = handleType(expected[0][i]);
				originalResults.get(0)[i] = handleType(originalResults.get(0)[i]);
				
				Object o1 = expected[0][i];
				Object o2 = originalResults.get(0)[i];
				if (o1 != null && o2 != null && !o1.getClass().equals(o2.getClass())) {
				    LOGGER.error("Tipos divergem no índice [{}]: expected[{}], but returned[{}]",
										i,o1.getClass().getName(),o2.getClass().getName());
				}
			}	
			
			/*Informando valores não encontrados*/
			StringBuilder notFoundResultsAsString = new StringBuilder();
			LOGGER.debug("Esperados e não encontrados:");
			for (Object nf[] : notFoundResults) {
			    LOGGER.error(Arrays.toString(nf));
				notFoundResultsAsString.append(Arrays.toString(nf));
			}
			
			/*Informando lista persistente sem correspondência*/
			StringBuilder missingResultsAsString = new StringBuilder();
			LOGGER.debug("Sublista persistente sem correspondências:");
			for (Object[] or : results) {
			    LOGGER.error(Arrays.toString(or));
				missingResultsAsString.append(Arrays.toString(or));
			}
			
			throw new AssertionError(
				String.format("Elemento(s) não foi(ram) encontrados.\nEsperados e não encontrados: %s\nSublista persistente sem correspondências: %s\n",
						notFoundResultsAsString.toString(), missingResultsAsString.toString())
			);
		}
	}
	
	private static Object handleType(Object object) {
		if (object == null) {
			return null;
		}
		if (object instanceof Number) {
			return ((Number)object).doubleValue();
		} else if (object instanceof PGobject) {
			return ((PGobject)object).toString();
		}
		return object;
	}

	/**
     * Método que verifica se um JSON contém todas os elementos/valores contidos em um outro JSON.
     * @param source JSON que espera-se ter tudo do other.
     * @param other JSON a ser analisado. 
     * @author Terra
     */
    public static final void assertJsonContains (JSONObject source, JSONObject other) {
    	Map<String, Object> sourceMap = source.toMap();
    	Map<String, Object> otherMap = other.toMap();
    	
    	for (Entry<String, Object> e : otherMap.entrySet()) {
    		LOGGER.debug("{}: other[{}] e origin[{}]",
    						e.getKey(),
    						e.getValue(),
    						sourceMap.get(e.getKey())
    						);
    		Assert.assertEquals(sourceMap.get(e.getKey()), e.getValue());
    	}
    }
    
    /**
     * Verifica a igualidade entre dois JSONs. Basicamente, um deve
     * conter tudo do outro e vice-versa.
     * @author Terra
     */
    public static final void assertJsonEquals (JSONObject one, JSONObject two) {
    	assertJsonContains(one, two);
    	assertJsonContains(two, one);
    }
    
    
    /**
     * Método que verifica se um 'text' contém tudo dentro de um 'expectedFragment'
     * @param text Texto completo.
     * @param expectedFragment Fragmento a ser verificado.
     * @author Terra
     */
    public static final void assertContainsOrER(String text, String expectedFragment) {
        assertNotNull("O texto original veio nulo", text);
        assertNotNull("O texto a verificar veio nulo", expectedFragment);
        String msg = String.format("assert :: '%s' contains '%s'", text, expectedFragment);
        LOGGER.trace(msg);
        assertTrue(TestUtils.ourContains(text,expectedFragment), msg);
    }
	
}
