package com.galsendevs.fichetransmissionservice.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class CreateFinalValidationStepRequestDTO {
    private String branchCode;
    private String fileNumber;
    private String orderNumber;
    private Integer amendmentNumber;
    private String customerStoppageOverride;
    private String chargeRepaymentMethodAtImplementation;
}
