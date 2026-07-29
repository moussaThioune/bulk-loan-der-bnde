package com.galsendevs.fichetransmissionservice.entite.parametrage;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "account_type",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_account_type_code", columnNames = "code")
        })
public class AccountType extends BaseEntity{

    @Id
    @UuidGenerator
    private String id;

    @Column(nullable = false, length = 40)
    private String code;

    @Column(nullable = false)
    private String name;
    private Boolean isActive = true;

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
