package com.galsendevs.fichetransmissionservice.dto.parametrage;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class LoanTypeInsuranceDTO {
    @NotBlank
    public String creditTypeId;

    @NotBlank
    private String insuranceId;

    @NotNull
    private BigDecimal amount;

    @NotNull
    private BigDecimal rate;
}
