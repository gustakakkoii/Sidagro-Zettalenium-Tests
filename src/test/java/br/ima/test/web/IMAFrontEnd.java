package br.ima.test.web;

import static br.zettalenium.test.core.web.ZettaAssertions.assertContainsOrER;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.testng.Assert.assertEquals;

import java.io.File;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;

import br.zettalenium.test.core.TestUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.util.Strings;
import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.TestException;

import br.zettalenium.test.core.Props;
import br.zettalenium.test.core.documentation.TechnicalDebt;
import br.zettalenium.test.core.web.AbstractFrontEnd;
import br.zettalenium.test.core.web.ChromeCrawler;
import br.zettalenium.test.core.web.ZettaAssertions;
import br.zettalenium.util.ZettaUtils;

public class IMAFrontEnd extends AbstractFrontEnd {
	private static final Logger LOGGER = LoggerFactory.getLogger(IMAFrontEnd.class);

	protected static final Duration DEFAULT_DURATION = Duration.ofSeconds(7);
	
	public IMAFrontEnd() {
		super(ChromeCrawler.getWebDriver(), DEFAULT_DURATION, Props.delay());
	}

	private String getFieldValue(String elementId) {
		WebElement element = this.getWebElementById(elementId);

		String value = switch (element.getTagName().toLowerCase()) {
			case "input", "textarea" ->
				element.getDomProperty("value");
			case "button" -> {
				for (String css : List.of(".input-value", ".fake-value")) {
					List<WebElement> values = element.findElements(By.cssSelector(css));
					if (!values.isEmpty()) {
						String text = values.get(0).getText().trim();
						if (!text.isEmpty()) {
							yield text;
						}
					}
				}
				yield element.getText();
			}
			default -> element.getText();
		};

		return value == null ? "" : value.trim();
	}

	public void assertFieldValue(String elementId, String expectedValue) {
		Runnable assertion = () -> {
			String actualValue = this.getFieldValue(elementId);
			assertEquals(actualValue, expectedValue);
		};

		ZettaAssertions.forceRetry(assertion, "assertFieldValue");
	}

	public void assertFieldValueContains(String elementId, String expectedValue) {
		Runnable assertion = () -> {
			String actualValue = this.getFieldValue(elementId);
			ZettaAssertions.assertContains(actualValue, expectedValue);
		};

		ZettaAssertions.forceRetry(assertion, "assertFieldValueContains");
	}

	public void moveToElementById(WebElement we) {
		if (we == null) {
			LOGGER.warn("Erro ao posicionar o foco: elemento é null");
			return;
		}

		Actions action = new Actions(this.driverWeb);
		try {
			action.moveToElement(we).perform();
		} catch (Exception e) {
			LOGGER.warn("Erro ao posicionar o foco no elemento ID={}", we.getDomProperty("id"));
		}
	}

	public void scrollToTop() {
		WebElement body = this.driverWeb.findElement(By.tagName("body"));
		body.sendKeys(Keys.HOME);
	}

	public void waitUntilIsVisible(String elementId) {
		this.getDefaultWait().until(ExpectedConditions.visibilityOfElementLocated(By.id(elementId)));
	}

	public void waitModalToClose(String elementId) {
		By by = By.cssSelector("[id$='" + elementId + "']");
		defaultWait.until(ExpectedConditions.numberOfElementsToBe(by, 0));
	}

	public void openURL(String url) {
		this.driverWeb.get(url);
	}

	public void clickWithFallbackJs(WebElement element) {
		try {
			element.click();
		} catch (ElementClickInterceptedException e) {
			// Clique via JS como fallback
			((JavascriptExecutor) driverWeb).executeScript("arguments[0].click();", element);
		}
	}

	public final String getText(final String id) {
		Callable<String> textRetrieval = () -> {
			WebElement we = this.getWebElementById(id);
					
			String text = we.getText();
			if (text != null) {
				return text.trim();
			}
			return null;
		};
		return ZettaAssertions.forceRetry(textRetrieval, "getText");
	}

	public final void assertElementTextContains(final String id, final String text) {
		if (id == null) {
			throw new IllegalArgumentException("O id do elemento não pode ser nulo");
		}
		if (text == null) {
			throw new IllegalArgumentException("O texto esperado não pode ser nulo");
		}

		Callable<Void> assertResult = () -> {
			assertContainsOrER(this.getText(id), text);
			return null;
		};

		ZettaAssertions.forceRetry(assertResult, "assertElementTextContains");
	}

	public final String getTextByClassName(final String className) {
		Callable<String> click = () -> {
			By by = By.className(className);
			WebElement we = defaultWait.until(ExpectedConditions.presenceOfElementLocated(by));

			String text = we.getText();
			if (text != null) {
				return text.trim();
			}
			return null;
		};
		return ZettaAssertions.forceRetry(click, "getTextByClassName");
	}

	public void clickByRouterLinkText(String text) {
		Runnable click = () -> {
			this.waitForLoadingJustInCase();
			LOGGER.trace("clickByRouterLinkText :: text={}", text);
			final By by = By.xpath("//a[contains(text(),'" + text + "') and @routerlinkactive]");

			this.defaultWait.until(ExpectedConditions.presenceOfElementLocated(by));

			final List<WebElement> weList = this.driverWeb.findElements(by);

			weList.stream().filter(wei -> wei.isDisplayed()).findFirst().get().click();
		};
		ZettaAssertions.forceRetry(click, "clickByRouterLinkText");
	}
	
