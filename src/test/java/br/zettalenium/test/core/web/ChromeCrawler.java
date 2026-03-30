package br.zettalenium.test.core.web;

import java.util.Map;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.zettalenium.test.core.Props;

public class ChromeCrawler {
	private static Logger LOGGER = LoggerFactory.getLogger(ChromeCrawler.class);

	private static ChromeDriver CHROME_DRIVER_WEB;

	private ChromeCrawler() {
	}

	public static WebDriver getWebDriver() {
		if (CHROME_DRIVER_WEB == null) {
			System.setProperty("webdriver.chrome.driver", Props.chromeDriverLocation());
			System.setProperty("webdriver.chrome.whitelistedIps", "");

			ChromeOptions opts = new ChromeOptions();
			opts.addArguments("start-maximized"); // https://stackoverflow.com/a/26283818/1689770
			opts.addArguments("enable-automation"); // https://stackoverflow.com/a/43840128/1689770
			if (Props.isBackgroundExecution()) {
				opts.addArguments("--headless"); // only if you are ACTUALLY running headless
			}
			opts.addArguments("--no-sandbox"); // https://stackoverflow.com/a/50725918/1689770
			opts.addArguments("--disable-infobars"); // https://stackoverflow.com/a/43840128/1689770
			opts.addArguments("--disable-dev-shm-usage"); // https://stackoverflow.com/a/50725918/1689770
			opts.addArguments("--disable-browser-side-navigation"); // https://stackoverflow.com/a/49123152/1689770
			opts.addArguments("--disable-gpu");
			opts.addArguments("--disable-application-cache"); // [marte] tentando evitar cache
			opts.addArguments("--disk-cache-size=0"); // [marte] tentando evitar cache
			opts.addArguments("--lang=pt-BR");

			opts.setUnhandledPromptBehaviour(UnexpectedAlertBehaviour.ACCEPT); // [joao] aceita os alertas automaticamente

			opts.setPageLoadStrategy(PageLoadStrategy.NORMAL);

			CHROME_DRIVER_WEB = new ChromeDriver(opts);
			CHROME_DRIVER_WEB.manage().window().setSize(new Dimension(2560, 1440));

			Capabilities cap = CHROME_DRIVER_WEB.getCapabilities();
			LOGGER.info("Browser {} version {} running on {}", cap.getBrowserName(), cap.getBrowserVersion(), cap.getPlatformName());
			String chromeDriverVersion = ((Map<?, ?>) cap.getCapability("chrome")).get("chromedriverVersion").toString();
			if (!chromeDriverVersion.startsWith(cap.getBrowserVersion())) {
				LOGGER.warn("Driver Version {} != Browser Version {}", chromeDriverVersion.substring(0, chromeDriverVersion.indexOf(' ')), cap.getBrowserVersion());
			}
		}
		return CHROME_DRIVER_WEB;
	}

	public static void closeWebDriver() {
		if (CHROME_DRIVER_WEB != null) {
			CHROME_DRIVER_WEB.quit();
			CHROME_DRIVER_WEB = null;
		}
	}
}
