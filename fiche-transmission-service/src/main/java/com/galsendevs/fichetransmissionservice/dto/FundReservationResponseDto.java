package com.galsendevs.fichetransmissionservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FundReservationResponseDto {

    private String statusCode;

    private String fundReservationBranch;

    private String fundReservationBranchDesignation;

    private String operationCode;

    private String operationDesignation;

    private String event;

    private String nature;

    private String state;

    private BigDecimal availableBalanceAmount;

    private String availableBalanceCurrency;

    private String message;

    private String rawResponse;
}