	private WebElement getWebElementById(final String elementId) {
		Callable<WebElement> getter = () -> {
			final By by = By.cssSelector("[id$='" + elementId + "']");
			WebElement we = this.getAndEnsureUniqueness(by);
			if (we == null) {
				throw new NoSuchElementException(String.format("Elemento com ID '%s' não foi encontrado.", elementId));
			}
			
			this.moveToElementById(we);			
			
			return we;
		};
		
		return ZettaAssertions.forceRetry(getter, "getWebElementById");
	}

	public void fill(final String elementId, final Object text) {
		if (text == null) {
			return;
		}

		WebElement we = this.getWebElementById(elementId);
		
		if (we == null) {
			LOGGER.error("Campo {} não encontrado!", elementId);
			throw new TestException("Campo não foi encontrado");
		}

		switch (we.getTagName()) {
			case "mat-select" :
			case "mat-form-field" :
				this.matSelect(we, text);
				return;
			case "textarea" :
				this.matTextArea(we, text);
				return;
			case "mat-radio-group" :
				this.matRadioGroup(we, text.toString());
				return;
			case "mat-checkbox" :
				this.matCheckBox(we, (Boolean) text);
				return;
			case "input":
				String type = we.getDomProperty("type");
				if ("file".equalsIgnoreCase(type) && text instanceof File file) {
					this.uploadFile(we, file);
				} else if ("checkbox".equalsIgnoreCase(type)) {
					this.inputCheckBox(we, (Boolean) text);
				} else {
					this.matInput(we, text);
				}
		}
	}

	public void clearInput(final String elementId) {
		if (elementId == null) {
			return;
		}

		WebElement we = this.getWebElementById(elementId);
		defaultWait.until(ExpectedConditions.visibilityOf(we));

		if (we.getTagName().equals("input")) {
			this.waitForLoadingJustInCase();
			defaultWait.until(ExpectedConditions.elementToBeClickable(we));
			we.sendKeys(Keys.CONTROL + "a");
			we.sendKeys(Keys.BACK_SPACE);
		}
	}

	private void matSelect(final WebElement we, final Object value) {
		Runnable click = () -> {
			defaultWait.until(ExpectedConditions.elementToBeClickable(we));
			we.click();

			List<String> values = TestUtils.normalizeValues(value);

			for (String v : values) {
				WebElement option = driverWeb.findElement(
						By.xpath("//mat-option//span[contains(text(), '" + v + "')]")
				);
				this.moveToElementById(option);
				option.click();
			}

			new Actions(driverWeb).sendKeys(Keys.ESCAPE).perform();
		};

		ZettaAssertions.forceRetry(click, "matSelect");
	}

	private void matRadioGroup(final WebElement we, final String text) {
		Runnable click = () -> {
			this.waitForLoadingJustInCase();
			List<WebElement> options = we.findElements(By.tagName("mat-radio-button"));

			for (WebElement option : options) {
				String optionText = option.getText();
				if (optionText.contains(text)) {
					option.click();
					return;
				}
			}
		};
		ZettaAssertions.forceRetry(click, "matRadioGroup");
	}

	private void matInput(final WebElement we, final Object text) {
		Runnable click = () -> {
			defaultWait.until(ExpectedConditions.elementToBeClickable(we));
			this.clearInput(we.getDomProperty("id"));
			we.sendKeys(this.adaptToString(text));
			we.sendKeys(Keys.TAB);
		};
		ZettaAssertions.forceRetry(click, "matInput");
	}

	public void inputCheckBox(final WebElement we, final Boolean value) {
		Runnable click = () -> {
			if (value == null) {
				return;
			}
			boolean isChecked = we.isSelected();

			if (value && !isChecked) {
				we.click();
			} else if (!value && isChecked) {
				we.click();
			}
		};

		ZettaAssertions.forceRetry(click, "inputCheckBox");
	}

	/**
	 * Preenche um campo do tipo <i>check-box</i> com com base no boolean enviado, caso seja true o campo será marcado e caso seja false será desmarcado
	 * de reexecução em caso de falha durante a interação com o elemento.
	 * @param we   o {@link WebElement} que representa o campo <i>mat-checkbox</i> a ser preenchido
	 * @param value o boolean a ser inserido
	 * @author Joao
	 */
	public void matCheckBox(final WebElement we, final Boolean value) {
		Runnable click = () -> {
			if (value == null) {
				return;
			}
			boolean isChecked = we.isSelected();

			if (value && !isChecked) {
				this.click(we.getDomAttribute("id"));
			} else if (!value && isChecked) {
				this.click(we.getDomAttribute("id"));
			}
		};

		ZettaAssertions.forceRetry(click, "matCheckBox");
	}

