
package org.stt.sib_service.service.amplitude;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.ssl.SSLContextBuilder;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;


@Slf4j
@Service
public class TokenService {

    private static final String login  = "loansk";
    @Value("${amp.password}")
    private String password;

    @Value("${amp.bassic.token}")
    private String basicToken;

    @Value("${amp.token.url}")
    private String tokenUrl;

    private String accessToken;
    private long   expiryTime;

    private static final String GRANT_TYPE = "password";

    @PostConstruct
    public void logConfig() {
        log.info("=== AMP TokenService CONFIG ===");
        log.info("tokenUrl   : {}", tokenUrl);
        log.info("login      : {}", login);
        log.info("basicToken : {}", basicToken);
        log.info("password   : {}", password);
    }

    public String getAccessToken() throws IOException, NoSuchAlgorithmException,
            KeyStoreException, KeyManagementException {
        if (isTokenExpired()) {
            log.info("Token expiré, renouvellement...");
            refreshAccessToken();
        }
        return accessToken;
    }

    private boolean isTokenExpired() {
        return System.currentTimeMillis() >= expiryTime;
    }

    public synchronized void refreshAccessToken() throws IOException,
            NoSuchAlgorithmException, KeyStoreException, KeyManagementException {

        SSLContext sslContext = SSLContextBuilder.create()
                .loadTrustMaterial((chain, authType) -> true)
                .build();

        try (CloseableHttpClient httpClient = HttpClients.custom()
                .setSSLContext(sslContext)
                .setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)
                .build()) {

            HttpPost httpPost = new HttpPost(tokenUrl);

            httpPost.setHeader("Content-Type", "application/x-www-form-urlencoded");
            httpPost.setHeader("Accept", "application/json");


            String encodedPassword = URLEncoder.encode(password, StandardCharsets.UTF_8);

            String body = "grant_type=" + GRANT_TYPE
                    + "&username="      + login
                    + "&password="      + encodedPassword
                    + "&Authorization=" + basicToken;

            httpPost.setEntity(new StringEntity(body, "UTF-8"));

            log.info("=== TOKEN REQUEST ===");
            log.info("URL             : {}", tokenUrl);
            log.info("username        : {}", login);
            log.info("password encodé : {}", encodedPassword);
            log.info("basicToken      : {}", basicToken);

            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {

                int statusCode = response.getStatusLine().getStatusCode();
                log.info("=== TOKEN RESPONSE === Status: {}", statusCode);

                HttpEntity responseEntity = response.getEntity();
                if (responseEntity == null) {
                    throw new RuntimeException("Token: réponse vide du serveur");
                }

                String jsonResponse = EntityUtils.toString(responseEntity, "UTF-8");
                log.info("Body: {}", jsonResponse);

                if (statusCode == 401) {
                    throw new RuntimeException("401 Unauthorized - Body: " + jsonResponse);
                }
                if (statusCode != 200) {
                    throw new RuntimeException("Erreur token HTTP " + statusCode + " - Body: " + jsonResponse);
                }

                parseTokenResponse(jsonResponse);
            }
        }
    }

    private void parseTokenResponse(String jsonResponse) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode rootNode = mapper.readTree(jsonResponse);

        if (!rootNode.has("access_token")) {
            log.error("❌ Pas de access_token dans la réponse: {}", jsonResponse);
            throw new RuntimeException("access_token absent de la réponse: " + jsonResponse);
        }

        accessToken = rootNode.path("access_token").asText();
        int expiresIn = rootNode.path("expires_in").asInt(3600);
        expiryTime = System.currentTimeMillis() + (expiresIn * 1000L);
        log.info("✅ Token obtenu, expire dans {}s", expiresIn);
    }
}

