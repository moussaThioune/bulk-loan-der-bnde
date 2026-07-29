package com.galsendevs.fichetransmissionservice.dto.der;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DisbursementItemDTO {
    private String description;
    private BigDecimal disbursement_amount;
    private Integer disbursement_part;
    private String disbursement_destination;
    private String account;
}
