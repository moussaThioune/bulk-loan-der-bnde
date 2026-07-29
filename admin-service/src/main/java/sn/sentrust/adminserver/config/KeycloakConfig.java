package sn.sentrust.adminserver.config;
import org.jboss.resteasy.client.jaxrs.ResteasyClient;
import org.jboss.resteasy.client.jaxrs.ResteasyClientBuilder;
import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import javax.net.ssl.SSLContext;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.ssl.SSLContextBuilder;

@Configuration
public class KeycloakConfig {

    @Value("${keycloak.admin.username}")
    private String adminUsername;
    @Value("${keycloak.admin.password}")
    private String adminPassword;
    @Value("${keycloak.admin.realm}")
    private String realm;
    @Value("${keycloak.admin.client-id}")
    private String clientId;
    @Value("${keycloak.admin.client-secret}")
    private String clientSecret;
    @Value("${keycloak.admin.url}")
    private String serverUrl;
    @Value("${keycloak.admin.locale.auth-server-url}")
    private String serverUrlLocale;
    @Value("${keycloak.admin.locale.realm}")
    private String realmLocale;
    @Value("${keycloak.admin.locale.username}")
    private String username;
    @Value("${keycloak.admin.locale.password}")
    private String password;
    @Value("${keycloak.admin.locale.client-id}")
    private String clientLocaleId;


    @Bean
    public Keycloak keycloak() throws Exception {

        SSLContext sslContext = SSLContextBuilder.create()
                .loadTrustMaterial((chain, authType) -> true)
                .build();

        CloseableHttpClient httpClient = HttpClients.custom()
                .setSSLContext(sslContext)
                .setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)
                .build();

        ResteasyClient resteasyClient = (ResteasyClient) ResteasyClientBuilder.newBuilder()
                .sslContext(sslContext)
                .hostnameVerifier((s, session) -> true)
                .build();


        return KeycloakBuilder.builder()
                .serverUrl(serverUrlLocale)
                .realm(realmLocale)
                .username(username)
                .password(password)
                .clientId(clientLocaleId)
                .grantType(OAuth2Constants.PASSWORD)
                .resteasyClient(resteasyClient)
                .build();
    }





}
