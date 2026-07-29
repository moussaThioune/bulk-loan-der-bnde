package com.galsendevs.fichetransmissionservice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountDto {

    private String accountNumber;

    private String accountDesignation;

    private BigDecimal accountingBalance;

    private BigDecimal indicativeBalance;

    private BigDecimal availableBalance;

    @JsonFormat(pattern = "yyyy-MM-ddXXX")
    private OffsetDateTime openingDate;

    private Boolean closedAccount;

    private String customerNumber;

    private String customerName;

    private String branchCode;

    private String branchDesignation;

    private String currencyCode;

    private String currencyDesignation;

    private String productCode;

    private String productDesignation;

    private String ibanAccount;
}
