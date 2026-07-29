package com.galsendevs.fichetransmissionservice.dto.transmissionFile;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class BeneficiaryDto {

    @NotBlank(message = "reference_der is required")
    @JsonProperty("reference_der")
    private String referenceDer;

    @NotNull(message = "amount_to_be_disbursed is required")
    @JsonProperty("amount_to_be_disbursed")
    private BigDecimal amountToBeDisbursed;

    @NotNull(message = "part is required")
    private Integer part;

    private String nin;
}
