package br.ima.test.api.cases;

import static br.zettalenium.test.core.BasicRest.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONObject;
import org.testng.annotations.Test;

import br.ima.test.api.IMAAPITestCase;
import br.zettalenium.test.core.TestUtils;
import br.zettalenium.test.core.db.CleanIgnored;
import br.zettalenium.test.core.documentation.ZettaTest;

public class MinioAPITestCase extends IMAAPITestCase {
	private static final Logger LOGGER = LogManager.getLogger(MinioAPITestCase.class);

	private final static String API_PATH = "/minio";
	private final static String FILE_PATH = "minio/";

	@Test
	@ZettaTest(qaAnalyst = "João Victor de Morais",
			description = "Valida o upload de um novo arquivo e em seguida testa o download e a exclusão, garantindo que o sistema armazena e remove o arquivo corretamente.",
			createdAt = "12/06/2025")
	@CleanIgnored
	public void testFluxoSimples() {
		LOGGER.trace("Salva um novo arquivo");
		JSONObject nomeArquivo = TestUtils.jsonFromFile(FILE_PATH + "create.json");
		JSONObject resultCreate = post(API_PATH + "/upload", 201, nomeArquivo, "teste-minio.png", JSONObject.class);
		String fileId = resultCreate.getString("fileId");
		LOGGER.debug("Created Id: {}", fileId);
		assertNotNull(fileId);

		LOGGER.trace("Faz o download do arquivo e verifica o resultado");
		get(API_PATH + "/download/" + fileId, 200, null, String.class);

		LOGGER.trace("Deleta o registro recém criado e verifica o resultado.");
		delete(API_PATH + "/delete/" + fileId, 204, null, String.class);
	}
}
