package br.zettalenium.test.core.web;

import java.lang.reflect.InvocationTargetException;

import org.testng.annotations.AfterClass;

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
public abstract class BaseWebTestCase<T extends AbstractFrontEnd> extends BaseTestCase {
	protected T view;
    
    protected BaseWebTestCase(Class<T> clazz) {
    	try {
    		this.view = clazz.getDeclaredConstructor().newInstance();
    	} catch (InstantiationException | IllegalAccessException | IllegalArgumentException | InvocationTargetException
				| NoSuchMethodException | SecurityException e) {
			throw new RuntimeException("Não foi possível construir uma instância de `view` a partir de " + clazz.getName(), e);
		}
    }
    
    @AfterClass(alwaysRun = true)
    public static void tearDownGlobal() {
    	ChromeCrawler.closeWebDriver();
    }
          
}