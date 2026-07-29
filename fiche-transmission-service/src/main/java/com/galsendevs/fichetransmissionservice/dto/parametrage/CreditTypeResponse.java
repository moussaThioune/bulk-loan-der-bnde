package com.galsendevs.fichetransmissionservice.dto.parametrage;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreditTypeResponse {
    private String id;
    private String code;
    private String libelle;
    private String modeDeblocage;
    Boolean isActive = true;
    private String worflowDefinitionId;
    private String worflowDefinitionName;

    // ##############  -- Paramtétre utiliser pour le financement d'un dossier -- ##################
    String businessGetterCode;
    Boolean calculationBasedOnRealNumber;
    String deferralPeriodManagement;
    String interestType;
    String baseRateCode;
    BigDecimal marginValue = BigDecimal.ZERO;
    String scheduleType;
    String periodicityUnit;
    String realAnnualNumberOfDays;
    Integer periodUsedForCalculationInterestUnpaidAmount;
    String capitalMaturity;
    Integer capitalPeriodicity;
    BigDecimal interestRate;
    String interestMaturity;
    Integer interestPeriodicity;
    BigDecimal defaultRate;

    BigDecimal feesAmount = BigDecimal.ZERO;
    BigDecimal feesRate = BigDecimal.ZERO;
    String feesMaturity;
    Integer feesPeriodicity;
    String feesCollectionMethod;

    String actorType;
    String paymentMethod;
    BigDecimal distributedRate;

    //loanFileRepaymentInformation.bankAccount.repaymentAccount
    String bankAccountBranch; //"branch": "01001"
    String bankAccountCurrency; //"currency": "952"
    String bankAccount; //"account": "01103100801"

    //Paramétre de validation final d'un dossier de crédit rataché
    String customerStoppageOverride;
    String chargeRepaymentMethodAtImplementation;

    //Paramétre de financement (fundsRelease) d'un dossier de crédit
    String customerPaymentMethod;

    // ##############  -- Fin Paramtétre utiliser pour le financement d'un dossier -- ##################
}
