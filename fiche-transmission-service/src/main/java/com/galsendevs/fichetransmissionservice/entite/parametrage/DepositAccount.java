package com.galsendevs.fichetransmissionservice.entite.parametrage;

import com.galsendevs.fichetransmissionservice.enums.DepositType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepositAccount extends BaseEntity {

    @Id
    @UuidGenerator
    private String id;

    @NotBlank(message = "account name is required")
    private String name;
    @NotBlank(message = "accountNumber is required")
    private String accountNumber;
    @NotBlank(message = "accountBranchCode is required")
    private String accountBranchCode;
    private String accountingChapter; //Chapitre Comptable
    private String dpType; //TYPE DE FINANCEMENT = fundingType: ME, SK. CLIENT
    private BigDecimal rate = BigDecimal.ZERO;

    @NotNull(message = "Deposit type is required")
    @Enumerated(EnumType.STRING)
    private DepositType type;

    @ManyToOne
    @JoinColumn(name = "account_type_id")
    @NotNull(message = "accountType is required")
    AccountType accountType;

}
