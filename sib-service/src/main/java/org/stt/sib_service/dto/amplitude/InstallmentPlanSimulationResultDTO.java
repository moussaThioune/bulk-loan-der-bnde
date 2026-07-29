package org.stt.sib_service.dto.amplitude;
import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InstallmentPlanSimulationResultDTO {

    private String statusCode;

    // loanFileCalculation
    private String establishmentDate;
    private String firstInstallmentDate;
    private String lastInstallmentDate;
    private String installmentsNumber;
    private String interestRate;
    private String feesAmount;
    private String constantInstallmentAmount;
    private String annualPercentageRate;
    private String proRataAPR;

    private List<InstallmentDTO> installments;

    private String message;
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InstallmentDTO {
        private String calculationDate;
        private String amortisationAmount;
        private String interestAmount;
        private String interestTaxAmount;
        private String totalInstallmentAmount;
        private String remainingCapital;
        private String currency;
    }
}