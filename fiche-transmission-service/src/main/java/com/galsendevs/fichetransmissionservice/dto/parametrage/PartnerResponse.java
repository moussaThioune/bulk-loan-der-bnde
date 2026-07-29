package com.galsendevs.fichetransmissionservice.dto.parametrage;

import lombok.Data;

@Data
public class PartnerResponse {
    private String id;
    private String libelle;
    private String code;
    private String baseUrl;
    private String username;
    private String authorization;
}
