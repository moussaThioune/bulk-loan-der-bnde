package org.stt.sib_service.partners.dto;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.*;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TransmissionFilePartnerDto {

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