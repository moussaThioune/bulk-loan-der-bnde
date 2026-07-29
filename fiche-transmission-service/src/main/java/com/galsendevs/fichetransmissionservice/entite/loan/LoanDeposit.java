package com.galsendevs.fichetransmissionservice.entite.loan;

import com.galsendevs.fichetransmissionservice.entite.parametrage.BaseEntity;
import com.galsendevs.fichetransmissionservice.entite.parametrage.DepositAccount;
import com.galsendevs.fichetransmissionservice.enums.FileEntityType;
import jakarta.persistence.*;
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
@Table(
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_file_entity_type_id_deposit_account",
                        columnNames = {"fileEntityType", "fileEntityId", "deposit_account_id"}
                )
        }
)
public class LoanDeposit extends BaseEntity {

    @Id
    @UuidGenerator
    private String id;

    @ManyToOne
    @JoinColumn(name = "transmission_file_id")
    private TransmissionFile transmissionFile;

    @ManyToOne
    @JoinColumn(name = "deposit_account_id")
    private DepositAccount depositAccount;

    private String debitedAccountNumber;
    private String debitedAccountBranchCode;
    private String creditedAccountNumber;
    private String creditedAccountBranchCode;

    private BigDecimal depositAmount = BigDecimal.ZERO;
    private BigDecimal depositRate = BigDecimal.ZERO;

    private String depositAccountNumber;
    private String depositAccountingChapter; //Chapitre Comptable
    private String depositType;
    private String depositName;
    private String depositDpType;

    private Boolean indExtourne = false;

}
