package com.galsendevs.fichetransmissionservice.dto.transmissionFile;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountTypeDTO {

    private String id;
    private String code;
    private String name;
    private Boolean iSactive;
    private String productCode;
    private String accountClassCode;
    private Integer taxableAccount;
    private String accountSubjectToInterestCalculation;
    private String frequencyOfDebitInterestCalculation;
    private String frequencyOfCreditInterestCalculation;
    private String codeForInterestLadderPrinting;
    private Integer accountSubjectToDeductionAtSource;
    private String serviceCode;
    private String accountStatementCode;
    private String accountStatementDeliveryMethod;
    private String currencyCode;
}