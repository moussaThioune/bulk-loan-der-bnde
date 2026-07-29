package com.galsendevs.fichetransmissionservice.dto;

import com.galsendevs.fichetransmissionservice.entite.loan.LoanDeposit;
import com.galsendevs.fichetransmissionservice.entite.loan.TransmissionFile;
import com.galsendevs.fichetransmissionservice.entite.parametrage.DepositAccount;

public class LoanDepositMapper {

    public static LoanDeposit toEntity(LoanDepositDTO dto, DepositAccount depositAccount, TransmissionFile transmissionFile) {
        if (dto == null) return null;

        return LoanDeposit.builder()
                .id(dto.getId())
                .transmissionFile(transmissionFile)
                .depositAccount(depositAccount)
                .debitedAccountNumber(dto.getDebitedAccountNumber())
                .debitedAccountBranchCode(dto.getDebitedAccountBranchCode())
                .creditedAccountNumber(dto.getCreditedAccountNumber())
                .creditedAccountBranchCode(dto.getCreditedAccountBranchCode())
                .depositAmount(dto.getDepositAmount())
                .depositRate(dto.getDepositRate())
                .depositAccountNumber(dto.getDepositAccountNumber())
                .depositAccountingChapter(dto.getDepositAccountingChapter())
                .depositType(dto.getDepositType())
                .depositName(dto.getDepositName())
                .depositDpType(dto.getDepositDpType())
                .indExtourne(dto.getIndExtourne())
                .build();
    }

    public static LoanDepositDTO toDTO(LoanDeposit entity) {
        if (entity == null) return null;

        return LoanDepositDTO.builder()
                .id(entity.getId())
                .transmissionFileId(
                        entity.getTransmissionFile() != null ? entity.getTransmissionFile().getId() : null
                )
                .depositAccountId(
                        entity.getDepositAccount() != null ? entity.getDepositAccount().getId() : null
                )
                .debitedAccountNumber(entity.getDebitedAccountNumber())
                .debitedAccountBranchCode(entity.getDebitedAccountBranchCode())
                .creditedAccountNumber(entity.getCreditedAccountNumber())
                .creditedAccountBranchCode(entity.getCreditedAccountBranchCode())
                .depositAmount(entity.getDepositAmount())
                .depositRate(entity.getDepositRate())
                .depositAccountNumber(entity.getDepositAccountNumber())
                .depositAccountingChapter(entity.getDepositAccountingChapter())
                .depositType(entity.getDepositType())
                .depositName(entity.getDepositName())
                .depositDpType(entity.getDepositDpType())
                .indExtourne(entity.getIndExtourne())
                .build();
    }
}