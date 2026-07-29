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

public class AmortizationDto {
    @NotNull(message = "Le numéro d'échéance est obligatoire")
    @Positive(message = "Le numéro d'échéance doit être positif")
    @JsonProperty("numero_echeance")
    private Integer numeroEcheance;

    @NotBlank(message = "La date d'échéance est obligatoire")
    @JsonProperty("date_echeance")
    private String dateEcheance;

    @NotNull(message = "La part capital est obligatoire")
    @PositiveOrZero
    @JsonProperty("part_capital_echeance")
    private Double partCapitalEcheance;

    @NotNull(message = "La part intérêt est obligatoire")
    @PositiveOrZero
    @JsonProperty("part_interet_echeance")
    private Double partInteretEcheance;

    @NotNull(message = "Le capital restant dû est obligatoire")
    @PositiveOrZero
    @JsonProperty("capital_restant_du")
    private Double capitalRestantDu;

    @NotNull(message = "Le montant échéance est obligatoire")
    @PositiveOrZero
    @JsonProperty("montant_echeance")
    private Double montantEcheance;

    @NotBlank(message = "Le statut échéance est obligatoire")
    @JsonProperty("statut_echeance")
    private String statutEcheance;
}
