package com.galsendevs.fichetransmissionservice.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateLoanRequestDTO {
    // General Informations
    private String branchCode;
    private String currencyCode;
    private String loanTypeCode;
    private String businessGetterCode;
    private String customerCode;

    // Loan File Description
    private String establishmentDate;
    private String firstInstallmentDate;
    private String installmentsNumber;
    private String calculationBasedOnRealNumber;
    private String deferralPeriodManagement;
    private String interestType;
    private String baseRateCode;
    private String marginValue;
    private String scheduleType;
    private String periodicityUnit;
    private String realAnnualNumberOfDays;
    private String periodUsedForCalculationInterestUnpaidAmount;

    // Accessories - Capital
    private String capitalAmount;
    private String capitalMaturity;
    private String capitalPeriodicity;

    // Accessories - Interest
    private String interestRate;
    private String interestMaturity;
    private String interestPeriodicity;

    // Accessories - Fees
    private String feesRate;
    private String feesMaturity;
    private String feesPeriodicity;
    private String feesCollectionMethod;

    // Installment Distribution
    private String actorType;
    private String paymentMethod;
    private String distributedRate;

    // Repayment Information
    private String repaymentBranch;
    private String repaymentCurrency;
    private String repaymentAccount;
}
