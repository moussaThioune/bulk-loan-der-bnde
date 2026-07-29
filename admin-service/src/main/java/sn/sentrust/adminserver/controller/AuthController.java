package sn.sentrust.adminserver.controller;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jose.shaded.gson.JsonArray;
import com.nimbusds.jose.shaded.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.core5.http.config.Registry;
import org.apache.hc.core5.http.config.RegistryBuilder;
import org.apache.hc.core5.http.io.SocketConfig;
import org.apache.hc.core5.util.Timeout;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import sn.sentrust.adminserver.config.KeycloakTokenVerifierService;
import sn.sentrust.adminserver.dto.*;
import sn.sentrust.adminserver.entities.*;
import sn.sentrust.adminserver.repository.*;
import sn.sentrust.adminserver.service.*;
import sn.sentrust.adminserver.utils.KeycloakJwksService;
import java.time.Instant;
import java.util.*;
import java.util.List;
import javax.net.ssl.SSLContext;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.socket.ConnectionSocketFactory;
import org.apache.hc.client5.http.socket.PlainConnectionSocketFactory;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactory;
import org.apache.hc.core5.ssl.SSLContextBuilder;
import org.springframework.http.client.ClientHttpRequestFactory;
import java.security.cert.X509Certificate;
import java.util.HashMap;
import java.util.Map;



