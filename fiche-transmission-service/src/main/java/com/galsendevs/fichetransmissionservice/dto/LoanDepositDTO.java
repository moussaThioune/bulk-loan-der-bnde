package com.galsendevs.fichetransmissionservice.dto;

import com.galsendevs.fichetransmissionservice.entite.loan.TransmissionFile;
import com.galsendevs.fichetransmissionservice.enums.FileEntityType;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(indexes = {
        @Index(name = "idx_file_entity", columnList = "fileEntityType,fileEntityId")
})
public class LoanDepositDTO {

    private String id;

    private String transmissionFileId;

    private String depositAccountId;

    private String debitedAccountNumber;
    private String debitedAccountBranchCode;
    private String creditedAccountNumber;
    private String creditedAccountBranchCode;

    private BigDecimal depositAmount = BigDecimal.ZERO;
    private BigDecimal depositRate;

    private String depositAccountNumber;
    private String depositAccountingChapter;
    private String depositType;
    private String depositName;
    private String depositDpType;

    private Boolean indExtourne;
}