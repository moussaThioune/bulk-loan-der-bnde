package com.galsendevs.fichetransmissionservice.entite.parametrage;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanTypeInsurance extends BaseEntity{

    @Id
    @UuidGenerator
    private String id;

    @ManyToOne
    @JoinColumn(name = "credit_type_id")
    private CreditType creditType;


    @ManyToOne
    @JoinColumn(name = "insurance_id")
    private Insurance insurance;

    private BigDecimal amount = BigDecimal.ZERO;
    private BigDecimal rate = BigDecimal.ZERO;
}