	/**
	 * Preenche um campo do tipo <i>mat-textarea</i> com o texto fornecido, realizando uma tentativa forçada
	 * de reexecução em caso de falha durante a interação com o elemento.
	 * @param we   o {@link WebElement} que representa o campo <i>mat-textarea</i> a ser preenchido
	 * @param text o texto a ser inserido
	 * @author Joao
	 */
	 private void matTextArea(final WebElement we, final Object text) {
		Runnable click = () -> {
			this.waitForLoadingJustInCase();
			defaultWait.until(ExpectedConditions.elementToBeClickable(we));
			we.clear();
			we.sendKeys(this.adaptToString(text));
			we.sendKeys(Keys.TAB);
		};
		ZettaAssertions.forceRetry(click, "matTextArea");
	}

	/**
	 * Realiza o upload de um arquivo em um campo de input do tipo {@code <input type="file">},
	 * removendo o atributo {@code hidden} (caso exista) para garantir a interação via Selenium.
	 * @param inputFileElement o {@link WebElement} que representa o input de upload de arquivo
	 * @param file o {@link File} a ser enviado;
	 * @author João
	 */
	private void uploadFile(WebElement inputFileElement, File file) {
		Runnable upload = () -> {
			this.waitForLoadingJustInCase();

			// Remove o atributo 'hidden' se existir
			JavascriptExecutor js = (JavascriptExecutor) driverWeb;
			js.executeScript("arguments[0].removeAttribute('hidden')", inputFileElement);

			// Envia o caminho absoluto do arquivo
			inputFileElement.sendKeys(file.getAbsolutePath());
		};

		ZettaAssertions.forceRetry(upload, "uploadFile");
	}

	public final void click(final String id) {
		Runnable click = () -> {
			this.waitForLoadingJustInCase();
			LOGGER.trace("click :: id={}", id);
			By by = By.cssSelector("[id$='" + id + "']");
			
			this.getAndEnsureUniqueness(by);
			WebElement we = defaultWait.until(ExpectedConditions.elementToBeClickable(by));

			we.click();
		};
		Runnable clickViajQuery = () -> {
			//final String command = String.format("$(\"[id$='%s']\").click();", id);
			//LOGGER.trace("clickViajQuery :: id={} command={}", id, command);
			//JavascriptExecutor js = (JavascriptExecutor) driverWeb;
			//js.executeScript(command);
			//TODO [Joao]: Solução provisória para o problema do clique no cadastro e na edição
			if (id.equals("adicionar-button")) {
				this.scrollToTop();
				click(Botao.ADICIONAR);
			} else if (id.equals("salvar-button")) {
				this.scrollToTop();
				click(Botao.SALVAR);
			}
		};
		
		ZettaAssertions.forceRetry(click, clickViajQuery, "click");
	}

	private WebElement getAndEnsureUniqueness(By by) {
		List<WebElement> els = this.getDriverWeb().findElements(by);
		if (els.isEmpty()) {
			LOGGER.warn("A BUSCA PELO ELEMENTO ÚNICO ('{}') RETORNOU NENHUM ELEMENTO. FAVOR REVISAR O TESTE.", by);
			return null;
		} else if (els.size() > 1) {
			LOGGER.warn("A BUSCA PELO ELEMENTO ÚNICO ('{}') RETORNOU {} ELEMENTO(S). FAVOR REVISAR O TESTE.", by, els.size());
		}
		return els.get(0);
	}

	public final void click(final Botao botao) {
		this.click(botao.getId());
	}

	protected String adaptToString(Object o) {
		if (o == null) {
			return null;
		}

		if (o instanceof String) {
			return (String) o;
		} else if (o instanceof Number) {
			return ZettaUtils.getQuantidadeAsBrString(o);
		} else if (o instanceof LocalDate) {
			return ZettaUtils.formatarDataBr((LocalDate) o);
		}

		return o.toString();
	}

	public void assertDialogMessageContains(final String expectedText) {
		LOGGER.trace("assertOldStyleMessageContains :: text={}", expectedText);

		if (Strings.isBlank(expectedText)) {
			return;
		}

		Runnable assertion = () -> {
			final String actualText = this.getTextByClassName("snackbar-message");
			assertTrue(ZettaAssertions.ourContains(actualText, expectedText));
		};
		
		ZettaAssertions.forceRetry(assertion, "assertDialogMessageContains");
	}

	public void assertMessageContains(final String expectedText) {
		LOGGER.trace("assertMessageContains :: text={}", expectedText);

		if (Strings.isBlank(expectedText)) {
			return;
		}

		Runnable assertion = () -> {
			final String actualText = this.getTextByClassName("modal-header"); //TODO: [Marte] Pedir ao João para trocar pelo ID.
			assertTrue(ZettaAssertions.ourContains(actualText, expectedText));
		};
		
		ZettaAssertions.forceRetry(assertion, "assertMessageContains");
	}


	public void assertListSizeOnResultTable(int size) {
		LOGGER.trace("assertListSizeOnResultTable :: size={}", size);

		Runnable assertion = () -> {
			By byTable = By.className("mat-mdc-table");
			By byTbody = By.tagName("tbody");

			WebElement tbody = defaultWait.until(ExpectedConditions.presenceOfNestedElementLocatedBy(byTable, byTbody));
			assertEquals(tbody.findElements(By.tagName("tr")).size(), size);

		};
		ZettaAssertions.forceRetry(assertion, "click");
	}

