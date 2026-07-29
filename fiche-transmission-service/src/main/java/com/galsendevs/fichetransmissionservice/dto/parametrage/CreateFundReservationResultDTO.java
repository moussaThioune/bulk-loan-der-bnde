package com.galsendevs.fichetransmissionservice.dto.parametrage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateFundReservationResultDTO {
    private String statusCode;
    private String fundReservationBranch;
    private String fundReservationBranchDesignation;
    private String operationCode;
    private String operationDesignation;
    private String event;
    private String nature;
    private String state;
    private String availableBalanceAmount;
    private String availableBalanceCurrency;
    private String message;
    private String rawResponse;
}