package br.zettalenium.util;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;

import org.apache.hc.client5.http.ClientProtocolException;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.ParseException;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.json.JSONArray;
import org.json.JSONObject;

public class ChromeDriverUpdater {

	private static final String JSON_URL = "https://googlechromelabs.github.io/chrome-for-testing/last-known-good-versions-with-downloads.json";
	private static final String RELATIVE_DOWNLOAD_PATH = "src/test/resources/driver/";
	private static final String DOWNLOADED_FILENAME = "chromedriver_mac-arm64.zip";
	
	public static void main(String[] args) throws ClientProtocolException, IOException, URISyntaxException, ParseException {
		// Fetch the JSON using Apache HttpClient
		CloseableHttpClient httpClient = HttpClients.createDefault();
		HttpGet request = new HttpGet(JSON_URL);
		try (ClassicHttpResponse response = httpClient.executeOpen(null, request, null)) {
			HttpEntity entity = response.getEntity();
		
			// Parse the JSON
			if (entity != null) {
				String result = EntityUtils.toString(entity);
				JSONObject raiz = new JSONObject(result);
				JSONArray jsonArray = raiz.getJSONObject("channels").getJSONObject("Stable").getJSONObject("downloads")
						.getJSONArray("chromedriver");
				for (int i = 0; i < jsonArray.length(); i++) {
					JSONObject obj = jsonArray.getJSONObject(i);
					if ("mac-arm64".equals(obj.getString("platform"))) {
						// Download chromedriver
						String downloadUrl = obj.getString("url");
						downloadFile(downloadUrl, RELATIVE_DOWNLOAD_PATH + DOWNLOADED_FILENAME);
						System.out.println("Downloaded chromedriver to chromedriver_mac-arm64.zip");
						return;
					}
				}
			}
		}
	}

	private static void downloadFile(String url, String localFilename) throws MalformedURLException, IOException, URISyntaxException {
		try (InputStream in = new URI(url).toURL().openStream();
				ReadableByteChannel rbc = Channels.newChannel(in);
				FileOutputStream fos = new FileOutputStream(localFilename)) {
			fos.getChannel().transferFrom(rbc, 0, Long.MAX_VALUE);
		}
	}

}
