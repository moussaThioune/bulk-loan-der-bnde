package com.galsendevs.fichetransmissionservice.dto.parametrage;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PartnerUpdateRequest {
    @NotBlank
    private String libelle;
    @NotBlank
    private String baseUrl;
    @NotBlank
    private String username;
    private String password; // si null/blank => ne change pas
    private String authorization;
}