	public void clickByText(String text) {
		Runnable click = () -> {
			this.waitForLoadingJustInCase();
			LOGGER.trace("clickByRouterLinkText :: text={}", text);
			final By by = By.xpath("//*[contains(text(),'" + text + "')]");

			defaultWait.until(ExpectedConditions.presenceOfElementLocated(by));

			final List<WebElement> weList = driverWeb.findElements(by);

			weList.stream().filter(wei -> wei.isDisplayed()).findFirst().get().click();
		};
		ZettaAssertions.forceRetry(click, "clickByLinkText");
	}

	@SafeVarargs
	public final Integer assertResultsOnResultTable(Pair<String, Object>... pairs) {
		Callable<Integer> assertion = () -> {
			this.waitForLoadingJustInCase();
			LOGGER.trace("assertResultsOnResultTable :: pairs={}", Arrays.toString(pairs));

			By byTable = By.className("mat-mdc-table");
			By byTbody = By.tagName("tbody");

			WebElement tbody = defaultWait.until(ExpectedConditions.presenceOfNestedElementLocatedBy(byTable, byTbody));
			List<WebElement> trs = tbody.findElements(By.tagName("tr"));

			trs : for (int i = 0; i < trs.size(); i++) {
				for (Pair<String, Object> pair : pairs) {
					if (pair.getRight() == null) {
						continue;
					}
					int columnIndex = this.getColumnIndexOnResultTable(pair.getLeft());
					List<WebElement> tds = trs.get(i).findElements(By.tagName("td"));

					if (!ZettaAssertions.ourContains(tds.get(columnIndex).getText(),
							this.adaptToString(pair.getRight()))) {
						continue trs;
					}
				}
				/* [Terra] Se nessa linha todos os pares foram validados, achou! */
				return i;
			}
			throw new TestException(String.format("Nenhuma linha da tabela contém os valores: %s", Arrays.toString(pairs)));

		};
		return ZettaAssertions.forceRetry(assertion, "assertResultsOnResultTable");

	}

	public void assertRequiredField(final String idInput) {
		LOGGER.trace("Validando mensagem 'Campo obrigatório' para o campo '{}'", idInput);
		// XPath que localiza o mat-error associado ao mat-form-field do input
		final String xpathError = String.format(
				"//*[@id='%s']/ancestor::app-custom-button//app-mat-error//*[@id='info-error']",
				idInput
		);

		Callable<Void> verificarMensagem = () -> {
			List<WebElement> erros = driverWeb.findElements(By.xpath(xpathError));
			if (erros.isEmpty()) {
				throw new AssertionError(String.format("Não existe elemento <mat-error> associado ao campo com id '%s'.", idInput));
			}

			WebElement erro = erros.get(0);
			String errorId = erro.getDomAttribute("id");
			if (errorId == null || errorId.isBlank()) {
				throw new AssertionError(String.format("<mat-error> associado ao campo '%s' não possui atributo id.", idInput));
			}

			this.assertElementTextContains(errorId, "Campo é obrigatório");
			return null;
		};

		ZettaAssertions.forceRetry(verificarMensagem, "verificarMensagemCampoObrigatorio");
		LOGGER.trace("Mensagem obrigatória validada com sucesso para '{}'", idInput);
	}

	private int getColumnIndexOnResultTable(final String title) {
		Callable<Integer> click = () -> {
			By byTable = By.className("mat-mdc-table");
			By byThead = By.tagName("thead");
			WebElement thead = defaultWait.until(ExpectedConditions.presenceOfNestedElementLocatedBy(byTable, byThead));

			List<WebElement> ths = thead.findElements(By.tagName("th"));

			for (int i = 0; i < ths.size(); i++) {
				if (ZettaAssertions.ourExact(ths.get(i).getText(), title)) {
					return i;
				}
			}

			throw new TestException(String.format("Coluna com título '%s' não foi encontrada", title));

		};
		return ZettaAssertions.forceRetry(click, "getTextByClassName");
	}

	@SafeVarargs
	public final void selectOnResultTable(Pair<String, Object>... pairs) {
		int row = this.assertResultsOnResultTable(pairs);

		By byTable = By.className("mat-mdc-table");
		By byTbody = By.tagName("tbody");

		WebElement tbody = defaultWait.until(ExpectedConditions.presenceOfNestedElementLocatedBy(byTable, byTbody));
		List<WebElement> trs = tbody.findElements(By.tagName("tr"));

		WebElement tr = trs.get(row);
		tr.findElement(By.cssSelector("[id^='edit-button']")).click();

	}


	public final boolean existsById(final String id) {
		return !driverWeb.findElements(By.cssSelector("[id='" + id + "']")).isEmpty();
	}

	public void assertElementExists(String id) {
		Runnable assertion = () -> {
			Assertions.assertTrue(existsById(id), String.format("Esperado que o elemento com id '%s' existisse no DOM, mas não foi encontrado.", id));
		};
		ZettaAssertions.forceRetry(assertion, "assertElementExists");
	}

	public void assertElementNotExists(String id) {
		Runnable assertion = () -> {
			Assertions.assertFalse(existsById(id), String.format("Esperado que o elemento com id '%s' NÃO existisse no DOM, mas foi encontrado.", id));
		};
		ZettaAssertions.forceRetry(assertion, "assertElementNotExists");
	}

