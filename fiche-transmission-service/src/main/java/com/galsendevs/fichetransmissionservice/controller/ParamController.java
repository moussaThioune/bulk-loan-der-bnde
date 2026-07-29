package com.galsendevs.fichetransmissionservice.controller;

import com.galsendevs.fichetransmissionservice.dto.parametrage.*;
import com.galsendevs.fichetransmissionservice.enums.EntiteType;
import com.galsendevs.fichetransmissionservice.services.parametrage.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/param")
@RequiredArgsConstructor
public class ParamController {

    private final PartnerService partnerService;
    private final DocumentTypeService documentTypeService;
    private final CreditTypeService creditTypeService;
    private final CreditTypeDocumentService creditTypeDocumentService;
    private final ParametreGeneralService parametreGeneralService;

    @PostMapping("/partners")
    @ResponseStatus(HttpStatus.CREATED)
    public PartnerResponse createPartner(@Valid @RequestBody PartnerCreateRequest req) {
        return partnerService.create(req);
    }

    @GetMapping("/partners/{id}")
    public PartnerResponse getPartner(@PathVariable String id) {
        return partnerService.get(id);
    }

    @PutMapping("/partners/{id}")
    public PartnerResponse updatePartner(@PathVariable String id, @Valid @RequestBody PartnerUpdateRequest req) {
        return partnerService.update(id, req);
    }

    @DeleteMapping("/partners/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePartner(@PathVariable String id) {
        partnerService.delete(id);
    }

    @GetMapping("/partners")
    public Page<PartnerResponse> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String baseUrl,
            Pageable pageable
    ) {
        return partnerService.search(q, code, baseUrl, pageable);
    }

    @PostMapping("/document-types")
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentTypeResponse createDocType(@Valid @RequestBody DocumentTypeCreateRequest req) {
        return documentTypeService.create(req);
    }

    @GetMapping("/document-types/{id}")
    public DocumentTypeResponse getDocType(@PathVariable String id) {
        return documentTypeService.get(id);
    }

    @PutMapping("/document-types/{id}")
    public DocumentTypeResponse updateDocType(@PathVariable String id, @Valid @RequestBody DocumentTypeUpdateRequest req) {
        return documentTypeService.update(id, req);
    }

    @DeleteMapping("/document-types/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDocType(@PathVariable String id) {
        documentTypeService.delete(id);
    }

    @GetMapping("/document-types")
    public Page<DocumentTypeResponse> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) EntiteType entite,     // PP | PM | TCR
            @RequestParam(required = false) String extension,      // pdf | jpg ...
            Pageable pageable
    ) {
        return documentTypeService.search(q, code, entite, extension, pageable);
    }

    @PostMapping("/credit-types")
    @ResponseStatus(HttpStatus.CREATED)
    public CreditTypeResponse createCreditType(@Valid @RequestBody CreditTypeCreateRequest req) {
        return creditTypeService.create(req);
    }

    @GetMapping("/credit-types/{id}")
    public CreditTypeResponse getCreditType(@PathVariable String id) {
        return creditTypeService.get(id);
    }

    @PutMapping("/credit-types/{id}")
    public CreditTypeResponse updateCreditType(@PathVariable String id, @Valid @RequestBody CreditTypeUpdateRequest req) {
        return creditTypeService.update(id, req);
    }

    @DeleteMapping("/credit-types/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCreditType(@PathVariable String  id) {
        creditTypeService.delete(id);
    }

    @GetMapping("/credit-types")
    public Page<CreditTypeResponse> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String code,
            Pageable pageable
    ) {
        return creditTypeService.search(q, code, pageable);
    }

    @PostMapping("/credit-documents")
    @ResponseStatus(HttpStatus.CREATED)
    public CreditTypeDocumentResponse addCreditDocument(@Valid @RequestBody CreditTypeDocumentCreateRequest req) {
        return creditTypeDocumentService.add(req);
    }

    @GetMapping("/credit-documents/by-credit-type/{creditTypeId}")
    public List<CreditTypeDocumentResponse> listDocumentByCreditType(@PathVariable String creditTypeId) {
        return creditTypeDocumentService.listByCreditType(creditTypeId);
    }

    @DeleteMapping("/credit-document")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@RequestParam String creditTypeId, @RequestParam String documentTypeId) {
        creditTypeDocumentService.remove(creditTypeId, documentTypeId);
    }

    @GetMapping("/general-parameters")
    public ResponseEntity<List<ParametreContextDTO>> getParametreGenereaux() {
        return ResponseEntity.ok(parametreGeneralService.getParametresGroupedByContext());
    }

    @PutMapping("/general-parameter/{code}")
    public ResponseEntity<ParametreGeneralDTO> updateParametre(
            @PathVariable String code,
            @RequestBody ParametreGeneralUpdateDTO request
    ) {
        return ResponseEntity.ok(parametreGeneralService.updateValue(code, request.getValeur()));
    }
}

