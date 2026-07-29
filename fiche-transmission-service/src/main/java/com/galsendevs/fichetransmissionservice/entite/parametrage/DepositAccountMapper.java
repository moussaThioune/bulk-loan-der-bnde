package com.galsendevs.fichetransmissionservice.entite.parametrage;


import com.galsendevs.fichetransmissionservice.dto.transmissionFile.DepositAccountDTO;

public class DepositAccountMapper {

    public static DepositAccount toEntity(DepositAccountDTO dto, AccountType accountType) {
        if (dto == null) return null;

        return DepositAccount.builder()
                .id(dto.getId())
                .name(dto.getName())
                .accountNumber(dto.getAccountNumber())
                .accountBranchCode(dto.getAccountBranchCode())
                .accountingChapter(dto.getAccountingChapter())
                .dpType(dto.getDpType())
                .rate(dto.getRate())
                .type(dto.getType())
                .accountType(accountType)
                .build();
    }

    public static DepositAccountDTO toDTO(DepositAccount entity) {
        if (entity == null) return null;

        return DepositAccountDTO.builder()
                .id(entity.getId())
                .name(entity.getName())
                .accountNumber(entity.getAccountNumber())
                .accountBranchCode(entity.getAccountBranchCode())
                .accountingChapter(entity.getAccountingChapter())
                .dpType(entity.getDpType())
                .rate(entity.getRate())
                .type(entity.getType())
                .accountTypeId(entity.getAccountType() != null ? entity.getAccountType().getId() : null)
                .build();
    }
}
