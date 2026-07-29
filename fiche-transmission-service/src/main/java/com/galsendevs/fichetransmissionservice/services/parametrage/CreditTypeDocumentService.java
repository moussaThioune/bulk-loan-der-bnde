package com.galsendevs.fichetransmissionservice.services.parametrage;

import com.galsendevs.fichetransmissionservice.dto.parametrage.CreditTypeDocumentCreateRequest;
import com.galsendevs.fichetransmissionservice.dto.parametrage.CreditTypeDocumentResponse;
import com.galsendevs.fichetransmissionservice.entite.parametrage.CreditType;
import com.galsendevs.fichetransmissionservice.entite.parametrage.CreditTypeDocument;
import com.galsendevs.fichetransmissionservice.entite.parametrage.DocumentType;
import com.galsendevs.fichetransmissionservice.exception.ApiException;
import com.galsendevs.fichetransmissionservice.repository.parametrage.CreditTypeDocumentRepository;
import com.galsendevs.fichetransmissionservice.repository.parametrage.CreditTypeRepository;
import com.galsendevs.fichetransmissionservice.repository.parametrage.DocumentTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CreditTypeDocumentService {

    private final CreditTypeRepository creditTypeRepo;
    private final DocumentTypeRepository documentTypeRepo;
    private final CreditTypeDocumentRepository repo;

    @Transactional
    public CreditTypeDocumentResponse add(CreditTypeDocumentCreateRequest req) {
        if (repo.existsByCreditType_IdAndDocumentType_Id(req.getCreditTypeId(), req.getDocumentTypeId())) {
            throw new ApiException(HttpStatus.CONFLICT, "Mapping already exists for creditTypeId/documentTypeId", "409");
        }
        CreditType ct = creditTypeRepo.findById(req.getCreditTypeId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "CreditType not found", "404"));
        DocumentType dt = documentTypeRepo.findById(req.getDocumentTypeId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Document type not found", "404"));

        CreditTypeDocument m = CreditTypeDocument.builder()
                .creditType(ct)
                .documentType(dt)
                .required(req.getRequired() == null ? Boolean.TRUE : req.getRequired())
                .build();

        repo.save(m);
        return toResponse(m);
    }

    @Transactional(readOnly = true)
    public List<CreditTypeDocumentResponse> listByCreditType(String creditTypeId) {
        return repo.findByCreditType_Id(creditTypeId).stream().map(this::toResponse).toList();
    }

    @Transactional
    public void remove(String creditTypeId, String documentTypeId) {
        repo.deleteByCreditType_IdAndDocumentType_Id(creditTypeId, documentTypeId);
    }

    private CreditTypeDocumentResponse toResponse(CreditTypeDocument m) {
        CreditTypeDocumentResponse r = new CreditTypeDocumentResponse();
        r.setId(m.getId());
        r.setCreditTypeId(m.getCreditType().getId());
        r.setCreditTypeCode(m.getCreditType().getCode());
        r.setCreditTypeLibelle(m.getCreditType().getLibelle());
        r.setDocumentTypeId(m.getDocumentType().getId());
        r.setDocumentTypeCode(m.getDocumentType().getCode());
        r.setDocumentTypeLibelle(m.getDocumentType().getLibelle());
        r.setRequired(m.getRequired());
        return r;
    }
}