@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AuthController {

    @Value("${keycloak.admin.client-id}")
    private String clientIdAdmin;
    @Value("${keycloak.admin.client-secret}")
    private String clientSecretAdmin;
    @Value("${keycloak.admin.client-id}")
    private String clientId;
    @Value("${keycloak.base-url}")
    private String keycloakBaseUrl;
    @Value("${keycloak.token-uri}")
    private String keycloaTokenUri;
    @Value("${keycloak.client-secret}")
    private String clientSecret;
    @Value("${keycloak.admin.grant_type}")
    private String grantType;
    @Value("${keycloak.client-id}")
    private String sttClientId;
    @Value("${keycloak.client-secret}")
    private String sttClientSecret;
    @Value("${keycloak.grant-type}")
    private String sttGrantType;
    @Value("${keycloak.admin.username}")
    private String keycloakAdminUsername;
    @Value("${keycloak.admin.url}")
    private String keycloakAdminUrl;
    @Value("${keycloak.admin.password}")
    private String keycloakAdminPassword;
    @Value("${keycloak.client-secret}")
    private String sttClientSecretBnde;
    @Value("${keycloak.client-id}")
    private String sttClientIdBnde;
    private final String realmBnde = "master";
    private final String KEYCLOAK_TOKEN_URL = keycloakAdminUrl +
            "/auth/realms/master/protocol/openid-connect/token";
    private final KeycloakAdminService keycloakAdminService;
    private final AutorisationRepository autorisationRepository;
    private final PrivillegeRepository privillegeRepository;
    private final Adminservice adminservice;
    private final KeycloakUserRequestRepository keycloakUserRequestRepository;
    private final KeycloakJwksService keycloakJwksService;
    private final KeycloakTokenVerifierService keycloakTokenVerifierService;
    private final AuthTokenService authTokenService;
    private final UserRequestRepository userRequestRepository;

    private final PrivillegeService privilegeService;


    @GetMapping("/roles")
    public ResponseEntity<Map<String, Object>> getRoles(
            @RequestHeader("Authorization") String authHeader
    ) {
        Set<String> roles = keycloakAdminService.extractRolesFromToken(authHeader);

        Map<String, Object> response = new HashMap<>();
        response.put("listeRoles", roles);

        return ResponseEntity.ok(response);
    }


    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginDTO loginDTO) {
        try {
            final String KEYCLOAK_TOKEN_URL = "https://keycloak-prod.bnde.sn:8443/auth/realms/master/protocol/openid-connect/token";

            SSLContext sslContext = SSLContextBuilder.create()
                    .loadTrustMaterial(null, (X509Certificate[] chain, String authType) -> true)
                    .build();

            Registry<ConnectionSocketFactory> socketRegistry = RegistryBuilder.<ConnectionSocketFactory>create()
                    .register("https", new SSLConnectionSocketFactory(sslContext))
                    .register("http", new PlainConnectionSocketFactory())
                    .build();

            PoolingHttpClientConnectionManager connectionManager = new PoolingHttpClientConnectionManager(socketRegistry);
            connectionManager.setDefaultSocketConfig(SocketConfig.custom()
                    .setSoTimeout(Timeout.ofSeconds(30))
                    .build());

            HttpClient httpClient = HttpClientBuilder.create()
                    .setConnectionManager(connectionManager)
                    .setConnectionManagerShared(true)
                    .build();

            ClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory(httpClient);
            RestTemplate restTemplate = new RestTemplate(requestFactory);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();

            body.add("grant_type", "password");
            body.add("client_id", "stt_client");
            body.add("client_secret", "7ouNIqa0RlvdU6xRMUmCgbVR2hxEa3MC");
            body.add("username", loginDTO.getUsername());
            body.add("password", loginDTO.getPassword());

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(KEYCLOAK_TOKEN_URL, request, String.class);

            if (!response.getStatusCode().is2xxSuccessful()) {
                return ResponseEntity.status(response.getStatusCode())
                        .body("Erreur Keycloak: " + response.getBody());
            }

            ObjectMapper mapper = new ObjectMapper();
            JsonNode jsonNode = mapper.readTree(response.getBody());

            String accessToken = jsonNode.path("access_token").asText();
            String refreshToken = jsonNode.path("refresh_token").asText();
            long expiresInSeconds = jsonNode.path("expires_in").asLong(0);
            expiresInSeconds = 15 * 60;
            Instant expirationDate = Instant.now().plusSeconds(expiresInSeconds);

            if (!keycloakTokenVerifierService.verifyToken(accessToken)) {
                Map<String, Object> refreshed = keycloakTokenVerifierService.refreshToken(restTemplate, refreshToken);
                if (refreshed != null) {
                    return ResponseEntity.ok(refreshed);
                } else {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body("Token expiré et impossible à rafraîchir.");
                }
            }
            Map<String, Object> result = new HashMap<>();
            result.put("access_token", accessToken);
            result.put("refresh_token", refreshToken);
            result.put("expires_at", expirationDate.toString());

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur lors de l'authentification : " + e.getMessage());
        }
    }

    @GetMapping("/validate-token")
    public ResponseEntity<String> tokenValidate(@RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Missing or malformed Authorization header");
        }

        String token = authHeader.substring(7);

        HashMap<String, Object> result = new HashMap<>();
        result.put("access_token", token);
        boolean isValid = keycloakAdminService.validateToken(token);
        if (isValid) {
            return ResponseEntity.ok("Token is valid" + result);
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token is invalid or expired");
        }
    }


    @PostMapping("/refresh-token")
    public Map<String, Object> refreshToken(@RequestBody Map<String, String> requestMap) {
        String refreshToken = requestMap.get("refresh_token");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        String body = "grant_type=refresh_token"
                + "&client_id=" + sttClientId
                + "&client_secret=" + sttClientSecret
                + "&refresh_token=" + refreshToken;

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        RestTemplate restTemplate = new RestTemplate();

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    keycloakBaseUrl + keycloaTokenUri,
                    HttpMethod.POST,
                    request,
                    String.class
            );

            ObjectMapper mapper = new ObjectMapper();
            JsonNode jsonNode = mapper.readTree(response.getBody());

            String newAccessToken = jsonNode.get("access_token").asText();
            String newRefreshToken = jsonNode.has("refresh_token") ? jsonNode.get("refresh_token").asText() : refreshToken;
            long expiresInSeconds = jsonNode.has("expires_in") ? jsonNode.get("expires_in").asLong() : 0;

            Instant expirationDate = Instant.now().plusSeconds(expiresInSeconds);

            Map<String, Object> result = new HashMap<>();
            result.put("access_token", newAccessToken);
            result.put("refresh_token", newRefreshToken);
            result.put("expires_at", expirationDate.toString());

            return ResponseEntity.ok(result).getBody();

        } catch (Exception e) {
            return (Map<String, Object>) ResponseEntity.status(500).body("Erreur lors du renouvellement du token : " + e.getMessage());
        }
    }


    @GetMapping("/get-menu")
    public ResponseEntity<List<MenuDto>> getMenu(
            @RequestHeader("Authorization") String token) {

        List<Privillege> privileges =
                keycloakAdminService.getUserPrivilegesFromToken(token, sttClientId);

        if (privileges.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        List<MenuDto> menu = privilegeService.buildMenuTree(privileges);

        return ResponseEntity.ok(menu);
    }


    @GetMapping("/get-privillege-child/{privilegeId}")
    public ResponseEntity<?> getPrivillegeChild(@RequestHeader("Authorization") String token, @PathVariable String privilegeId) {

        try {
            Optional<Privillege> privillege = privillegeRepository.findById(privilegeId);
            if (!privillege.isPresent()) {
                throw new RuntimeException("Le privilege " + privilegeId + " n'existe pas");
            }

            JsonNode jsonNode = keycloakAdminService.extractParamsFromToken(token, "resource_access").get(sttClientId).get("roles");
            List<String> roles = new ArrayList<>();
            for (JsonNode role : jsonNode) {
                roles.add(role.asText());
            }

            if (roles.isEmpty()) {
                throw new RuntimeException("L'utilisateur connecté n'a pas de rôle");
            }

            List<Privillege> privillegeList = privillegeRepository.findAllByParentPrivillege(privillege.get());
            List<Autorisation> autorisationList = autorisationRepository.findAllByPrivillegeInAndRoleCodeIn(privillegeList, roles);
            List<Privillege> privillegesAutorisees = new ArrayList<>();
            autorisationList.forEach(autorisation -> {
                if (!privillegesAutorisees.contains(autorisation.getPrivillege())) {
                    privillegesAutorisees.add(autorisation.getPrivillege());
                }
            });

            privillegesAutorisees.sort(new Comparator<Privillege>() {
                @Override
                public int compare(Privillege p1, Privillege p2) {
                    return p1.getOrdre() - p2.getOrdre();
                }
            });


            return ResponseEntity.status(HttpStatus.OK).body(privillegesAutorisees);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Erreur lors de la récupération des privillèges: " + e.getMessage());
        }
    }

    @PostMapping("/create-user-from-bo")
    public ResponseEntity<?> createUser(@RequestBody KeycloakUserRequest request) {
        try {
            boolean created = keycloakAdminService.createUserFromKeycloak(request);

            if (created) {
                return ResponseEntity.ok(Map.of(
                        "status", "SUCCESS",
                        "message", "Utilisateur créé avec succès"
                ));
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of(
                                "status", "ERROR",
                                "message", "Impossible de créer l'utilisateur sur Keycloak"
                        ));
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("Erreur création utilisateur Keycloak", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("status", "ERROR", "message", e.getMessage()));
        }
    }


    @PostMapping("/verify")
    public ResponseEntity<?> verify(@RequestBody String token) {
        boolean isValid = keycloakTokenVerifierService.verifyToken(token);
        return ResponseEntity.ok(Map.of("valid", isValid));
    }


    @PostMapping("/create-user")
    public ResponseEntity<?> createUserFromBo(@RequestBody User request) {
        try {

            keycloakAdminService.createUserFromBo(request);
            request.setCreationDate(request.getCreationDate());
            User saved = userRequestRepository.save(request);

            return ResponseEntity.ok(Map.of(
                    "status", "SUCCESS",
                    "responseCode", 200,
                    "message", "User créé avec succès dans Keycloak et sauvegardé en DB",
                    "user", saved
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "status", "ERROR",
                    "responseCode", 500,
                    "message", e.getMessage()
            ));
        }
    }

    @GetMapping("/keycloak-users")
    public ResponseEntity<?> getAllUsersFromKeycloak(
            @RequestParam(defaultValue = "0") int first,
            @RequestParam(defaultValue = "20") int max) {

        HashMap<String, Object> response = new HashMap<>();

        List<KeycloakUserDto> users =
        keycloakAdminService.getAllUsersFromKeycloakDto(first, max);

        response.put("status", "SUCCESS");
        response.put("responseCode", 200);
        response.put("users", users);
        return ResponseEntity.ok(response);
    }




}




