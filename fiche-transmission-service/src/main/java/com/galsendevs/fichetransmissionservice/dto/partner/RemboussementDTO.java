package com.galsendevs.fichetransmissionservice.dto.partner;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class RemboussementDTO {
    @NotBlank(message = "L'identifiant de transaction est obligatoire")
    @JsonProperty("transaction_id")
    private String transaction_id;
    @NotBlank(message = "La référence DER est obligatoire")
    @JsonProperty("reference_der")
    private String reference_der;
    @NotBlank(message = "La date de transaction est obligatoire")
    @JsonProperty("date_transaction")
    private String date_transaction;
    @NotNull(message = "Le montant recouvré est obligatoire")
    @PositiveOrZero(message = "Le montant recouvré doit être positif ou zéro")
    @JsonProperty("amount_recovered")
    private Double amount_recovered;
    @NotNull(message = "Le numéro d'échéance est obligatoire")
    @Positive(message = "Le numéro d'échéance doit être positif")
    @JsonProperty("numero_echeance")
    private Integer numero_echeance;
}
