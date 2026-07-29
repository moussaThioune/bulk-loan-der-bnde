package com.galsendevs.fichetransmissionservice.dto.partner;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestructurationDTO {

    private String amount;
    private String referenceDer;
    private Integer durationInMonths;
    private Integer deferredInMonths;
    private String deadlineMode;
    private Double interestRate;
    private RestructurationType type;

    public enum RestructurationType {
        RALLONGE,
        REECHELONNEMENT,
        RESTRUCTURATION_DECAISSEMENT
    }
}