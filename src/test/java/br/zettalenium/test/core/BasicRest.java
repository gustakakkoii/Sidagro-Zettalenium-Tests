package br.zettalenium.test.core;

import static org.testng.Assert.assertEquals;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;

import org.apache.hc.client5.http.classic.methods.HttpDelete;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.classic.methods.HttpPut;
import org.apache.hc.client5.http.classic.methods.HttpUriRequest;
import org.apache.hc.client5.http.classic.methods.HttpUriRequestBase;
import org.apache.hc.client5.http.entity.mime.FileBody;
import org.apache.hc.client5.http.entity.mime.MultipartEntityBuilder;
import org.apache.hc.client5.http.entity.mime.StringBody;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.protocol.HttpClientContext;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.ParseException;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.util.Strings;
import org.json.JSONException;
import org.testng.Assert;

/**
 * Classe centralizadora de chamadas dos serviços REST.
 * Toda requisição é feita pelo método get() ou post()
 * ou put() ou delete().
 * 
 * @author Terra
 */
public class BasicRest {
    private static final org.apache.logging.log4j.Logger LOGGER = LogManager.getLogger(BasicRest.class);
    
    private BasicRest() {}
    
    /**
     * Método de fachada para HTTP GET. 
     * @author Terra
     */
    public static <T> T get(final String path, Integer expectedResponseCode, final Object inputFileNameOrJson, final Class<T> returningClazz) {
        return request(HttpGet.class, Props.appApi(), "", path, expectedResponseCode, inputFileNameOrJson, null, returningClazz);
    }

    /**
     * Apenas um delegate. O post teve sobreposição para enviar com ou sem multipart.
     * @author Terra
     */
    public static <T> T post(final String path, Integer expectedResponseCode, final Object inputFileNameOrJson, final Class<T> returningClazz) {
        return post(path, expectedResponseCode, inputFileNameOrJson, null, returningClazz);
    }
    
    /**
     * Método de fachada para HTTP POST. 
     * 
     * No parâmetro `multiPartFileNameOrNames` passe "arquivo.pdf" ou new String[]{"arquivo1.pdf", "arquivo2.pdf"}
     * 
     * @author Terra
     */
    public static <T> T post(final String path, Integer expectedResponseCode, final Object inputFileNameOrJson, final Object multiPartFileNameOrNames, final Class<T> returningClazz) {
    	Assert.assertTrue(multiPartFileNameOrNames == null || multiPartFileNameOrNames instanceof String || multiPartFileNameOrNames instanceof String[], 
    			"O parâmetro `multiPartFileNameOrNames` deve ser String quando a API receber apenas um documento ou String[] quando forem vários.");
        return request(HttpPost.class, Props.appApi(), "", path, expectedResponseCode, inputFileNameOrJson, multiPartFileNameOrNames, returningClazz);
    }
    /**
     * Método de fachada para HTTP DELETE. 
     * @author Terra
     */
    public static <T> T delete(final String path, Integer expectedResponseCode, final Object inputFileNameOrJson, final Class<T> returningClazz) {
        return request(HttpDelete.class, Props.appApi(), "", path, expectedResponseCode, inputFileNameOrJson, null, returningClazz);
    }
    
    /**
     * Método de fachada para HTTP PUT. 
     * 
     * No parâmetro `multiPartFileNameOrNames` passe "arquivo.pdf" ou new String[]{"arquivo1.pdf", "arquivo2.pdf"}
     * 
     * @author Terra
     */
    public static <T> T put(final String path, Integer expectedResponseCode, final Object inputFileNameOrJson, final Object multiPartFileNameOrNames, final Class<T> returningClazz) {
    	return request(HttpPut.class, Props.appApi(), "", path, expectedResponseCode, inputFileNameOrJson, multiPartFileNameOrNames, returningClazz);
    }
    
    /**
     * Apenas um delegate. O put teve sobreposição para enviar com ou sem multipart.
     * @author Terra
     */
    public static <T> T put(final String path, Integer expectedResponseCode, final Object inputFileNameOrJson, final Class<T> returningClazz) {
    	return put(path, expectedResponseCode, inputFileNameOrJson, null, returningClazz);
    }
    
