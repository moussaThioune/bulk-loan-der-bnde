package com.galsendevs.fichetransmissionservice.dto.transmissionFile;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class DisbursementDTO {
    private String description;

    @NotNull(message = "Disbursement amount is required")
    @Positive
    private BigDecimal disbursementAmount;

    @NotNull(message = "Disbursement part is required")
    @Min(1)
    @Max(100)
    private Integer disbursementPart;

    @NotBlank(message = "Disbursement destination is required")
    private String disbursementDestination; //Enum(PROMOTER, SUPPLIER)

    @NotBlank(message = "Disbursement account is required")
    private String account;
}
