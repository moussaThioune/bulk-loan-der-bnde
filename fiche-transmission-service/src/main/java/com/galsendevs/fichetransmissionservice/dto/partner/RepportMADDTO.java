package com.galsendevs.fichetransmissionservice.dto.partner;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class RepportMADDTO {

    private String referenceDer;
    private String startDate;
    private Double amountDisbursed;
    private List<AmortizationDTO> amortizations;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    public static class AmortizationDTO {

        private Integer numeroEcheance;
        private String dateEcheance;
        private Double partCapitalEcheance;
        private Double partInteretEcheance;
        private Double capitalRestantDu;
        private Double montantEcheance;
        private String statutEcheance;
    }
}