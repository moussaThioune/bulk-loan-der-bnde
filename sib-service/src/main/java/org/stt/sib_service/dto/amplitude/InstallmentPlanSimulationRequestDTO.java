package org.stt.sib_service.dto.amplitude;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InstallmentPlanSimulationRequestDTO {

    // loanFileGeneralInformation
    private String branchCode;
    private String loanTypeCode;
    private String currencyCode;
    private String customerCode;

    // loanFileDescription
    private String establishmentDate;
    private String firstInstallmentDate;
    private String lastInstallmentDate;
    private String installmentsNumber;
    private Boolean calculationBasedOnRealNumber;
    private String deferralPeriodManagement;
    private String interestType;
    private String baseRateCode;
    private String marginValue;
    private String scheduleType;
    private String realAnnualNumberOfDays;

    // loanFileAccessories - capital
    private String capitalAmount;
    private String capitalMaturity;
    private String capitalPeriodicity;

    // loanFileAccessories - interest
    private String interestRate;
    private String interestMaturity;
    private String interestPeriodicity;

    // loanFileAccessories - fees
    private String feesCollectionMethod;
    private String feesPeriodicity;
    private String feesMaturity;
    private String feesRate;
    private String feesAmount;
}