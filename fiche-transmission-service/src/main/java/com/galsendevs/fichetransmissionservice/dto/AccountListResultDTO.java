package com.galsendevs.fichetransmissionservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountListResultDTO {

    private String statusCode;
    private String message;
    private List<AccountDTO> accounts;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AccountDTO {

        private String accountNumber;
        private String ibanAccount;
        private String accountClass;
        private String accountStatus;
        private String accountCategory;
        private String openingDate;
        private String checkKey;

        private String branchCode;
        private String branchDesignation;

        private String currencyAlphaCode;
        private String currencyDesignation;
        private String accountTypeCode;
        private String accountTypeDesignation;
        private String productCode;
        private String productDesignation;

        private String accountTitle;

        private String balanceAmount;
        private String balanceCurrency;
        private String indicativeBalance;

        private String customerNumber;
        private String customerDisplayedName;
        private String customerType;
        private String activeProfileCode;
        private String activeProfileDesignation;
        private String nationalIdentifier;
        private String customerOfficerCode;
        private String customerOfficerName;
    }
}