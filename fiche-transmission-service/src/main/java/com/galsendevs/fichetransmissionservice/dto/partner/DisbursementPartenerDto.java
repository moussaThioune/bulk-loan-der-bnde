package com.galsendevs.fichetransmissionservice.dto.partner;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.galsendevs.fichetransmissionservice.enums.DisbursementDestination;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DisbursementPartenerDto {

    @JsonProperty("description")
    private String description;

    @NotNull(message = "Le montant de décaissement est obligatoire")
    @PositiveOrZero(message = "Le montant de décaissement doit être positif ou zéro")
    @JsonProperty("disbursement_amount")
    private BigDecimal disbursementAmount;

    @Positive(message = "La part de décaissement doit être positive")
    @JsonProperty("disbursement_part")
    private Integer disbursementPart;

    @JsonProperty("disbursement_destination")
    private DisbursementDestination disbursementDestination;

    @JsonProperty("account")
    private String account;
}