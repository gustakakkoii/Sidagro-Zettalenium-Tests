package br.zettalenium.test.core;

import java.lang.reflect.Method;
import java.util.Date;

import org.apache.logging.log4j.util.Strings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestResult;
import org.testng.Reporter;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;

import br.zettalenium.test.core.db.Cleaner;
import br.zettalenium.test.core.db.NoCleanAfter;
import br.zettalenium.test.core.db.NoCleanBefore;
import br.zettalenium.test.core.documentation.ZettaTest;

/**
 * Classe base para todos os testes do framework. Contém todos os métodos quepodem ser reusados entre os testcases.
 * 
 * Os métodos nesta classe são mais voltados a assertivas. Outros métodos úteispodem ser encontrados na classe utilitária {@link TestUtils}
 * 
 * @author Terra
 */
public abstract class BaseTestCase {
	public static final String SHARED_JSON_PATH = "shared/";
	protected static Logger LOGGER = LoggerFactory.getLogger(BaseTestCase.class);
	private static Long startTime = 0L;

	static {
		LOGGER.info("URL[{}] DB[{}] USER[{}]", Props.appUrl(), Props.databaseUrl(), Props.appUserName());
		LOGGER.info("Propriedades do sistema   (properties): {}", System.getProperties());
		LOGGER.info("Propriedades do ambiente (environment): {}", System.getenv());
	}

	/**
	 * Método executado antes de cada método de um caso de teste.
	 * 
	 * @author Terra
	 */
	@BeforeMethod(alwaysRun = true)
	public void setupMetodo(Method m) {
		ZettaTest mdrTest = m.getAnnotation(ZettaTest.class);

		if (mdrTest == null) {
			throw new RuntimeException("Pelo padrão, o método deve ter anotação @TerraTest com os dados relevantes do teste");
		}

		LOGGER.debug("******************************************************");
		LOGGER.info("Running {}:{}", this.getClass().getSimpleName(), m.getName());
		LOGGER.debug("******************************************************");
		startTime = System.currentTimeMillis();

		if (m.getAnnotation(NoCleanBefore.class) == null) {
			Cleaner.clean(m);
		} else {
			LOGGER.warn("Processo de clean não será realizado devido a presença da anotação @NoCleanBefore");
		}
	}

	/**
	 * Método executado antes de cada caso de teste (i.e., de uma coleção de métodosde um único testcase).
	 * @author Terra
	 */
	@BeforeClass
	public static void setup() {
		LOGGER.info("Java Version {}", System.getProperty("java.version"));
		LOGGER.info("Data Java como usado: {}", new Date());
	}

	/**
	 * Método executado após cada método de um caso de teste.
	 * @author Terra
	 */
	@AfterMethod(alwaysRun = true)
	public void tearDownMetodo(ITestResult r, Method m) {
		LOGGER.info("Method {}:{} took {} s.", this.getClass().getSimpleName(), m.getName(), (System.currentTimeMillis() - startTime) / 1000.0);

		ZettaTest mdrTest = m.getAnnotation(ZettaTest.class);

		if (mdrTest == null) {
			throw new RuntimeException("Pelo padrão, o método deve ter anotação @MDRTest com os dados relevantes do teste");
		}

		if (m.getAnnotation(NoCleanAfter.class) == null) {
			Cleaner.clean(m);
		} else {
			LOGGER.warn("Processo de clean não será realizado devido a presença da anotação @NoCleanAfter");
		}

		Reporter.setCurrentTestResult(r);
		Reporter.log("<li class='paper'>QA: <i>" + mdrTest.qaAnalyst() + "</i></i></li>");
		Reporter.log("<li class='paper'>Criado em: <i>" + mdrTest.createdAt() + "</i></i></li>");
		if (Strings.isNotBlank(mdrTest.lastRevisedAt())) {
			Reporter.log("<li class='paper'>Revisado em: <i>" + mdrTest.lastRevisedAt() + "</i></li>");
		}
		Reporter.log("<li class='paper'>Descrição: <i>" + mdrTest.description() + "</i></li>");

	}


	/**
	 * Método executado após cada caso de teste (i.e., de uma coleção de métodos deum único testcase).
	 * @author Terra
	 */
	@AfterClass(alwaysRun = true)
	public static void tearDownGlobal() {

	}

}