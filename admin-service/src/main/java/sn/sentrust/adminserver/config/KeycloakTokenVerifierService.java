
package sn.sentrust.adminserver.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class KeycloakTokenVerifierService {
    public boolean verifyToken(String token) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            Date now = new Date();

            Date exp = signedJWT.getJWTClaimsSet().getExpirationTime();
            Date iat = signedJWT.getJWTClaimsSet().getIssueTime();

            if (exp != null && now.after(exp)) {
                System.out.println("❌ Token expiré selon 'exp' !");
                return false;
            }

            if (iat != null) {
                Instant maxAllowedExp = iat.toInstant().plusSeconds(15 * 60);
                if (Instant.now().isAfter(maxAllowedExp)) {
                    System.out.println("❌ Token expiré selon politique locale (15 min) !");
                    return false;
                }
            }
            long remainingSeconds = Duration.between(Instant.now(), exp.toInstant()).toSeconds();
            System.out.println("⏱ Temps restant avant expiration : " + remainingSeconds + " secondes");

            String issuer = signedJWT.getJWTClaimsSet().getIssuer();
            if (!"https://keycloak-prod.bnde.sn:8443/auth/realms/master".equals(issuer)) {
                System.out.println("❌ Issuer invalide : " + issuer);
                return false;
            }

            System.out.println("✅ Token valide !");
            return true;

        } catch (Exception e) {
            System.out.println("❌ Erreur vérification token : " + e.getMessage());
            return false;
        }
    }



    public Map<String, Object> refreshToken(RestTemplate restTemplate, String refreshToken) {
        try {
            String KEYCLOAK_TOKEN_URL = "https://keycloak-prod.bnde.sn:8443/auth/realms/master/protocol/openid-connect/token";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("grant_type", "refresh_token");
            body.add("client_id", "stt_client");
            body.add("client_secret", "7ouNIqa0RlvdU6xRMUmCgbVR2hxEa3MC");
            body.add("refresh_token", refreshToken);

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(KEYCLOAK_TOKEN_URL, request, String.class);

            if (!response.getStatusCode().is2xxSuccessful()) {
                System.out.println("❌ Erreur lors du refresh token : " + response.getBody());
                return null;
            }

            ObjectMapper mapper = new ObjectMapper();
            JsonNode jsonNode = mapper.readTree(response.getBody());

            String newAccessToken = jsonNode.path("access_token").asText();
            String newRefreshToken = jsonNode.path("refresh_token").asText();
            long expiresInSeconds = jsonNode.path("expires_in").asLong(0);
            expiresInSeconds = 15 * 60;
            Instant expirationDate = Instant.now().plusSeconds(expiresInSeconds);

            Map<String, Object> result = new HashMap<>();
            result.put("access_token", newAccessToken);
            result.put("refresh_token", newRefreshToken);
            result.put("expires_at", expirationDate.toString());

            System.out.println("🔁 Nouveau token Keycloak généré avec succès !");
            return result;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


}

