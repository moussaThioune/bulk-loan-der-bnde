
package com.galsendevs.fichetransmissionservice.services;
import com.galsendevs.fichetransmissionservice.dto.transmissionFile.EntityType;
import com.galsendevs.fichetransmissionservice.entite.Document;
import com.galsendevs.fichetransmissionservice.entite.loan.TransmissionFile;
import com.galsendevs.fichetransmissionservice.entite.parametrage.DocumentType;
import com.galsendevs.fichetransmissionservice.exception.ApiException;
import com.galsendevs.fichetransmissionservice.repository.DocumentRepository;
import com.galsendevs.fichetransmissionservice.repository.TransmissionFileRepository;
import com.galsendevs.fichetransmissionservice.repository.parametrage.DocumentTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class OpenKmService {

    private final RestTemplate restTemplate;
    private final DocumentTypeRepository documentTypeRepository;
    private final DocumentRepository documentRepository;
    private final TransmissionFileRepository transmissionFileRepository;

    @Value("${openkm.base-url}")
    private String baseUrl;

    @Value("${openkm.username}")
    private String username;

    @Value("${openkm.password}")
    private String password;

    @Value("${openkm.upload-path:/okm:root/}")
    private String uploadPath;

    @Value("${openkm.project-name:bulkloan}")
    private String projectName;


    public Document uploadFile(MultipartFile file, String customerCode, DocumentType documentType, String entityType, String entityId){
        validateFile(file);

        initOpenKmSession();

        String projectFolderPath   = uploadPath + projectName;
        String referenceFolderPath = projectFolderPath + "/" + customerCode;

        ensureFolderHierarchy(referenceFolderPath);

        String uuid = uploadToOpenKm(file, referenceFolderPath);

        //Supprimer et remplacer le fichier si ça existe
        documentRepository.deleteByDocumentTypeAndEntityId(documentType, entityId);
        Document documentClient = Document.builder()
                .documentType(documentType)
                .entityType(EntityType.valueOf(entityType))
                .entityId(entityId)
                .openkmUuid(uuid)
                .customerCode(customerCode)
                .fileName(file.getOriginalFilename())
                .build();
        return documentRepository.save(documentClient);
    }


    private void initOpenKmSession() {
        String url = baseUrl + "/services/rest/auth/login";

        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth(username, password);
        headers.setAccept(List.of(MediaType.ALL));

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.GET, new HttpEntity<>(headers), String.class);
            log.info("Session OpenKM initialisée (status={})", response.getStatusCode());
        } catch (HttpStatusCodeException ex) {
            if (ex.getStatusCode().value() == 204) {
                log.info("Session OpenKM initialisée (204 No Content — normal)");
            } else {
                log.warn("initOpenKmSession: {} — on continue quand même", ex.getStatusCode());
            }
        } catch (Exception ex) {
            log.warn("initOpenKmSession échoué: {} — on continue quand même", ex.getMessage());
        }
    }


    /**
     * Décompose le chemin complet et crée chaque segment un par un.
     * Ex: /okm:root/bulkloan/test
     *  → crée /okm:root/bulkloan  (si absent)
     *  → crée /okm:root/bulkloan/test  (si absent)
     *
     * /okm:root lui-même est le dossier racine, il existe toujours → on le skip.
     */
    private void ensureFolderHierarchy(String fullPath) {
        List<String> segments = buildSegments(fullPath);
        for (String segment : segments) {
            createFolderIfAbsent(segment);
        }
    }

    /**
     * Construit la liste ordonnée des chemins à créer, du plus court au plus long.
     * Ex: /okm:root/bulkloan/test
     *  → ["/okm:root/bulkloan", "/okm:root/bulkloan/test"]
     * On exclut /okm:root qui est la racine et existe toujours.
     */
    private List<String> buildSegments(String fullPath) {
        List<String> segments = new ArrayList<>();
        String[] parts = fullPath.split("/");
        StringBuilder current = new StringBuilder();

        for (String part : parts) {
            if (part.isEmpty()) continue;
            current.append("/").append(part);
            String path = current.toString();
            // Sauter la racine /okm:root — elle existe toujours
            if (path.equals("/okm:root")) continue;
            segments.add(path);
        }
        return segments;
    }

    /**
     * Crée un dossier s'il n'existe pas déjà.
     * Utilise POST /services/rest/folder/create avec body JSON {"path": "..."}
     */
    private void createFolderIfAbsent(String folderPath) {
        if (folderExists(folderPath)) {
            log.info("Dossier '{}' déjà présent, skip.", folderPath);
            return;
        }

        String url = baseUrl + "/services/rest/folder/create";

        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth(username, password);
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));

        String jsonBody = "{\"path\":\"" + folderPath + "\"}";

        log.info("Création dossier : {}", folderPath);

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.POST,
                    new HttpEntity<>(jsonBody, headers),
                    String.class);

            log.info("✅ Dossier '{}' créé (status={})", folderPath, response.getStatusCode());

        } catch (HttpStatusCodeException ex) {
            String body = ex.getResponseBodyAsString();
            if (ex.getStatusCode().value() == 409
                    || body.contains("ItemExistsException")
                    || body.contains("already exists")) {
                log.info("Dossier '{}' déjà existant, on continue.", folderPath);
            } else {
                log.error("Erreur création dossier '{}' : {} - {}",
                        folderPath, ex.getStatusCode(), body);
                throw new RuntimeException(
                        "Impossible de créer le dossier '" + folderPath + "': "
                                + ex.getStatusCode() + " - " + body);
            }
        }
    }

    private boolean folderExists(String folderPath) {
        String url = baseUrl + "/services/rest/folder/isValid?fldPath=" + encode(folderPath);

        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth(username, password);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.GET, new HttpEntity<>(headers), String.class);

            boolean exists = "true".equalsIgnoreCase(
                    response.getBody() != null ? response.getBody().trim() : "false");
            log.info("Dossier '{}' existe: {}", folderPath, exists);
            return exists;

        } catch (HttpStatusCodeException ex) {
            log.info("folderExists '{}' → {} — on suppose absent", folderPath, ex.getStatusCode());
            return false;
        }
    }

    @SneakyThrows
    private String uploadToOpenKm(MultipartFile file, String referenceFolderPath) {

        String uploadUrl = baseUrl + "/services/rest/document/createSimple";
        String docPath   = referenceFolderPath + "/" + file.getOriginalFilename();

        log.info("Upload fichier vers OpenKM : {}", docPath);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        headers.setBasicAuth(username, password);


        ByteArrayResource fileResource = new ByteArrayResource(file.getBytes()) {
            @Override
            public String getFilename() {
                return file.getOriginalFilename();
            }
        };

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("docPath", docPath);
        body.add("content", fileResource);

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(uploadUrl, requestEntity, Map.class);

            log.info("Réponse OpenKM upload : status={}, body={}",
                    response.getStatusCode(), response.getBody());

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new RuntimeException("Échec upload OpenKM : " + response.getStatusCode());
            }

            return extractUuid(response.getBody());

        } catch (HttpStatusCodeException ex) {
            log.error("Erreur OpenKM : {} - {}", ex.getStatusCode(), ex.getResponseBodyAsString());
            throw new RuntimeException("OpenKM a rejeté la requête: " + ex.getStatusCode());
        }
    }


    private String extractUuid(Map<String, Object> responseBody) {
        if (responseBody.containsKey("uuid")) {
            return (String) responseBody.get("uuid");
        }
        if (responseBody.containsKey("document")) {
            Map<String, Object> doc = (Map<String, Object>) responseBody.get("document");
            if (doc.containsKey("uuid")) {
                return (String) doc.get("uuid");
            }
        }
        throw new RuntimeException("UUID introuvable dans la réponse OpenKM : " + responseBody);
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Le fichier est vide");
        }
        if (file.getOriginalFilename() == null || file.getOriginalFilename().isBlank()) {
            throw new IllegalArgumentException("Nom de fichier invalide");
        }
        long maxSize = 10 * 1024 * 1024;
        if (file.getSize() > maxSize) {
            throw new IllegalArgumentException("Fichier trop volumineux (max 10MB)");
        }
    }

    private String encode(String path) {
        try {
            return java.net.URLEncoder.encode(path, "UTF-8");
        } catch (Exception e) {
            return path;
        }
    }

    public List<Document> getFilesByReference(String reference) {
        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException("La référence est obligatoire");
        }

        Optional<TransmissionFile> transmissionFileOptional = transmissionFileRepository.findById(reference);
        TransmissionFile transmissionFile = transmissionFileOptional.orElseGet(() -> transmissionFileRepository.findByPartenerReference(reference));
        if (transmissionFile == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Aucune fiche de transmission trouvé avec la référence : " + reference);
        }

        return documentRepository.findAllByEntityId(transmissionFile.getId());
    }

    public Document getFilesByUuid(String uuid) {
        if (uuid == null || uuid.isBlank()) {
            throw new IllegalArgumentException("Le numéro client est obligatoire");
        }
        return documentRepository.findByOpenkmUuid(uuid);
    }


    public byte[] getFileFromOpenKM(String uuid) {

        String url = baseUrl+"/services/rest/document/getContent?docId=" + uuid;

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth(username, password);

        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<byte[]> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                request,
                byte[].class
        );

        return response.getBody();
    }
}


