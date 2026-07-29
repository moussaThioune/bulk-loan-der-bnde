package com.galsendevs.fichetransmissionservice.entite.parametrage;

import com.galsendevs.fichetransmissionservice.controller.LoanTypeDepositDTO;

public class LoanTypeDepositMapper {

    public static LoanTypeDeposit toEntity(
            LoanTypeDepositDTO dto,
            DepositAccount depositAccount,
            CreditType creditType
    ) {
        if (dto == null) return null;

        return LoanTypeDeposit.builder()
                .id(dto.getId())
                .depositAccount(depositAccount)
                .creditType(creditType)
                .build();
    }

    public static LoanTypeDepositDTO toDTO(LoanTypeDeposit entity) {
        if (entity == null) return null;

        return LoanTypeDepositDTO.builder()
                .id(entity.getId())
                .depositAccountId(
                        entity.getDepositAccount() != null ? entity.getDepositAccount().getId() : null
                )
                .creditTypeId(
                        entity.getCreditType() != null ? entity.getCreditType().getId() : null
                )
                .build();
    }
}
