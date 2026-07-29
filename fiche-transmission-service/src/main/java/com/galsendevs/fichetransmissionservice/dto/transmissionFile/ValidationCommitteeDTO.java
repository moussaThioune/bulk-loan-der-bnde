package com.galsendevs.fichetransmissionservice.dto.transmissionFile;

import com.galsendevs.fichetransmissionservice.enums.DeadlineMode;
import com.galsendevs.fichetransmissionservice.enums.TermType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ValidationCommitteeDTO {
    private String committeeReference;

    @NotNull(message = "The committee date is required")
    private LocalDate committeeDate;

    @NotNull(message = "The amount awarded is required")
    private BigDecimal amountAwarded;

    @NotNull(message = "The interest rate year is required")
    private BigDecimal interestRateYear;

    @NotNull(message = "The deadline mode is required")
    private DeadlineMode deadlineMode;

    @NotNull(message = "The deferred in months is required")
    private Integer deferredInMonths;

    @NotNull(message = "The duration in months is required")
    private Integer durationInMonths;

    @NotNull(message = "Quote part is required")
    private Integer quotePart;

    @NotNull(message = "Term type is required")
    private TermType termType;

    @NotNull(message = "Grace total is required")
    private Boolean graceTotal;
}
