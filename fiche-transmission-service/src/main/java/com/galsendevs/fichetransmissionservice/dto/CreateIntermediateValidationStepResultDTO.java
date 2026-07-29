package com.galsendevs.fichetransmissionservice.dto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateIntermediateValidationStepResultDTO {
    private String statusCode;
    private String message;
    private String rawResponse;
}