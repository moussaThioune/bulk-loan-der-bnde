package com.galsendevs.fichetransmissionservice.entite.loan;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.galsendevs.fichetransmissionservice.entite.parametrage.BaseEntity;
import com.galsendevs.fichetransmissionservice.entite.parametrage.Insurance;
import com.galsendevs.fichetransmissionservice.entite.shared.Domain;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoanInsurance extends BaseEntity {

    @Id
    @UuidGenerator
    private String id;

    @ManyToOne
    @JoinColumn(name = "transmission_file_id")
    private TransmissionFile transmissionFile;

    @ManyToOne
    @JoinColumn(name = "insurance_id")
    Insurance insurance;

    BigDecimal insuranceAmount;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dateCreation = LocalDateTime.now();
}
