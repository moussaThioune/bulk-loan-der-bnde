package com.galsendevs.fichetransmissionservice.entite.parametrage;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(uniqueConstraints = {
        @UniqueConstraint(columnNames = {"deposit_account_id", "credit_type_id"})
})
public class LoanTypeDeposit extends BaseEntity{

    @Id
    @UuidGenerator
    private String id;

    @ManyToOne
    @JoinColumn(name = "deposit_account_id")
    @NotNull(message = "depositAccount is required")
    private DepositAccount depositAccount;

    @ManyToOne
    @JoinColumn(name = "credit_type_id")
    @NotNull(message = "creditType is required")
    private CreditType creditType;

}
