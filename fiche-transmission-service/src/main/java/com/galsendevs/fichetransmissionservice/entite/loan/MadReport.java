package com.galsendevs.fichetransmissionservice.entite.loan;

import com.galsendevs.fichetransmissionservice.entite.shared.Domain;
import jakarta.persistence.Entity;
import lombok.*;

import java.util.List;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MadReport extends Domain {

    private String referenceDer;
    private String startDate;
    private String amountDisbursed;

    @Override
    public List<String> indexedFields() {
        return List.of("referenceDer", "startDate", "amountDisbursed");
    }
}
