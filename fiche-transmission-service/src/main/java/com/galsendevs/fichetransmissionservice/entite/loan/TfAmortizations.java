package com.galsendevs.fichetransmissionservice.entite.loan;

import com.galsendevs.fichetransmissionservice.entite.shared.Domain;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TfAmortizations extends Domain {
    @ManyToOne
    @JoinColumn(name = "transmission_file_id")
    private TransmissionFile transmissionFile;

    private String referenceDer;
    private Integer numeroEcheance;
    private LocalDate DateEcheance;
    private BigDecimal partCapitalEcheance;
    private BigDecimal partInteretEcheance;
    private BigDecimal capitalRestantDu;
    private BigDecimal montantEcheance;
    private String statutEcheance;

    @Override
    public List<String> indexedFields() {
        return List.of(
                "referenceDer",
                "numeroEcheance",
                "DateEcheance",
                "partCapitalEcheance",
                "partInteretEcheance",
                "capitalRestantDu",
                "capitalRestantDu",
                "montantEcheance",
                "statutEcheance"
        );
    }
}
