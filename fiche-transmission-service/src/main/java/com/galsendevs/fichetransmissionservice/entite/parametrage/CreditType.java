package com.galsendevs.fichetransmissionservice.entite.parametrage;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.galsendevs.fichetransmissionservice.entite.parametrage.workflow.WorkflowDefinition;
import com.galsendevs.fichetransmissionservice.enums.ModeDeblocage;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;

@Entity
@Table(name = "credit_type",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_credit_type_code", columnNames = "code")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreditType extends BaseEntity {

    @Id
    @UuidGenerator
    private String id;

    @Column(nullable = false, length = 40)
    private String code;

    @Column(nullable = false, length = 200)
    private String libelle;
    Boolean isActive = true;

    @Enumerated(EnumType.STRING)
    ModeDeblocage modeDeblocage = ModeDeblocage.IMMEDIAT;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    private WorkflowDefinition workflowDefinition;
    @JsonProperty("workflowDefinitionId")
    public String getWorkflowDefinitionId() {
        return workflowDefinition != null ? workflowDefinition.getId() : null;
    }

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
