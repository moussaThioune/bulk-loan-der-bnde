package com.galsendevs.fichetransmissionservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class VilleDTO {

    @JsonProperty("id")
    private String id;

    @JsonProperty("code")
    private String code;

    @JsonProperty("libelle")
    private String libelle;

    @JsonProperty("departement_code")
    private String departementCode;

    @JsonProperty("departement_libelle")
    private String departementLibelle;
}
