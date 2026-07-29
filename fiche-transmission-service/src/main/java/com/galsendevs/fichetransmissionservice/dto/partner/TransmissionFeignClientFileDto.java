package com.galsendevs.fichetransmissionservice.dto.partner;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TransmissionFeignClientFileDto {

    @NotBlank(message = "La clé d'idempotence est obligatoire")
    @JsonProperty("idempotency_key")
    private String idempotencyKey;

    @NotBlank(message = "Le code partenaire est obligatoire")
    @JsonProperty("partner_code")
    private String partnerCode;

    @NotEmpty(message = "La liste des fichiers de transmission est obligatoire")
    @JsonProperty("transmission_files")
    private List<TransmissionFileItemDto> transmissionFiles;
}