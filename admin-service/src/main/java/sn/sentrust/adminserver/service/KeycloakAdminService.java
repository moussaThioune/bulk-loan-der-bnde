package sn.sentrust.adminserver.service;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.ssl.SSLContextBuilder;
import org.apache.http.ssl.SSLContexts;
import org.apache.http.util.EntityUtils;
import org.json.JSONObject;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import sn.sentrust.adminserver.dto.KeycloakUserDto;
import sn.sentrust.adminserver.entities.User;
import sn.sentrust.adminserver.exceptions.ClientNotFoundException;
import sn.sentrust.adminserver.entities.KeycloakUserRequest;
import sn.sentrust.adminserver.entities.Autorisation;
import sn.sentrust.adminserver.entities.Privillege;
import sn.sentrust.adminserver.repository.AutorisationRepository;
import sn.sentrust.adminserver.repository.KeycloakUserRequestRepository;
import java.security.cert.X509Certificate;
import java.util.List;
import java.util.*;
import java.util.stream.Collectors;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.Collections;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import javax.net.ssl.SSLContext;

@Slf4j
@Service
@RequiredArgsConstructor
public class KeycloakAdminService {
    @Value("${keycloak.client-id}")
    private String sttClientId;
    @Value("${keycloak.client-secret}")
    private String sttClientSecret;
    @Value("${keycloak.auth}")
    private String sttUrl;
    @Value("${keycloak.grant-type}")
    private String sttGrantType;
    @Value("${keycloak.admin.url}")
    private String keycloakAdminUrl;
    @Value("${keycloak.admin.username}")
    private String keycloakAdminUsername;
    @Value("${keycloak.admin.password}")
    private String keycloakAdminPassword;
    @Value("${keycloak.admin.realm}")
    private String keycloakRealm;
    @Value("${keycloak.auth}")
    private String KEYCLOAK_TOKEN_URL;
    @Value("${keycloak.admin.client-id}")
    private String clientId;
    @Value("${keycloak.admin.client-uuid}")
    private String clientUUID;
    @Value("${keycloak.admin.client-secret}")
    private String clientSecret;
    @Value("${keycloak.admin.client-credentials}")
    private String credentials;
    @Value("${keycloak.adminRoleUrl}")
    private String adminRoleUrl;
    @Value("${keycloak.admin.locale.realm}")
    private String realm;
    @Value("${keycloak.admin.locale.client-id}")
    private String adminClientId;
    @Value("${keycloak.admin.locale.username}")
    private String adminClientUsername;
    @Value("${keycloak.admin.locale.password}")
    private String adminClientPassword;
    @Value("${keycloak.keycloak_users}")
    private String keycloakUsers;
    @Value("${keycloak.intropection_url}")
    private String INTROSPECTION_URL;
    @Value("${keycloak.client-secret}")
    private String sttClientSecretBnde;
    @Value("${keycloak.client-id}")
    private String sttClientIdBnde;

    private  final RestTemplate restTemplate;
    private final AutorisationRepository autorisationRepository;
    private final KeycloakUserRequestRepository keycloakUserRequestRepository;
    private final JwtDecoder jwtDecoder;
    private final String realmBnde = "master";

    public List<Privillege> getUserPrivilegesFromToken(String token, String clientId) {
        List<String> roleCodes = extractRolesFromToken(token, clientId);

        if (roleCodes == null || roleCodes.isEmpty()) {
            System.out.println("Aucun rôle trouvé dans le token.");
            return Collections.emptyList();
        }

        List<Autorisation> autorisations = autorisationRepository.findByRoleCodeIn(roleCodes);

        return autorisations.stream()
                .map(Autorisation::getPrivillege)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }


    public String getAccessToken() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("client_id", sttClientId);
        form.add("client_secret", sttClientSecret);
        form.add("grant_type", "client_credentials");

        HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(form, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(
                sttUrl,
                entity,
                Map.class
        );

        if (response.getStatusCode().is2xxSuccessful()) {
            return (String) response.getBody().get("access_token");
        }

        throw new RuntimeException("Erreur récupération token: " + response.getStatusCode() + " -> " + response.getBody());
    }


/*    public String getAccessToken() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("client_id", sttClientId);
        form.add("client_secret", sttClientSecret);
        form.add("username", keycloakAdminUsername);
        form.add("password", keycloakAdminPassword);
        form.add("grant_type", sttGrantType);

        HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(form, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(
                sttUrl,
                entity,
                Map.class
        );

        if (response.getStatusCode() == HttpStatus.OK) {
            return (String) response.getBody().get("access_token");
        } else {
            throw new ClientNotFoundException("Erreur récupération token: " + response.getStatusCode());
        }
    }*/

