
package com.galsendevs.fichetransmissionservice.controller;
import com.galsendevs.fichetransmissionservice.dto.UploadResponseDto;
import com.galsendevs.fichetransmissionservice.entite.Document;
import com.galsendevs.fichetransmissionservice.entite.parametrage.DocumentType;
import com.galsendevs.fichetransmissionservice.exception.ApiException;
import com.galsendevs.fichetransmissionservice.repository.DocumentRepository;
import com.galsendevs.fichetransmissionservice.repository.parametrage.DocumentTypeRepository;
import com.galsendevs.fichetransmissionservice.services.OpenKmService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/documents")
@Slf4j
public class OpenKmController {
    private final OpenKmService openKmService;
    private final DocumentTypeRepository documentTypeRepository;
    private final DocumentRepository documentRepository;

    public OpenKmController(OpenKmService openKmService, DocumentTypeRepository documentTypeRepository, DocumentRepository documentRepository) {
        this.openKmService = openKmService;
        this.documentTypeRepository = documentTypeRepository;
        this.documentRepository = documentRepository;
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UploadResponseDto uploadFile(
            @RequestPart(value = "file") MultipartFile file,
            @RequestParam("customerCode") String customerCode,
            @RequestParam("documentTypeId") String documentTypeId,
            @RequestParam("entityType") String entityType,
            @RequestParam("entityId") String entityId) {

        Optional<DocumentType> documentType = documentTypeRepository.findById(documentTypeId);
        if(documentType.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Document type not found", "400");
        }

        Document saved = openKmService.uploadFile(file, customerCode, documentType.get(), entityType, entityId);

        if (file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Veuillez renseigner un fichier", "400");
        }

        log.info("Demande d'upload : fichier='{}', entityId='{}'", file.getOriginalFilename(), entityId);

        UploadResponseDto uploadResponseDto = new UploadResponseDto();
        uploadResponseDto.setDocumentId(saved.getId());
        uploadResponseDto.setOpenkmUuid(saved.getOpenkmUuid());
        uploadResponseDto.setFileName(saved.getFileName());
        return uploadResponseDto;
    }

    @GetMapping("/reference/{reference}")
    public ResponseEntity<List<Document>> getByReference(@PathVariable String reference) {
        return ResponseEntity.ok(openKmService.getFilesByReference(reference));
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

    @GetMapping("/show/{id}")
    public ResponseEntity<byte[]> getDocument(@PathVariable String id) {

        Optional<Document> document = documentRepository.findById(id);
        if (document.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Document not found", "404");
        }

        byte[] file = openKmService.getFileFromOpenKM(document.get().getOpenkmUuid());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename="+document.get().getFileName())
                .body(file);
    }

}

