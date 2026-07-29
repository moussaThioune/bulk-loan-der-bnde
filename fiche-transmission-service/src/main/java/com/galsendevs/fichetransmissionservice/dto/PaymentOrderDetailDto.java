package com.galsendevs.fichetransmissionservice.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentOrderDetailDto {

    private String id;
    private LocalDate date;
    private String numero;
    private BigDecimal amount;
    private String accountNumber;
    private String partnerCode;
    private String url;
    private LocalDateTime dateCreation;

    private List<PoBeneficiarieDto> beneficiaries;
}
