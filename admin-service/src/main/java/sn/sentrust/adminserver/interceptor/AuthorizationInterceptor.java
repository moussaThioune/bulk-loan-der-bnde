package sn.sentrust.adminserver.interceptor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.keycloak.KeycloakSecurityContext;
import org.keycloak.representations.AccessToken;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import sn.sentrust.adminserver.entities.Autorisation;
import sn.sentrust.adminserver.service.AutorisationService;
import sn.sentrust.adminserver.service.PrivillegeService;
import java.util.List;
import java.util.Map;


@Component
public class AuthorizationInterceptor implements HandlerInterceptor {

    private final AutorisationService autorisationService;


    public AuthorizationInterceptor(AutorisationService autorisationService) {
        this.autorisationService = autorisationService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        String requestURI = request.getRequestURI();
        String method = request.getMethod();

        String roleCode = getUserRoleFromRequest(request);

        if (roleCode == null) {
            throw new UnauthorizedException("Aucun rôle trouvé pour l'utilisateur");
        }

        if (!hasPrivilegeForURI(roleCode, requestURI)) {
            throw new AccessDeniedException(
                    String.format("Le rôle '%s' n'a pas le privilège d'accéder à l'URI '%s'",
                            roleCode, requestURI)
            );
        }

        return true;
    }


    private boolean hasPrivilegeForURI(String roleCode, String requestURI) {
        try {

            List<Autorisation> autorisations = autorisationService.getAutorisationsByRoleCode(roleCode);

            if (autorisations == null || autorisations.isEmpty()) {
                return false;
            }

            return autorisations.stream()
                    .map(Autorisation::getPrivillege)
                    .filter(privilege -> privilege != null && privilege.getUri() != null)
                    .anyMatch(privilege -> matchesURI(requestURI, privilege.getUri()));

        } catch (Exception e) {

            System.err.println("Erreur lors de la vérification des privilèges: " + e.getMessage());
            return false;
        }
    }


    private boolean matchesURI(String requestURI, String privilegeURI) {
        if (privilegeURI == null || privilegeURI.isEmpty()) {
            return false;
        }

        if (privilegeURI.equals(requestURI)) {
            return true;
        }

        if (privilegeURI.endsWith("/**")) {
            String basePath = privilegeURI.substring(0, privilegeURI.length() - 3);
            return requestURI.startsWith(basePath);
        }

        if (privilegeURI.endsWith("/*")) {
            String basePath = privilegeURI.substring(0, privilegeURI.length() - 2);
            return requestURI.startsWith(basePath) &&
                    requestURI.substring(basePath.length()).indexOf('/') == -1;
        }

        return matchesPathPattern(requestURI, privilegeURI);
    }


    private boolean matchesPathPattern(String requestURI, String pattern) {
        String[] requestParts = requestURI.split("/");
        String[] patternParts = pattern.split("/");

        if (requestParts.length != patternParts.length) {
            return false;
        }

        for (int i = 0; i < requestParts.length; i++) {
            String patternPart = patternParts[i];
            String requestPart = requestParts[i];

            if (patternPart.startsWith("{") && patternPart.endsWith("}")) {
                continue;
            }

            if (!patternPart.equals(requestPart)) {
                return false;
            }
        }

        return true;
    }


    private String getUserRoleFromRequest(HttpServletRequest request) {

        String roleFromKeycloak = getRoleFromKeycloakContext();
        if (roleFromKeycloak != null) {
            return roleFromKeycloak;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return extractRoleFromJWT(authHeader.substring(7));
        }

        Object roleFromSession = request.getSession().getAttribute("userRole");
        if (roleFromSession != null) {
            return roleFromSession.toString();
        }

        String roleHeader = request.getHeader("X-User-Role");
        if (roleHeader != null) {
            return roleHeader;
        }

        return null;
    }

    private String extractRoleFromJWT(String token) {
        try {
            if (autorisationService != null) {
                return autorisationService.getRoleFromToken(token);
            }
            return null;
        } catch (Exception e) {
            throw new UnauthorizedException("Token invalide: " + e.getMessage());
        }
    }


    public String getRoleFromKeycloakContext() {
        try {
            KeycloakSecurityContext keycloakSecurityContext =
                    (KeycloakSecurityContext) SecurityContextHolder.getContext()
                            .getAuthentication().getCredentials();

            if (keycloakSecurityContext != null) {
                AccessToken accessToken = keycloakSecurityContext.getToken();

                AccessToken.Access realmAccess = accessToken.getRealmAccess();
                if (realmAccess != null && realmAccess.getRoles() != null) {
                    return realmAccess.getRoles().iterator().next();
                }

                Map<String, AccessToken.Access> resourceAccess = accessToken.getResourceAccess();
                if (resourceAccess != null && !resourceAccess.isEmpty()) {
                    AccessToken.Access clientAccess = resourceAccess.values().iterator().next();
                    if (clientAccess != null && clientAccess.getRoles() != null) {
                        return clientAccess.getRoles().iterator().next();
                    }
                }
            }
        } catch (Exception e) {

            System.err.println("Erreur avec KeycloakSecurityContext: " + e.getMessage());
        }

        return null;
    }
}



