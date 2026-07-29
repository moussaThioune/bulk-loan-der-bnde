package com.galsendevs.fichetransmissionservice.dto;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DepartementDTO {

    @JsonProperty("id")
    private String id;

    @JsonProperty("code")
    private String code;

    @JsonProperty("libelle")
    private String libelle;

    @JsonProperty("region_code")
    private String regionCode;

    @JsonProperty("region_libelle")
    private String regionLibelle;
}