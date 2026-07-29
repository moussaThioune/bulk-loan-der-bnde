package com.galsendevs.fichetransmissionservice.entite.parametrage;
import lombok.*;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DisbursementDto {

    private String id;
    private String description;
    private BigDecimal disbursementAmount;
    private Integer disbursementPart;
    private String disbursementDestination;
    private String account;
}