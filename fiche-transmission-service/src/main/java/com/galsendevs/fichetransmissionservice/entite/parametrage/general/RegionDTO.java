package com.galsendevs.fichetransmissionservice.entite.parametrage.general;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RegionDTO {

    @JsonProperty("id")
    private String id;

    @JsonProperty("code")
    private String code;

    @JsonProperty("libelle")
    private String libelle;

    @JsonProperty("pays_code")
    private String paysCode;

    @JsonProperty("pays_libelle")
    private String paysLibelle;
}