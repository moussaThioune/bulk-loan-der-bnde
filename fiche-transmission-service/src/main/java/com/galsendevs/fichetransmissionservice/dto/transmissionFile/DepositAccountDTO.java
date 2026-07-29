package com.galsendevs.fichetransmissionservice.dto.transmissionFile;

import com.galsendevs.fichetransmissionservice.enums.DepositType;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepositAccountDTO {

    private String id;
    private String name;
    private String accountNumber;
    private String accountBranchCode;
    private String accountingChapter;
    private String dpType;
    private BigDecimal rate;
    private DepositType type;
    private String accountTypeId;
}