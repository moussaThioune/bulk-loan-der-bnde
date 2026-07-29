package com.galsendevs.fichetransmissionservice.entite.loan;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.galsendevs.fichetransmissionservice.entite.shared.Domain;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Disbursement extends Domain {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transmission_file_id")
    @JsonBackReference
    private TransmissionFile transmissionFile;

    private String description;
    private BigDecimal disbursementAmount;
    private Integer disbursementPart;
    private String disbursementDestination; //Enum(PROMOTER, SUPPLIER)
    private String account;
    @Override
    public List<String> indexedFields() {
        return List.of(
                "description",
                "disbursementAmount",
                "disbursementPart",
                "disbursementDestination",
                "account"
        );
    }
}
