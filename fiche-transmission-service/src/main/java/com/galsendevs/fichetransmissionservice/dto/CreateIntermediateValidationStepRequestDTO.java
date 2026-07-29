package com.galsendevs.fichetransmissionservice.dto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateIntermediateValidationStepRequestDTO {
    private String branchCode;
    private String fileNumber;
    private String orderNumber;
    private Integer amendmentNumber;
    private String validationType;
}