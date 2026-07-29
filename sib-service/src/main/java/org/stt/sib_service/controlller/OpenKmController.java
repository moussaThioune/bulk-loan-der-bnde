package org.stt.sib_service.controlller;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.stt.sib_service.entities.Document;
import org.stt.sib_service.service.OpenKmService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
@Slf4j
public class OpenKmController {
    @Value("${openkm.base-url}")
    private String baseUrl;

    private final OpenKmService openKmService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<HashMap<String, Object>> uploadFile(
            @RequestPart("file") MultipartFile file,
            @RequestParam("reference") String reference) {

        HashMap<String, Object> response = new HashMap<>();

        if (file.isEmpty()) {
            response.put("message", "Le fichier est vide");
            return ResponseEntity.badRequest().body(response);
        }

        log.info("Demande d'upload : fichier='{}', reference='{}'",
                file.getOriginalFilename(), reference);

        try {
            Document saved = openKmService.uploadFile(file, reference);

            response.put("message", "Fichier uploadé avec succès dans OpenKM");
            response.put("id", saved.getId());
            response.put("reference", saved.getReference());
            response.put("openkmUuid", saved.getOpenkmUuid());
            response.put("fileName", saved.getFileName());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Erreur upload '{}': {}", file.getOriginalFilename(), e.getMessage(), e);
            response.put("message", "Échec de l'upload : " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }


    @GetMapping("/reference/{reference}")
    public ResponseEntity<HashMap<String, Object>> getByReference(
            @PathVariable String reference) {

        HashMap<String, Object> response = new HashMap<>();

        log.info("Recherche documents pour reference='{}'", reference);

        try {
            List<Document> documents = openKmService.getFilesByReference(reference);

            if (documents.isEmpty()) {
                response.put("message", "Aucun document trouvé pour la référence : " + reference);
                response.put("documents", documents);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            response.put("message", documents.size() + " document(s) trouvé(s)");
            response.put("reference", reference);
            response.put("count", documents.size());
            response.put("documents", documents);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            log.error("Erreur récupération documents reference='{}': {}", reference, e.getMessage(), e);
            response.put("message", "Erreur serveur : " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }


    @GetMapping("/uuid/{uuid}")
    public ResponseEntity<HashMap<String, Object>> getByUuid(
            @PathVariable String uuid) {

        HashMap<String, Object> response = new HashMap<>();

        log.info("Recherche document uuid='{}'", uuid);

        try {
            Document document = openKmService.getFilesByUuid(uuid);

            if (document == null) {
                response.put("message", "Aucun document trouvé pour l'UUID : " + uuid);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            response.put("message", "Document trouvé");
            response.put("document", document);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            log.error("Erreur récupération document uuid='{}': {}", uuid, e.getMessage(), e);
            response.put("message", "Erreur serveur : " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/download/{uuid}")
    public ResponseEntity<byte[]> download(@PathVariable String uuid) {
        Document doc = openKmService.getFilesByUuid(uuid);
        byte[] content = openKmService.getFileByUuid(uuid);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + doc.getFileName() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(content);

    }



    @GetMapping("/download-by-url/{uuid}")
    public ResponseEntity<Map<String, String>> downloadByUrl(@PathVariable String uuid) {
        Document doc = openKmService.getFilesByUuid(uuid);
        if (doc == null) {
            return ResponseEntity.notFound().build();
        }

        String downloadUrl = baseUrl + "/services/rest/document/getContent?docId=" + doc.getOpenkmUuid();

        return ResponseEntity.ok(Map.of(
                "fileName", doc.getFileName(),
                "url", downloadUrl
        ));
    }

}


