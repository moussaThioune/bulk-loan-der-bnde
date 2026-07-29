package com.galsendevs.fichetransmissionservice.dto.parametrage;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PartnerCreateRequest {
    @NotBlank
    private String libelle;
    @NotBlank
    private String code;
    private String baseUrl;
    private String username;
    private String password; // plain input, sera chiffré
    private String authorization;
}
