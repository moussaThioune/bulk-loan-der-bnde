package com.galsendevs.fichetransmissionservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateTransferRequestDto {

    @NotNull
    private BigDecimal totalAmount;

    @NotBlank
    private String orderedName;

    @NotBlank
    private String accountToDebited;

    @NotBlank
    private String branchToDebited;

    @NotBlank
    private String branchToCredited;

    @NotBlank
    private String accountToCredited;

    @NotBlank
    private String benefName;

    @NotBlank
    private String transferReason;
}
