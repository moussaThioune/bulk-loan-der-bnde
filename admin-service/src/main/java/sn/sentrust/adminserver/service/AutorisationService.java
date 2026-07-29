package sn.sentrust.adminserver.service;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import sn.sentrust.adminserver.entities.Autorisation;
import sn.sentrust.adminserver.interceptor.UnauthorizedException;
import sn.sentrust.adminserver.repository.AutorisationRepository;
import java.util.Base64;
import java.util.List;

@Service
public class AutorisationService {

    private final AutorisationRepository autorisationRepository;

    public AutorisationService(AutorisationRepository autorisationRepository) {
        this.autorisationRepository = autorisationRepository;
    }

    public List<Autorisation> getAutorisationsByRoleCode(String roleCode) {
        return autorisationRepository.findByRoleCode(roleCode);
    }

    public boolean hasPrivilege(String roleCode, String privilegeCode) {
        return autorisationRepository.existsByRoleCodeAndPrivillegeCode(roleCode, privilegeCode);
    }

    @Value("${keycloak.admin.realm}")
    private String keycloakRealm;
    @Value("${keycloak.admin.client-id}")
    private String keycloakClientId;


    public String getRoleFromToken(String token) {
        try {
            String[] chunks = token.split("\\.");
            if (chunks.length != 3) {
                throw new UnauthorizedException("Format de token JWT invalide");
            }

            Base64.Decoder decoder = Base64.getUrlDecoder();
            String payload = new String(decoder.decode(chunks[1]));
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode claims = objectMapper.readTree(payload);

            String role = extractRoleFromKeycloakClaims(claims);

            return role;
        } catch (Exception e) {
            throw new UnauthorizedException("Erreur lors du décodage du token Keycloak: " + e.getMessage());
        }
    }


    private String extractRoleFromKeycloakClaims(JsonNode claims) {

        JsonNode resourceAccess = claims.get("resource_access");
        if (resourceAccess != null) {
            JsonNode clientAccess = resourceAccess.get(keycloakClientId);
            if (clientAccess != null) {
                JsonNode roles = clientAccess.get("roles");
                if (roles != null && roles.isArray() && roles.size() > 0) {
                    return roles.get(0).asText();
                }
            }
        }

        JsonNode realmAccess = claims.get("realm_access");
        if (realmAccess != null) {
            JsonNode roles = realmAccess.get("roles");
            if (roles != null && roles.isArray()) {
                for (JsonNode role : roles) {
                    String roleStr = role.asText();
                    if (!roleStr.equals("default-roles-" + keycloakRealm) &&
                            !roleStr.equals("offline_access") &&
                            !roleStr.equals("uma_authorization")) {
                        return roleStr;
                    }
                }
            }
        }

        JsonNode customRole = claims.get("role");
        if (customRole != null) {
            return customRole.asText();
        }

        JsonNode groups = claims.get("groups");
        if (groups != null && groups.isArray() && groups.size() > 0) {
            return groups.get(0).asText();
        }

        return "USER";
    }
}