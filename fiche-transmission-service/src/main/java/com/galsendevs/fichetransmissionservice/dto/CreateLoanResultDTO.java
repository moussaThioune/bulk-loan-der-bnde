package com.galsendevs.fichetransmissionservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateLoanResultDTO {
    private String loanNumber;
    private String orderNumber;
    private String branchCode;
    private String amendmentNumber;

    private String statusCode;
    private String message;
}