    /**
     * Método genérico e privado para invocação de serviços REST.
     * @param path Parte da URL *após* URL/v1/{path}
     * @param multiPartFileName TODO
     * @return Instância da classe 'returningClazz', mas espera-se JSONObject
     * @author Terra
     */
    @SuppressWarnings("deprecation")
    private static <T> T request(final Class<? extends HttpUriRequestBase> method, final String uriString, final String commonPath, final String path, final Integer responseCode, final Object inputFileNameOrJson, final Object multiPartFileNameOrNames, final Class<T> returningClazz) {   	
    	try {
            URI uri = new URI(uriString);
            String portStr =  (uri.getPort() != -1) ? ":" + uri.getPort() : "";
            String protocol = uri.isAbsolute() ? uri.toURL().getProtocol() : "http";
            
            HttpClientContext context = HttpClientContext.create();

            String targetURL = protocol + "://" + uri.getHost() + portStr + uri.getPath() + path.replace(" ", "%20");
            HttpUriRequest request = method.getDeclaredConstructor(String.class).newInstance(targetURL); 
            includeJsonAndMultiPartFile(request, inputFileNameOrJson, multiPartFileNameOrNames);
            
			if (Strings.isNotBlank(Props.appToken())) {
				request.addHeader("Authorization", "Bearer " + Props.appToken());
			} else {
				LOGGER.warn("Token Bearer não informado.");
			}
            
            LOGGER.debug("Running service {} {} with header {}", request.getMethod(), targetURL, request.getHeaders());
    
            try (CloseableHttpClient httpClient = HttpClientBuilder.create().build(); //.setRedirectStrategy(new LaxRedirectStrategy())
				CloseableHttpResponse response = httpClient.execute(request,context)) {

            	HttpEntity entity = response.getEntity();
                if (entity != null && entity.getContentLength() != 0) {
                    Constructor<T> cons = returningClazz.getConstructor(String.class);
                    T obj = (T) cons.newInstance(EntityUtils.toString(entity));
                    LOGGER.debug("[REST] {}", path);

                    if (inputFileNameOrJson != null) {
                        LOGGER.debug("Payload enviado:");
                        TestUtils.logJson(inputFileNameOrJson);
                    }

                    LOGGER.debug("Resposta recebida:");
                    TestUtils.logJson(obj);

                    if (responseCode != null) {
                        assertEquals(response.getCode(), responseCode);
                    }

                    return obj;
                }
            } catch (IOException e) {
                LOGGER.error("Erro de leitura/escrita HTTP.", e);
                throw new TestRunnerException(e);
            } catch (ParseException e) {
                LOGGER.error("Erro de parser ao construir JSONObject.", e);
                throw new TestRunnerException(e);
            } catch (JSONException e) {
                LOGGER.error("Erro ao construir JSONObject.", e);
                throw new TestRunnerException(e);
            } catch (InstantiationException e) {
                LOGGER.error("Erro ao instanciar {}.", returningClazz.getSimpleName(), e);
                throw new TestRunnerException(e);
            } catch (IllegalAccessException e) {
                LOGGER.error("Erro ao obter construtor com String.", e);
                throw new TestRunnerException(e);
            } catch (IllegalArgumentException e) {
                LOGGER.error("Erro ao passar argumentos ao construtor.", e);
                throw new TestRunnerException(e);
            } catch (InvocationTargetException e) {
                LOGGER.error("Erro ao invocar construtor com String.", e);
                throw new TestRunnerException(e);
            } catch (NoSuchMethodException e) {
                LOGGER.error("Não existe construtor com String em {}.", returningClazz.getSimpleName(), e);
                throw new TestRunnerException(e);
            } catch (SecurityException e) {
                LOGGER.error("Construtor com String da classe {} não permite acesso por questões de segurança.", returningClazz.getSimpleName(), e);
                throw new TestRunnerException(e);
            }
            return null;
        } catch (URISyntaxException e) {
            LOGGER.error("URI {} invalida.", uriString, e);
            throw new TestRunnerException(e);
        } catch (MalformedURLException e) {
            LOGGER.error("URI {} mal formada.", uriString, e);
            throw new TestRunnerException(e);
        } catch (InstantiationException  | IllegalAccessException | IllegalArgumentException | InvocationTargetException | NoSuchMethodException | SecurityException e) {
        	LOGGER.error("Erro na instanciação por reflexão do método HTTP.");
            throw new TestRunnerException(e);
		} 
    }

	private static void includeJsonAndMultiPartFile(final HttpUriRequest request, final Object inputFileNameOrJson, final Object multiPartFileNameOrNames) {
		final String inputString = loadInputFileNameOrJson(inputFileNameOrJson);
		
		if (inputString != null && multiPartFileNameOrNames == null) {
			request.setEntity(new StringEntity(inputString, ContentType.APPLICATION_JSON));
		} else if (inputString != null && multiPartFileNameOrNames != null && multiPartFileNameOrNames instanceof String) {
			request.setEntity(
				MultipartEntityBuilder.create()
		            .addPart("file", new FileBody(getMultiPartFile((String) multiPartFileNameOrNames), ContentType.DEFAULT_BINARY))
		            .addPart("json", new StringBody(inputString, ContentType.APPLICATION_JSON))
		            .build()
			);
		} else if (inputString != null && multiPartFileNameOrNames != null && multiPartFileNameOrNames instanceof String[]) {
			MultipartEntityBuilder builder = MultipartEntityBuilder.create();
			
			builder.addBinaryBody("json", inputString.getBytes(), ContentType.APPLICATION_JSON, "json");
			for (String documento : (String[]) multiPartFileNameOrNames) {
				final File file = getMultiPartFile(documento);
				builder.addBinaryBody("documentos", file, ContentType.DEFAULT_BINARY, file.getName());
			}
			
			request.setEntity(builder.build());
		} 
	}

	private static File getMultiPartFile(String documento) {
		return new File(TestUtils.RESOURCE_FOLDER + "/multipartfiles/" + documento);
	}


	private static String loadInputFileNameOrJson(Object inputFileNameOrJson) {
    	if (inputFileNameOrJson == null) {
    		return null;
    	}
    	
    	if (inputFileNameOrJson instanceof String) {
    		String result = TestUtils.readTextFile(TestUtils.RESOURCE_FOLDER + "/rest/" + (String) inputFileNameOrJson);
    		if (result != null) {
    			return result;
    		}
    	}
    	
    	/*[Terra] Se for JSONObject ou String, retorna o toString()*/
    	return inputFileNameOrJson.toString();
	}
}
