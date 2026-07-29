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
public class Refund extends Domain { //Remboursement
    private String transactionId;
    private String referenceDer;
    private String dateTransaction;
    private BigDecimal amountRecovered;
    private Integer numeroEcheance;

    Boolean sent = false; //True c'est le remboursement est notiifer à la DER

    @Override
    public List<String> indexedFields() {
        return List.of("transactionId", "referenceDer", "dateTransaction", "amountRecovered", "numeroEcheance");
    }
}
