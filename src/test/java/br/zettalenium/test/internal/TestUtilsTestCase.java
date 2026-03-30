package br.zettalenium.test.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

import java.util.regex.Pattern;

import br.ima.test.web.cases.CampoComplementarWebTestCase;
import br.ima.test.web.cases.PessoaFisicaWebTestCase;
import org.apache.commons.lang3.tuple.Pair;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;

import br.ima.test.web.cases.DivisaoMunicipalWebTestCase.DivisaoMunicipalForm;
import br.zettalenium.test.core.TestUtils;

/**
 * Classe que testa os métodos utilitários do projeto.
 * 
 * @author Terra
 */
public class TestUtilsTestCase {
    private static final Logger LOGGER = LoggerFactory.getLogger(TestUtilsTestCase.class);
    
    
    @Test
    public void testOurContains() {
    	LOGGER.trace("Testando Our Contains");
    	
    	assertTrue(TestUtils.ourContains("Organização excluída com sucesso", "excluída com sucesso"));
    	
    	assertTrue(TestUtils.ourContains("Organização deletada com sucesso", "deletada com sucesso"));
    	
    	final String er = ".*deletad.\scom\ssucesso";
    	assertTrue(Pattern.compile(er).matcher("Organização deletada com sucesso").matches());
    	assertTrue("Organização deletada com sucesso".matches(er));
    	assertTrue(TestUtils.ourContains("Organização deletada com sucesso", er));
    }
    
    
    @Test
    public void testOurJsonLoading() {
    	LOGGER.trace("Testando Our Json Loading");
    	
    	DivisaoMunicipalForm dmForm = TestUtils.fromJson(DivisaoMunicipalForm.class, "divisaomunicipal/teste.json");

    	LOGGER.trace(String.valueOf(dmForm.toBuilder()));
    	   	
    	assertNotNull(dmForm);
    }

    @Test
    public void testOurJsonLoadingComplex() {
    	LOGGER.trace("Testando Our Json Loading Complex");

    	CampoComplementarWebTestCase.CampoComplementarForm ccForm =
    			TestUtils.fromJson(CampoComplementarWebTestCase.CampoComplementarForm.class, "estabelecimentoagropecuario/teste.json");

    	LOGGER.trace(String.valueOf(ccForm.toBuilder()));

    	assertNotNull(ccForm);
    }

    @Test
    public void testOurJsonLoadingData() {
    	LOGGER.trace("Testando Our Json Loading Complex Data");

    	PessoaFisicaWebTestCase.PessoaFisicaForm pfForm =
    			TestUtils.fromJson(PessoaFisicaWebTestCase.PessoaFisicaForm.class, "produtorproprietario/teste.json");

    	LOGGER.trace(String.valueOf(pfForm.toBuilder()));

    	assertNotNull(pfForm);
    }

	@Test
	public void testApplyOverridesArrayBehavior() {
		LOGGER.trace("Testando applyOverrides");
		JSONObject json = new JSONObject();

		TestUtils.applyOverrides(
				json,
				Pair.of("pessoaList[0].id", 10),
				Pair.of("pessoaList[0].version", 0)
		);

		assertTrue(json.has("pessoaList"));
		assertEquals(1, json.getJSONArray("pessoaList").length());

		JSONObject pessoa0 = json.getJSONArray("pessoaList").getJSONObject(0);
		assertEquals(10, pessoa0.getInt("id"));
		assertEquals(0, pessoa0.getInt("version"));

		TestUtils.applyOverrides(
				json,
				Pair.of("pessoaList[1].id", 20)
		);

		assertEquals(2, json.getJSONArray("pessoaList").length());
		assertEquals(
				20,
				json.getJSONArray("pessoaList").getJSONObject(1).getInt("id")
		);

		try {
			TestUtils.applyOverrides(json, Pair.of("pessoaList[3].id", 30));
			fail("Deveria ter lançado IndexOutOfBoundsException");
		} catch (IndexOutOfBoundsException e) {
			assertTrue(e.getMessage().contains("Índice"));
		}
	}
}
