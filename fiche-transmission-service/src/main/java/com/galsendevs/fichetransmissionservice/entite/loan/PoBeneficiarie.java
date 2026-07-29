package com.galsendevs.fichetransmissionservice.entite.loan;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.galsendevs.fichetransmissionservice.entite.shared.Domain;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PoBeneficiarie extends Domain {

    @ManyToOne
    @JoinColumn(name = "payment_order_id")
    @NotNull
    private PaymentOrder paymentOrder;

    @NotBlank(message = "reference partener is required")
    private String referenceDer;

    @ManyToOne
    @JoinColumn(name = "transmission_file_id")
    @NotNull
    private TransmissionFile transmissionFile;

    @NotNull(message = "pamount to be disbursed is required")
    private BigDecimal amountToBeDisbursed;
    @NotNull(message = "part is required")
    private Integer part;
    private String nin;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dateCreation = LocalDateTime.now(); //Date enregistrement dans Loan

    private Boolean disbursed = false; //Décaissé oui ou non
    private LocalDateTime disbursedDate;

    @Override
    public List<String> indexedFields() {
        return List.of("referenceDer", "amountToBeDisbursed", "part", "nin");
    }

}
