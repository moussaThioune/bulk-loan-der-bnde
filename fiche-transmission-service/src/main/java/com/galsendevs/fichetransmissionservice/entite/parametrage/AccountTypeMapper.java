package com.galsendevs.fichetransmissionservice.entite.parametrage;


import com.galsendevs.fichetransmissionservice.dto.transmissionFile.AccountTypeDTO;

public class AccountTypeMapper {

    public static AccountType toEntity(AccountTypeDTO dto) {
        if (dto == null) return null;

        return AccountType.builder()
                .id(dto.getId())
                .code(dto.getCode())
                .name(dto.getName())
                .isActive(dto.getISactive())
                .productCode(dto.getProductCode())
                .accountClassCode(dto.getAccountClassCode())
                .taxableAccount(dto.getTaxableAccount())
                .accountSubjectToInterestCalculation(dto.getAccountSubjectToInterestCalculation())
                .frequencyOfDebitInterestCalculation(dto.getFrequencyOfDebitInterestCalculation())
                .frequencyOfCreditInterestCalculation(dto.getFrequencyOfCreditInterestCalculation())
                .codeForInterestLadderPrinting(dto.getCodeForInterestLadderPrinting())
                .accountSubjectToDeductionAtSource(dto.getAccountSubjectToDeductionAtSource())
                .serviceCode(dto.getServiceCode())
                .accountStatementCode(dto.getAccountStatementCode())
                .accountStatementDeliveryMethod(dto.getAccountStatementDeliveryMethod())
                .currencyCode(dto.getCurrencyCode())
                .build();
    }

    public static AccountTypeDTO toDTO(AccountType entity) {
        if (entity == null) return null;

        return AccountTypeDTO.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .name(entity.getName())
                .iSactive(entity.getIsActive())
                .productCode(entity.getProductCode())
                .accountClassCode(entity.getAccountClassCode())
                .taxableAccount(entity.getTaxableAccount())
                .accountSubjectToInterestCalculation(entity.getAccountSubjectToInterestCalculation())
                .frequencyOfDebitInterestCalculation(entity.getFrequencyOfDebitInterestCalculation())
                .frequencyOfCreditInterestCalculation(entity.getFrequencyOfCreditInterestCalculation())
                .codeForInterestLadderPrinting(entity.getCodeForInterestLadderPrinting())
                .accountSubjectToDeductionAtSource(entity.getAccountSubjectToDeductionAtSource())
                .serviceCode(entity.getServiceCode())
                .accountStatementCode(entity.getAccountStatementCode())
                .accountStatementDeliveryMethod(entity.getAccountStatementDeliveryMethod())
                .currencyCode(entity.getCurrencyCode())
                .build();
    }
}