package com.galsendevs.fichetransmissionservice.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PoBeneficiarieDto {

    private String id;
    private String referenceDer;
    private BigDecimal amountToBeDisbursed;
    private Integer part;
    private String nin;
    private Boolean disbursed;
    private LocalDateTime disbursedDate;
}
