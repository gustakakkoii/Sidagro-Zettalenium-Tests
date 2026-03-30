package br.zettalenium.test.core.web;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import lombok.Getter;

public abstract class AbstractFrontEnd {
	private static Logger LOGGER = LoggerFactory.getLogger(AbstractFrontEnd.class);

	@Getter
	protected final WebDriver driverWeb;
	@Getter
	protected final WebDriverWait defaultWait;

	protected final double delay;

	public AbstractFrontEnd(final WebDriver webDriver, final Duration defaultWaitingTime, final double delay) {
		LOGGER.info("Initializing {}", this.getClass());
		this.driverWeb = webDriver;
		this.delay = delay;
		this.defaultWait = new WebDriverWait(webDriver, defaultWaitingTime);
	}

	public void quit() {
		if (this.driverWeb != null) {
			this.driverWeb.close();
		}
	}

}