    public Map<String, Object> getAllUsers(int page, int size) {

        String accessToken = getAccessToken();
        int first = page * size;

        String url = keycloakAdminUrl + "/admin/realms/" + keycloakRealm + "/users?first=" + first + "&max=" + size;

        log.info("getAllUsers ==> accessToken: {}", accessToken);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + accessToken);
        HttpEntity<String> entity = new HttpEntity<>(headers);

        ResponseEntity<List> response = restTemplate.exchange(url, HttpMethod.GET, entity, List.class);

        if (response.getStatusCode() != HttpStatus.OK || response.getBody() == null) {
            throw new ClientNotFoundException(
                    "Erreur lors de la récupération des utilisateurs : " + response.getStatusCode()
            );
        }

        List<Map<String, Object>> users = response.getBody();
        List<Map<String, Object>> simplifiedUsers = new ArrayList<>();

        for (Map<String, Object> user : users) {
            Map<String, Object> simplified = new HashMap<>();
            String userId = (String) user.get("id");
            simplified.put("id", userId);
            simplified.put("username", user.get("username"));
            simplified.put("email", user.get("email"));
            simplified.put("emailVerified", user.get("emailVerified"));

            String rolesUrl = keycloakAdminUrl + "/admin/realms/" + keycloakRealm
                    + "/users/" + userId + "/role-mappings/realm";

            try {
                ResponseEntity<List> rolesResponse =
                        restTemplate.exchange(rolesUrl, HttpMethod.GET, entity, List.class);

                List<String> roles = new ArrayList<>();
                if (rolesResponse.getStatusCode() == HttpStatus.OK && rolesResponse.getBody() != null) {
                    List<Map<String, Object>> roleList = rolesResponse.getBody();
                    for (Map<String, Object> role : roleList) {
                        roles.add((String) role.get("name"));
                    }
                }
                simplified.put("roles", roles);

            } catch (Exception e) {
                log.error("Erreur récupération roles pour userId {} : {}", userId, e.getMessage());
                simplified.put("roles", Collections.emptyList());
            }

            simplifiedUsers.add(simplified);
        }

        String countUrl = keycloakAdminUrl + "/admin/realms/" + keycloakRealm + "/users/count";
        ResponseEntity<Integer> countResponse = restTemplate.exchange(countUrl, HttpMethod.GET, entity, Integer.class);
        int totalItems = countResponse.getBody() != null ? countResponse.getBody() : simplifiedUsers.size();
        int totalPages = (int) Math.ceil((double) totalItems / size);

        Map<String, Object> result = new HashMap<>();
        result.put("totalItems", totalItems);
        result.put("totalPages", totalPages);
        result.put("pageSize", size);
        result.put("currentPage", page);
        result.put("users", simplifiedUsers);

