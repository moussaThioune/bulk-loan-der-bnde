package com.galsendevs.fichetransmissionservice.entite.parametrage;

import com.galsendevs.fichetransmissionservice.enums.InsuranceFormula;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "insurance",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_insurance_code", columnNames = "code")
        })
public class Insurance extends BaseEntity{

    @Id
    @UuidGenerator
    private String id;

    @NotBlank(message = "code is required")
    private String code;
    @NotBlank(message = "name is required")
    private String name;
    @NotBlank(message = "accountNumber is required")
    private String accountNumber;
    @NotBlank(message = "accountBranchCode is required")
    private String accountBranchCode;
    private BigDecimal amount = BigDecimal.ZERO;
    private BigDecimal rate = BigDecimal.ZERO;

    @NotNull(message = "insuranceFormula is required")
    private InsuranceFormula insuranceFormula;
}
