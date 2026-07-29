package com.galsendevs.fichetransmissionservice.services.parametrage;

import com.galsendevs.fichetransmissionservice.dto.parametrage.PartnerCreateRequest;
import com.galsendevs.fichetransmissionservice.dto.parametrage.PartnerResponse;
import com.galsendevs.fichetransmissionservice.dto.parametrage.PartnerUpdateRequest;
import com.galsendevs.fichetransmissionservice.entite.parametrage.Partner;
import com.galsendevs.fichetransmissionservice.exception.ApiException;
import com.galsendevs.fichetransmissionservice.repository.parametrage.PartnerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PartnerService {

    private final PartnerRepository partnerRepository;
    private final CryptoService cryptoService;

    @Transactional
    public PartnerResponse create(PartnerCreateRequest req) {
        if (partnerRepository.existsByCode(req.getCode())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Partner code already exists: ", "400");
        }
        Partner p = Partner.builder()
                .libelle(req.getLibelle())
                .code(req.getCode())
                .baseUrl(req.getBaseUrl())
                .username(req.getUsername())
                .passwordEncrypted(cryptoService.encrypt(req.getPassword()))
                .authorizationToken(req.getAuthorization())
                .build();
        partnerRepository.save(p);
        return toResponse(p);
    }

    @Transactional(readOnly = true)
    public PartnerResponse get(String id) {
        return toResponse(partnerRepository.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Partner not found", "404")));
    }

    @Transactional
    public PartnerResponse update(String id, PartnerUpdateRequest req) {
        Partner p = partnerRepository.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Partner not found", "404"));
        p.setLibelle(req.getLibelle());
        p.setBaseUrl(req.getBaseUrl());
        p.setUsername(req.getUsername());
        p.setAuthorizationToken(req.getAuthorization());
        if (req.getPassword() != null && !req.getPassword().isBlank()) {
            p.setPasswordEncrypted(cryptoService.encrypt(req.getPassword()));
        }
        return toResponse(p);
    }

    @Transactional
    public void delete(String id) {
        if (!partnerRepository.existsById(id)) throw new ApiException(HttpStatus.NOT_FOUND, "Partner not found", "404");
        partnerRepository.deleteById(id);
    }

    private PartnerResponse toResponse(Partner p) {
        PartnerResponse r = new PartnerResponse();
        r.setId(p.getId());
        r.setLibelle(p.getLibelle());
        r.setCode(p.getCode());
        r.setBaseUrl(p.getBaseUrl());
        r.setUsername(p.getUsername());
        r.setAuthorization(p.getAuthorizationToken());
        return r;
    }

    @Transactional(readOnly = true)
    public Page<PartnerResponse> search(String q, String code, String baseUrl, Pageable pageable) {
        return partnerRepository.search(blankToNull(q), blankToNull(code), blankToNull(baseUrl), pageable)
                .map(this::toResponse);
    }

    private String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}

