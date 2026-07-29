package com.galsendevs.fichetransmissionservice.services.parametrage;

import com.galsendevs.fichetransmissionservice.dto.transmissionFile.AccountTypeDTO;
import com.galsendevs.fichetransmissionservice.entite.parametrage.AccountType;
import com.galsendevs.fichetransmissionservice.entite.parametrage.AccountTypeMapper;
import com.galsendevs.fichetransmissionservice.repository.parametrage.AccountTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountTypeService {

    private final AccountTypeRepository repository;

    public AccountTypeDTO create(AccountTypeDTO dto) {
        if (repository.existsByCode(dto.getCode())) {
            throw new RuntimeException("Code already exists");
        }
        AccountType entity = AccountTypeMapper.toEntity(dto);
        return AccountTypeMapper.toDTO(repository.save(entity));
    }

    public AccountTypeDTO update(String id, AccountTypeDTO dto) {
        AccountType existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("AccountType not found"));

        existing.setCode(dto.getCode());
        existing.setName(dto.getName());
        existing.setIsActive(dto.getISactive());
        existing.setProductCode(dto.getProductCode());
        existing.setAccountClassCode(dto.getAccountClassCode());
        existing.setTaxableAccount(dto.getTaxableAccount());
        existing.setAccountSubjectToInterestCalculation(dto.getAccountSubjectToInterestCalculation());
        existing.setFrequencyOfDebitInterestCalculation(dto.getFrequencyOfDebitInterestCalculation());
        existing.setFrequencyOfCreditInterestCalculation(dto.getFrequencyOfCreditInterestCalculation());
        existing.setCodeForInterestLadderPrinting(dto.getCodeForInterestLadderPrinting());
        existing.setAccountSubjectToDeductionAtSource(dto.getAccountSubjectToDeductionAtSource());
        existing.setServiceCode(dto.getServiceCode());
        existing.setAccountStatementCode(dto.getAccountStatementCode());
        existing.setAccountStatementDeliveryMethod(dto.getAccountStatementDeliveryMethod());
        existing.setCurrencyCode(dto.getCurrencyCode());

        return AccountTypeMapper.toDTO(repository.save(existing));
    }

    public AccountTypeDTO getById(String id) {
        return repository.findById(id)
                .map(AccountTypeMapper::toDTO)
                .orElseThrow(() -> new RuntimeException("AccountType not found"));
    }

    public Page<AccountTypeDTO> getAll(Pageable pageable) {
        return repository.findAll(pageable)
                .map(AccountTypeMapper::toDTO);
    }

    public void delete(String id) {
        repository.deleteById(id);
    }
}