	public void assertDisabled(String id) {
		Runnable assertion = () -> {
			WebElement element = driverWeb.findElement(By.id(id));

			boolean isDisabledAttribute = !element.isEnabled();
			boolean isAriaDisabled = "true".equals(element.getAttribute("aria-disabled"));

			Assertions.assertTrue(isDisabledAttribute || isAriaDisabled, String.format("Esperado que o elemento '%s' estivesse desabili1tado, mas está habilitado.", id));
		};
		ZettaAssertions.forceRetry(assertion, "assertDisabled");
	}

	/**
	 * Seleciona um item em uma tabela modal pelo de acordo com o valor passado
	 *
	 * @param dadosBusca O nome do item a ser selecionado na tabela e o nome da coluna
	 * @throws RuntimeException se o nome não for encontrado na tabela.
	 * @throws RuntimeException se a célula for encontrada, mas seu ID for nulo
	 *
	 * @author João
	 */
	@TechnicalDebt(
			description = "Verificar implementação do método",
			author = "João Victor de Morais",
			date = "10/09/2025"
	)
	public void selectOnModalTable(Pair<String, Object> dadosBusca) {
		String nomeDaColuna = dadosBusca.getLeft().trim();
		String nome = dadosBusca.getRight().toString();

		WebDriverWait wait = new WebDriverWait(driverWeb, DEFAULT_DURATION);

		// Constrói um seletor XPath
		String seletorLinha = String.format(
				"//table//tr[td[contains(., '%s') or contains(., '%s')]]",
				nome, nomeDaColuna
		);

		WebElement linhaDoItem;
		try {
			linhaDoItem = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(seletorLinha)));
		} catch (Exception e) {
			throw new RuntimeException("Não foi possível encontrar a linha com o nome: " + nome, e);
		}

		WebElement radio;
		try {
			radio = linhaDoItem.findElement(By.cssSelector("input[type='radio']"));
		} catch (Exception e) {
			throw new RuntimeException("Não foi possível encontrar o radio para o nome: " + nome, e);
		}

		if (!radio.isSelected()) {
			radio.click();
		}
	}

	public void selectOnContactTable(String idTable, String nome) {
		Runnable action = () -> {
			String xpathLinha = String.format("//td[contains(@id,'%s') and contains(normalize-space(.), \"%s\")]/ancestor::tr", idTable, nome);

			WebElement linha = defaultWait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xpathLinha)));
			WebElement checkbox = linha.findElement(By.cssSelector("input[type='checkbox']"));

			if (!checkbox.isSelected()) {
				checkbox.click();
			}
		};

		ZettaAssertions.forceRetry(action, "selectOnContactTable");
	}

	// *TUDO AQUI ACIMA FOI FEITO EXCLUSIVAMENTE*//

	/**
	 * Verifica se um elemento de input está bloqueado (desabilitado).
	 *.
	 * @param elementId O ID do elemento de input a ser verificado.
	 * @return true se o elemento estiver desabilitado, false caso contrário.
	 *
	 * @author João
	 */
	@Deprecated
	public boolean isInputDisabled(String elementId) {
		try {
			WebElement inputElement = this.getWebElementById(elementId);
			return !inputElement.isEnabled();
		} catch (Exception e) {
			LOGGER.warn("Elemento com ID '{}' não foi encontrado. Detalhes: {}", elementId, e.getMessage());
			return false;
		}
	}


	@Deprecated
	public void clickByTitle(String title) {
		LOGGER.trace("clickByTitle :: title={}", title);
		if (title == null) {
			return;
		}

		this.waitForLoadingJustInCase();

		Runnable r = () -> {
			WebElement we = driverWeb.findElement(By.cssSelector("[title='" + title + "']"));
			we.click();
		};
		ZettaAssertions.forceRetry(r, "clickByTitle");
	}

	@Deprecated
	public void writeById(String id, Object value) {
		this.writeById(id, value, null);
	}

	@Deprecated
	public void writeById(String id, Object value, String logMask) {
		if (value == null) {
			return;
		}
		if (value instanceof String && Strings.isBlank((String) value)) {
			LOGGER.warn("writeById() com string vazia não limpa o campo, considere usar clearById()");
			return;
		}
		if (value instanceof Number) {
			if ((value.equals(((Number) value).longValue())) && (((Number) value).longValue() != ((Number) value).intValue())) {
				value = ((Number) value).longValue();
			} else if (((Number) value).doubleValue() != ((Number) value).intValue()) {
				value = String.format("%.3f", ((Number) value).floatValue());
			} else {
				value = ((Number) value).intValue();
			}
		}

		LOGGER.trace("write :: id={} value={}", id, logMask == null ? value : value.toString().replaceAll(".", logMask));
		this.waitForLoadingJustInCase();
		// this.forcePositionById(id);
		WebElement we = driverWeb.findElement(By.cssSelector("[id$='" + id + "']"));
		while (we.getAttribute("value").length() > 0) {
			we.sendKeys(Keys.BACK_SPACE);
			we.sendKeys(Keys.DELETE);
		}
		we.sendKeys(value.toString());
	}

	@Deprecated
	public void sendEnterById(String id) {
		this.waitForLoadingJustInCase();
		WebElement we = driverWeb.findElement(By.cssSelector("[id$='" + id + "']"));
		we.sendKeys(Keys.ENTER);
	}
	//
	//
	// /**
	// * Seleciona valores em um combo
	// *
	// * @param id
	// * ID do elemento
	// * @param value
	// * Valor do Item de Opção
	// */
	// public void selectAutocompletedOptionById(final String id, Object value) {
	// LOGGER.trace("selectAutocompletedOption :: id={} value={}", id, value);
	// if (value == null) {
	// return;
	// }
	//
	// this.waitForLoadingJustInCase();
	//
	// WebElement we = DRIVER_WEB.findElement(By.cssSelector("[id$='" + id + "']"));
	//
	// /*Verifica se o combo não está readonly*/
	// if (we.isEnabled()) {
	// we.findElement(By.tagName("input")).sendKeys(value.toString());
	// final String xpathClasses = "//div[contains(@class, 'ng-option') and
	// contains(@class, 'ng-star-inserted') and contains(@role, 'option')]";
	//
	// while (we.findElements(By.xpath(xpathClasses)).isEmpty()) {
	// LOGGER.trace("selectAutocompletedOption :: waiting '{}' to appear.", value);
	// this.delay(0.5);
	// }
	// we.findElement(By.xpath(xpathClasses)).click();
	// }
	// }
	//
	//
	// /**
	// * Seleciona valores em um combo
	// *
	// * @param id
	// * ID do elemento
	// * @param value
	// * Valor do Item de Opção
	// */
	// public void selectOptionById(final String id, Object value) {
	// LOGGER.trace("selectOption :: id={} value={}", id, value);
	// if (value == null) {
	// return;
	// }
	//
	// this.waitForLoadingJustInCase();
	//
	// WebElement we = DRIVER_WEB.findElement(By.cssSelector("select[id$='" + id +
	// "']"));
	// /*Verifica se o combo não está readonly*/
	// if (we.isEnabled()) {
	// new Select(we).selectByVisibleText(value.toString());
	// }
	// }
	//
	//
	// /**
	// * Esse write é usado principalmente para popular o campo de data.
	// */
	// public void writeDateById(String id, Date value) {
	// if (value == null) {
	// return;
	// }
	// LOGGER.warn("writeDate :: id={} value={}", id, value);
	// this.waitForLoadingJustInCase();
	// //this.forcePositionById(id);
	// WebElement we = DRIVER_WEB.findElement(By.cssSelector("[id$='" + id + "']"));
	// we.sendKeys(MPFUtils.formatarDataBrParaInputDate(value));
	// }
	//
	//
	// public final void clickById(final String id) {
	// Runnable click = () -> {
	// WebElement we = null;
	// try {
	// waitForLoadingJustInCase();
	// LOGGER.trace("click :: id={}", id);
	// By by = By.cssSelector("[id$='" + id + "']");
	//
	// WAIT.until(ExpectedConditions.presenceOfElementLocated(by));
	//
	// we = DRIVER_WEB.findElement(by);
	//
	// we.click();
	// } catch(Exception e) {
	// this.forcePosition(we);
	// throw e;
	// }
	// };
	// forceRetry(click, "click");
	// }

	// private void forcePosition(WebElement we) {
	// if (we != null) {
	// JavascriptExecutor JS_DRIVER = (JavascriptExecutor) DRIVER_WEB;
	// JS_DRIVER.executeScript ("arguments[0].scrollIntoView({block: 'center',
	// inline: 'nearest'})", we);
	// }
	// }

	// public void forceRetry(final Runnable r, final String command) {
	// final int numberOfTries = 3;
	// for (int i = 0; i <= numberOfTries; i++) {
	// try {
	// r.run(); //[Terra] não quero criar thread mesmo, por isso chamei run() e não
	// start().
	// return;
	// } catch (Throwable e) {
	// if (i == numberOfTries) {
	// LOGGER.warn("{} NOT SUCCESSFUL. We have tried {} times before this message.",
	// command, i);
	// throw e;
	// }
	// final double delayInSeconds = Math.pow(2, i);
	// LOGGER.warn("{} NOT READY to check. Going to next try ({} of {} retries) in
	// {} seconds.", command, i+1, numberOfTries, delayInSeconds);
	// this.delay(delayInSeconds);
	// }
	// }
	// }

	// Only a delegate
	public void delay(double seconds) {
		ZettaUtils.delay(seconds);
	}

	/**
	 * Verifica *TRÊS* vezes se não tem blockOverlay antes de concluir.
	 *
	 * @author Terra
	 */
	@Deprecated
	public void waitForLoadingJustInCase() {
		this.delay(0.3);
		// try {
		// for (int i = 0; i < 3; i++) {
		// this.delay(0.01 + DELAY);
		// while (!this.getDocumentState().equals("complete") ||
		// this.existsByClassName("loading") || this.getNumberOfActiveAjax() > 0) {
		// if (i > 0) {
		// i = 0;
		// LOGGER.error("[WAIT-PROCEDURE] Recomeçou contagem");
		// }
		// this.delay(0.1 + DELAY); //Tempo de reteste (associado ao CPU)
		// }
		// }
		// } catch (Throwable t) {
		// // noop
		// }
	}

	@Deprecated
	public final String getDocumentState() {
		return (String) ((JavascriptExecutor) driverWeb).executeScript("return document.readyState");

	}
	//
	@Deprecated
	public final boolean existsByClassName(final String className) {
		return (Boolean) ((JavascriptExecutor) driverWeb).executeScript("return $('." + className + "').length > 0");
	}
	//
	//

	// public final boolean isVisibleByClassName(final String className) {
	// return (Boolean) ((JavascriptExecutor) DRIVER_WEB)
	// .executeScript("return $(\"." + className + "\").visibility === 'visible'");
	// }
	@Deprecated
	public final Long getNumberOfActiveAjax() {
		try {
			return (Long) ((JavascriptExecutor) driverWeb).executeScript("return jQuery.active");
		} catch (Exception e) {
			return 0L;
		}
	}

	@Deprecated
	public void go(String url) {
		driverWeb.get(url);
	}

	@Deprecated
	public final void assertTitleContains(String text) {
		// this.waitForLoadingJustInCase();

		// Runnable asserting = () -> {
		// assertTrue(ZettaAssertions.ourContains(DRIVER_WEB.getTitle(), text), "O
		// título da página não confere.");
		// };
		// this.forceRetry(asserting, "assertTitle");
	}

	@Deprecated
	public final void assertContainsTextById(String id, String text) {
		// LOGGER.trace("assert :: id={} text={}", id, text);
		// Runnable asserting = () -> {
		// //this.waitForLoadingJustInCase();
		// this.assertContains(DRIVER_WEB.findElement(By.id(id)), text);
		// };
		// this.forceRetry(asserting, "assertContainsById");
	}
	//
	// @Deprecated
	// /**
	// * Deve ser temporário. Pedir à equipe para incluir um ID.
	// */
	// public final void assertContainsTextByClassName(final String className, final
	// String text) {
	// LOGGER.trace("assert :: className={} text={}", className, text);
	//
	// Runnable asserting = () -> {
	// this.waitForLoadingJustInCase();
	// this.assertContains(DRIVER_WEB.findElement(By.className(className)), text);
	// };
	// this.forceRetry(asserting, "assertContainsByClassName");
	// }
	//
	//
	// public final void assertPageTitleContains(final String expectedTitle) {
	// this.assertContainsTextByClassName("page-title-heading", expectedTitle);
	// //TODO: Pedir para inserir ID.
	// }
	//

	//
	// @Deprecated
	// public final String getTextByClassName(String className) {
	// this.waitForLoadingJustInCase();
	// By by = By.className(className);
	//
	// WAIT.until(ExpectedConditions.presenceOfElementLocated(by));
	//
	// String text = DRIVER_WEB.findElement(by).getText();
	// if (text != null) {
	// return text.trim();
	// }
	// return null;
	// }
	//
	// public void assertContains(final String text, final String[] desiredTexts) {
	// Assert.assertNotNull(text, "O texto original veio nulo");
	// Assert.assertNotNull(desiredTexts, "O arranjo a verificar veio nulo");
	// Assert.assertNotEquals(0, desiredTexts.length, "O arranjo a verificar veio
	// vazio");
	// String msg = String.format("assert :: '%s' contains '%s'",
	// Arrays.toString(desiredTexts), text);
	// LOGGER.trace(msg);
	//
	// assertTrue(Arrays.stream(desiredTexts).anyMatch(desiredtext ->
	// desiredtext.contains(text)), msg);
	// }

	@Deprecated
	public final void assertContains(WebElement we, String desiredText) {
		assertNotNull(we);
		assertNotNull("O texto a verificar veio nulo", desiredText);

		final String text = we.getText();
		String msg = String.format("assert :: '%s' contains '%s'", text, desiredText);
		LOGGER.trace(msg);
		assertTrue(ZettaAssertions.ourContains(text, desiredText), msg);
	}

	//
	//// public final boolean ourContains(String text, String desiredText) {
	//// return text.trim().toUpperCase().replaceAll("\"", "").replaceAll("\\*",
	// "").replaceAll(":", "").contains(
	//// desiredText.trim().toUpperCase().replaceAll("\"", "").replaceAll("\\*",
	// "").replaceAll(":", ""));
	//// }
	//
	// // delegate
	// public final void clickOnDefaultSearchResultTable(int index) {
	// this.clickOnSearchResultTable(index);
	// }
	//
	// // delegate
	// public final void clickOnSearchResultTable(int index) {
	// this.clickOnSearchResultTableById("table", index);
	// }
	//
	// public final void clickOnSearchResultTableById(String id, int index) {
	// this.waitForLoadingJustInCase();
	// String cssSelector = String.format("table[id$='%s'] > tbody >
	// tr:nth-child(%d) > td:nth-child(2) > a", id,
	// index);
	// this.clickByCssSelector(cssSelector);
	// }
	//
	// public final void clickByCssSelector(final String cssSelector) {
	// Runnable click = () -> {
	// this.waitForLoadingJustInCase();
	// LOGGER.trace("click :: cssSelector={}", cssSelector);
	// By by = By.cssSelector(cssSelector);
	//
	// WAIT.until(ExpectedConditions.presenceOfElementLocated(by));
	//
	// DRIVER_WEB.findElement(by).click();
	// };
	// this.forceRetry(click, "click");
	// }
	//
	// public final void assertExactTextById(String id, String text) {
	// this.waitForLoadingJustInCase();
	// Assert.assertEquals(this.getTextById(id).trim(), text);
	// }
	//
	// public void goHome() {
	// this.go(Props.appUrl());
	// }
	//
	//
	// /**
	// * Seleciona valores em um combo
	// *
	// * @param id
	// * ID do elemento
	// * @param value
	// * Valor do Item de Opção
	// */
	// public final String getTextOptionById(final String id) {
	// LOGGER.trace("getTextOptionById :: id={}", id);
	//
	// this.waitForLoadingJustInCase();
	//
	// WebElement we = DRIVER_WEB.findElement(By.cssSelector("select[id$='" + id +
	// "']"));
	// return new Select(we).getFirstSelectedOption().getText();
	// }
	//
	//
	// public void writeTextAreaById(String id, Object value) {
	// if (value == null) {
	// return;
	// }
	// if (value instanceof String && Strings.isBlank((String) value)) {
	// LOGGER.warn("writeById() com string vazia não limpa o campo, considere usar
	// clearById()");
	// return;
	// }
	// if (value instanceof Number) {
	// if ((value.equals(((Number) value).longValue()))
	// && (((Number) value).longValue() != ((Number) value).intValue())) {
	// value = ((Number) value).longValue();
	// } else if (((Number) value).doubleValue() != ((Number) value).intValue()) {
	// value = String.format("%.3f", ((Number) value).floatValue());
	// } else {
	// value = ((Number) value).intValue();
	// }
	// }
	// LOGGER.trace("writeTextArea :: id={} value={}", id, value);
	// this.waitForLoadingJustInCase();
	// // this.forcePositionById(id);
	//
	// String xpath =
	// String.format("//textarea[@id='%s']/parent::*//div[@class='note-editable']",
	// id);
	//
	// WebElement we = DRIVER_WEB.findElement(By.xpath(xpath));
	// we.sendKeys(value.toString());
	// }
	//
	//
	//
	// public final String getTextByXPath(String xpathExpression) {
	// this.waitForLoadingJustInCase();
	// By by = By.xpath(xpathExpression);
	//
	// WAIT.until(ExpectedConditions.presenceOfElementLocated(by));
	//
	// //this.forcePositionByXPath(xpathExpression);
	// String text = DRIVER_WEB.findElement(by).getText();
	// if (text != null) {
	// return text.trim();
	// }
	// return null;
	// }
	//
	// public final void assertMessagePanelContainsText(String desiredText) {
	// assertNotNull("O texto a verificar veio nulo", desiredText);
	//
	// Runnable asserting = () -> {
	// final WebElement toastContainer =
	// DRIVER_WEB.findElement(By.id("toast-container"));
	// final String toastMessages = "//div[contains(@class, 'toast-title') or
	// contains(@class, 'toast-message')]";
	// StringBuilder messagePanelText = new StringBuilder();
	// for (WebElement toastMessage :
	// toastContainer.findElements(By.xpath(toastMessages))) {
	// messagePanelText.append(toastMessage.getText());
	// }
	// String msg = String.format("assert :: '%s' contains '%s'", messagePanelText,
	// desiredText);
	// LOGGER.trace(msg);
	// assertTrue(ZettaAssertions.ourContains(messagePanelText.toString(),
	// desiredText), msg);
	// };
	// this.forceRetry(asserting, "assert");
	// }
	//
	// public final void clickByClassName(final String className) {
	// Runnable click = () -> {
	// waitForLoadingJustInCase();
	// LOGGER.trace("click :: className={}", "." + className);
	// By by = By.className(className);
	//
	// WAIT.until(ExpectedConditions.presenceOfElementLocated(by));
	//
	// List<WebElement> elements = DRIVER_WEB.findElements(by);
	//
	// if (elements == null || elements.size() == 0) {
	// throw new NoSuchElementException("no elements found to click");
	// }
	//
	// for (int i = 0; i < elements.size(); i++) {
	// LOGGER.trace("click {}/{} :: className={}", i+1, elements.size(), "." +
	// className);
	// elements.get(i).click();
	// }
	// };
	// this.forceRetry(click, "click");
	// }
	//
	//
	// public void uploadFile(String id, String fileName) {
	// this.waitForLoadingJustInCase();
	// By by = By.id(id);
	//
	// WAIT.until(ExpectedConditions.presenceOfElementLocated(by));
	//
	// final String f = new File(Props.resourceFolder()).getAbsolutePath() +
	// File.separator + fileName;
	// DRIVER_WEB.findElement(by).sendKeys(f);
	// }

	@Deprecated
	public void clickByCssSelector(String cssSelector) {
		LOGGER.trace("clickByCssSelector :: cssSelector={}", cssSelector);
		this.waitForLoadingJustInCase();
		driverWeb.findElement(By.cssSelector(cssSelector)).click();
	}

	@Deprecated
	public void writeByCssSelector(String cssSelector, String value) {
		LOGGER.trace("clickByCssSelector :: cssSelector={}", cssSelector);
		this.waitForLoadingJustInCase();
		driverWeb.findElement(By.cssSelector(cssSelector)).sendKeys(value);
	}

}
