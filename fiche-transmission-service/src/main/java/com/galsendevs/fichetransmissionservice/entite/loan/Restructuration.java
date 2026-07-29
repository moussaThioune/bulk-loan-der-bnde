package com.galsendevs.fichetransmissionservice.entite.loan;

import com.galsendevs.fichetransmissionservice.entite.shared.Domain;
import jakarta.persistence.Entity;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Restructuration extends Domain {
    private String amount;
    private String  referenceDer;
    private Integer durationInMonths;
    private Integer deferredInMonths;
    private String deadlineMode;
    private BigDecimal interestRate;

    @Override
    public List<String> indexedFields() {
        return List.of("referenceDer", "amount", "durationInMonths", "interestRate");
    }
}
