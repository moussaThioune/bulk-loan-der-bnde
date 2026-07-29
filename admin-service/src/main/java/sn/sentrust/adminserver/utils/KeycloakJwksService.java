package sn.sentrust.adminserver.utils;

import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URL;
import java.security.interfaces.RSAPublicKey;
import java.util.List;

@Service
public class KeycloakJwksService {

    @Value("${keycloak.admin.realm-certs}")
    private String jwksUrl;

    public RSAPublicKey getPublicKeyByKid(String kid) throws Exception {
        JWKSet jwkSet = JWKSet.load(new URL(jwksUrl));
        List<JWK> keys = jwkSet.getKeys();

        for (JWK key : keys) {
            if (key.getKeyID().equals(kid)) {
                RSAKey rsaKey = (RSAKey) key;
                return rsaKey.toRSAPublicKey();
            }
        }

        throw new IllegalArgumentException("Clé avec kid " + kid + " non trouvée dans JWKS");
    }
}