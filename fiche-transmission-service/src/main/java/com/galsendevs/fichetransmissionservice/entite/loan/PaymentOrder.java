package com.galsendevs.fichetransmissionservice.entite.loan;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.galsendevs.fichetransmissionservice.entite.shared.Domain;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentOrder extends Domain {

    @NotNull(message = "date OV is required")
    private LocalDate date; //Date OV
    private String numero;
    private BigDecimal amount;
    @NotBlank(message = "account number is required")
    private String accountNumber;
    @NotBlank(message = "partner code is required")
    private String partnerCode;

   // @Lob
    @Column(columnDefinition = "TEXT")
    private String url;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dateCreation = LocalDateTime.now(); //Date enregistrement dans Loan

    @Override
    public List<String> indexedFields() {
        return List.of("date", "numero", "amount", "accountNumber", "partnerCode", "url");
    }
}