        return result;
    }


    private List<String> extractRolesFromToken(String token, String clientId) {
        List<String> roles = new ArrayList<>();
        try {
            JsonNode realmAccessNode = extractParamsFromToken(token, "realm_access");
            if (realmAccessNode != null && realmAccessNode.has("roles")) {
                for (JsonNode role : realmAccessNode.get("roles")) {
                    if (role != null && !role.isNull()) {
                        String roleText = role.asText();
                        if (roleText != null && !roleText.trim().isEmpty()) {
                            roles.add(roleText);
                            System.out.println("Rôle (realm) extrait: " + roleText);
                        }
                    }
                }
            }

            JsonNode resourceAccessNode = extractParamsFromToken(token, "realm_access");
            if (resourceAccessNode != null && resourceAccessNode.has(clientId)) {
                JsonNode clientRolesNode = resourceAccessNode.get(clientId);
                if (clientRolesNode != null && clientRolesNode.has("roles")) {
                    for (JsonNode role : clientRolesNode.get("roles")) {
                        if (role != null && !role.isNull()) {
                            String roleText = role.asText();
                            if (roleText != null && !roleText.trim().isEmpty()) {
                                roles.add(roleText);
                                System.out.println("Rôle (client) extrait: " + roleText);
                            }
                        }
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("Erreur lors de l'extraction des rôles: " + e.getMessage());
            e.printStackTrace();
        }
        return roles;
    }

    public JsonNode extractParamsFromToken(String token, String name) {
        try {
            String[] chunks = token.split("\\.");
            Base64.Decoder decoder = Base64.getUrlDecoder();
            String payload = new String(decoder.decode(chunks[1]));

            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode jsonNode = objectMapper.readTree(payload);

            return jsonNode.has(name) ? jsonNode.get(name) : null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

    }

    public boolean validateToken(String token) {
        try {

            CloseableHttpClient httpClient = HttpClients.custom()
                    .setSSLContext(new SSLContextBuilder().loadTrustMaterial(null, (chain, authType) -> true).build())
                    .setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)
                    .build();

            HttpPost post = new HttpPost(INTROSPECTION_URL);

            String auth = sttClientIdBnde + ":" + sttClientSecretBnde;
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
            post.setHeader("Authorization", "Basic " + encodedAuth);
            post.setHeader("Content-Type", "application/x-www-form-urlencoded");

            post.setEntity(new StringEntity("token=" + token));

            try (CloseableHttpResponse response = httpClient.execute(post)) {
                String json = EntityUtils.toString(response.getEntity());
                log.info("JSON " + json);
                ObjectMapper mapper = new ObjectMapper();
                JsonNode node = mapper.readTree(json);

                return node.has("active") && node.get("active").asBoolean();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }


    public Set<String> extractRolesFromToken(String authHeader) {

        String token = authHeader.replace("Bearer ", "").trim();

        Jwt jwt = jwtDecoder.decode(token);

        Map<String, Object> realmAccess =
                jwt.getClaim("realm_access");

        if (realmAccess == null || !realmAccess.containsKey("roles")) {
            return Set.of();
        }

        Object rolesObj = realmAccess.get("roles");

        if (rolesObj instanceof Collection<?>) {
            return ((Collection<?>) rolesObj).stream()
                    .map(Object::toString)
                    .collect(Collectors.toSet());
        }

        return Set.of();
    }


    public boolean createUserFromKeycloak(KeycloakUserRequest request) {
        try {
            SSLContext sslContext = SSLContexts.custom()
                    .loadTrustMaterial((chain, authType) -> true)
                    .build();

            try (CloseableHttpClient httpClient = HttpClients.custom()
                    .setSSLContext(sslContext)
                    .build()) {

                String accessToken = getAdminFromToken();

                if (userExists(request.getUsername(), httpClient, accessToken)) {
                    throw new RuntimeException("Utilisateur déjà existant : " + request.getUsername());
                }

                String createUserUrl = keycloakAdminUrl + "/admin/realms/" + realmBnde + "/users";
                HttpPost createUserPost = new HttpPost(createUserUrl);
                createUserPost.setHeader("Content-Type", "application/json");
                createUserPost.setHeader("Authorization", "Bearer " + accessToken);
                String userJson = String.format("""
                        {
                          "enabled": true,
                          "username": "%s",
                          "credentials": [
                            {
                              "type": "password",
                              "value": "%s",
                              "temporary": false
                            }
                          ],
                          "realmRoles": ["%s"]
                        }
                        """, request.getUsername(), request.getPassword(), request.getRole());

                createUserPost.setEntity(new StringEntity(userJson, ContentType.APPLICATION_JSON));

                try (CloseableHttpResponse response = httpClient.execute(createUserPost)) {
                    int statusCode = response.getStatusLine().getStatusCode();
                    String respBody = EntityUtils.toString(response.getEntity());

                    if (statusCode == 201) {
                        System.out.println("✅ Utilisateur créé avec succès !");
                        keycloakUserRequestRepository.save(request);
                        return true;
                    } else {
                        throw new RuntimeException("Erreur Keycloak [" + statusCode + "]: " + respBody);
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Erreur création utilisateur Keycloak", e);
        }
    }


    private boolean userExists(String username, CloseableHttpClient httpClient, String token) throws Exception {
        String url = keycloakAdminUrl + "/admin/realms/" + realmBnde + "/users?username=" + username;

        HttpGet request = new HttpGet(url);
        request.setHeader("Authorization", "Bearer " + token);

        try (CloseableHttpResponse response = httpClient.execute(request)) {
            String body = EntityUtils.toString(response.getEntity());

            return response.getStatusLine().getStatusCode() == 200 && body.contains(username);
        }
    }

    public String getAdminFromToken() {
        try {
            SSLContext sslContext = org.apache.http.ssl.SSLContextBuilder.create()
                    .loadTrustMaterial((X509Certificate[] chain, String authType) -> true)
                    .build();

            try (CloseableHttpClient httpClient = HttpClients.custom()
                    .setSSLContext(sslContext)
                    .build()) {

                HttpPost post = new HttpPost(KEYCLOAK_TOKEN_URL);

                List<NameValuePair> params = new ArrayList<>();
                params.add(new BasicNameValuePair("grant_type", "client_credentials"));
                params.add(new BasicNameValuePair("client_id", sttClientIdBnde));
                params.add(new BasicNameValuePair("client_secret", sttClientSecretBnde));

                post.setEntity(new UrlEncodedFormEntity(params));
                post.setHeader("Content-Type", "application/x-www-form-urlencoded");

                try (CloseableHttpResponse response = httpClient.execute(post)) {
                    int status = response.getStatusLine().getStatusCode();
                    String json = EntityUtils.toString(response.getEntity());

                    if (status >= 200 && status < 300) {
                        JSONObject token = new JSONObject(json);
                        if (!token.has("access_token")) {
                            throw new RuntimeException("Access token manquant dans la réponse Keycloak: " + json);
                        }
                        return token.getString("access_token");
                    } else {
                        throw new RuntimeException("Erreur Keycloak [" + status + "]: " + json);
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la récupération du token admin Keycloak", e);
        }
    }


    public void createUserFromBo(User request) {

        String token = getAccessToken();

        if (request.getRole() != null && !request.getRole().isEmpty()) {
            ensureRoleExists(request.getRole(), token);
        }

        Map<String, Object> user = new HashMap<>();
        user.put("username", request.getUsername());
        user.put("email", request.getEmail());
        user.put("firstName", request.getFirstName());
        user.put("lastName", request.getLastName());
        user.put("enabled", true);

        Map<String, Object> credential = new HashMap<>();
        credential.put("type", "password");
        credential.put("value", request.getPassword());
        credential.put("temporary", false);

        user.put("credentials", List.of(credential));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(user, headers);

        ResponseEntity<Void> response = restTemplate.exchange(
                keycloakAdminUrl + "/admin/realms/" + realmBnde + "/users",
                HttpMethod.POST,
                entity,
                Void.class
        );

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Erreur création utilisateur");
        }

        String location = response.getHeaders().getFirst(HttpHeaders.LOCATION);
        String userId = location.substring(location.lastIndexOf("/") + 1);

        if (request.getRole() != null) {
            assignRoleToUser(userId, request.getRole(), token);
        }
    }

    private void ensureRoleExists(String roleName, String token) {
        try {
            getRoleIdByName(roleName, token);
            log.info("Rôle [{}] déjà existant", roleName);
        } catch (HttpClientErrorException.NotFound e) {
            log.info("Rôle [{}] inexistant → création", roleName);
            createRoleSafely(roleName, token);
        }
    }


    private void assignRoleToUser(String userId, String roleName, String token) {

        String roleId = getRoleIdByName(roleName, token);

        Map<String, Object> role = new HashMap<>();
        role.put("id", roleId);
        role.put("name", roleName);

        List<Map<String, Object>> roles = List.of(role);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        HttpEntity<List<Map<String, Object>>> entity = new HttpEntity<>(roles, headers);

        restTemplate.exchange(
                keycloakAdminUrl + "/admin/realms/" + realmBnde + "/users/" + userId + "/role-mappings/realm",
                HttpMethod.POST,
                entity,
                Void.class
        );
    }


    private String getRoleIdByName(String roleName, String token) {

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<Map> response = restTemplate.exchange(
                adminRoleUrl + "/" + roleName,
                HttpMethod.GET,
                entity,
                Map.class
        );

        return response.getBody().get("id").toString();
    }

    private void createRoleSafely(String roleName, String token) {

        Map<String, Object> role = Map.of("name", roleName);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(role, headers);

        try {
            restTemplate.exchange(
                    keycloakAdminUrl + "/admin/realms/" + realmBnde + "/roles",
                    HttpMethod.POST,
                    entity,
                    Void.class
            );
            log.info("Rôle [{}] créé avec succès", roleName);

        } catch (HttpClientErrorException.Conflict e) {
            log.info("Rôle [{}] déjà existant (409 ignoré)", roleName);
        }
    }


    public List<Map<String, Object>> getAllUsersFromKeycloak(int first, int max) {

        String token = getAccessToken();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        String url = keycloakAdminUrl + "/admin/realms/" + realmBnde +
                "/users?first=" + first + "&max=" + max;

        ResponseEntity<List> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                List.class
        );

        return response.getBody();
    }


    public List<KeycloakUserDto> getAllUsersFromKeycloakDto(int first, int max) {

        List<Map<String, Object>> users =
                getAllUsersFromKeycloak(first, max);

        log.info("USERS :" + users);
        return users.stream().map(u -> {
            KeycloakUserDto dto = new KeycloakUserDto();
            dto.setId((String) u.get("id"));
            dto.setUsername((String) u.get("username"));
            dto.setEmail((String) u.get("email"));
            dto.setEnabled((Boolean) u.get("enabled"));
            dto.setFirstName((String) u.get("firstName"));
            dto.setLastName((String) u.get("lastName"));
            return dto;
        }).toList();
    }



    private String getAdminAccessToken(String realm) {
        String tokenUrl = keycloakAdminUrl + "/realms/" + realm + "/protocol/openid-connect/token";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("grant_type", "password");
        params.add("client_id", "admin-cli"); // client admin existant
        params.add("username", keycloakAdminUsername);
        params.add("password", keycloakAdminPassword);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(tokenUrl, request, Map.class);

        if (response.getStatusCode() != HttpStatus.OK || response.getBody() == null) {
            throw new RuntimeException("Impossible d'obtenir le token admin Keycloak");
        }

        return (String) response.getBody().get("access_token");
    }
}


