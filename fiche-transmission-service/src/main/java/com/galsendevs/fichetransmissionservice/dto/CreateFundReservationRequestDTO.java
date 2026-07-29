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
public class CreateFundReservationRequestDTO {
    private String accountBranch;
    private String accountCurrency;
    private String accountNumber;
    private String branch;
    private BigDecimal amount;
    private String maturityDate;
}
