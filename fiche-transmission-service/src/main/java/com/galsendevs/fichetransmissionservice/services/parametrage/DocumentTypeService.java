package com.galsendevs.fichetransmissionservice.services.parametrage;

import com.galsendevs.fichetransmissionservice.dto.parametrage.DocumentTypeCreateRequest;
import com.galsendevs.fichetransmissionservice.dto.parametrage.DocumentTypeResponse;
import com.galsendevs.fichetransmissionservice.dto.parametrage.DocumentTypeUpdateRequest;
import com.galsendevs.fichetransmissionservice.entite.parametrage.DocumentType;
import com.galsendevs.fichetransmissionservice.enums.EntiteType;
import com.galsendevs.fichetransmissionservice.exception.ApiException;
import com.galsendevs.fichetransmissionservice.repository.parametrage.DocumentTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DocumentTypeService {

    private final DocumentTypeRepository repo;

    @Transactional
    public DocumentTypeResponse create(DocumentTypeCreateRequest req) {
        if (repo.existsByCode(req.getCode())) {
            throw new ApiException(HttpStatus.CONFLICT, "DocumentType code already exists: " + req.getCode(), "409");
        }
        DocumentType d = DocumentType.builder()
                .code(req.getCode())
                .libelle(req.getLibelle())
                .entite(req.getEntite())
                .extension(req.getExtension())
                .build();
        repo.save(d);
        return toResponse(d);
    }

    @Transactional(readOnly = true)
    public DocumentTypeResponse get(String id) {
        return toResponse(repo.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Document type not found", "404")));
    }

    @Transactional
    public DocumentTypeResponse update(String id, DocumentTypeUpdateRequest req) {
        DocumentType d = repo.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Document type not found", "404"));
        d.setLibelle(req.getLibelle());
        d.setEntite(req.getEntite());
        d.setExtension(req.getExtension());
        return toResponse(d);
    }

    @Transactional
    public void delete(String id) {
        if (!repo.existsById(id)) throw new ApiException(HttpStatus.NOT_FOUND, "Document type not found", "404");
        repo.deleteById(id);
    }

    private DocumentTypeResponse toResponse(DocumentType d) {
        DocumentTypeResponse r = new DocumentTypeResponse();
        r.setId(d.getId());
        r.setCode(d.getCode());
        r.setLibelle(d.getLibelle());
        r.setEntite(d.getEntite());
        r.setExtension(d.getExtension());
        return r;
    }

    @Transactional(readOnly = true)
    public Page<DocumentTypeResponse> search(String q, String code, EntiteType entite, String extension, Pageable pageable) {
        return repo.search(blankToNull(q), blankToNull(code), entite, blankToNull(extension), pageable)
                .map(this::toResponse);
    }

    private String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}

