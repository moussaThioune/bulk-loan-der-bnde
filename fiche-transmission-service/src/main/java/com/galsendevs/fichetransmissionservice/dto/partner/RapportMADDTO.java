package com.galsendevs.fichetransmissionservice.dto.partner;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class RapportMADDTO {
    @NotBlank(message = "La référence DER est obligatoire")
    @JsonProperty("reference_der")
    private String reference_der;
    @NotBlank(message = "La date de début est obligatoire")
    @JsonProperty("start_date")
    private String start_date;
    @NotNull(message = "Le montant décaissé est obligatoire")
    @PositiveOrZero(message = "Le montant décaissé doit être positif ou zéro")
    @JsonProperty("amount_disbursed")
    private Double amount_disbursed;

}
