package com.galsendevs.fichetransmissionservice.services.parametrage;

import com.galsendevs.fichetransmissionservice.dto.transmissionFile.DepositAccountDTO;
import com.galsendevs.fichetransmissionservice.entite.parametrage.AccountType;
import com.galsendevs.fichetransmissionservice.entite.parametrage.DepositAccount;
import com.galsendevs.fichetransmissionservice.entite.parametrage.DepositAccountMapper;
import com.galsendevs.fichetransmissionservice.repository.parametrage.AccountTypeRepository;
import com.galsendevs.fichetransmissionservice.repository.parametrage.DepositAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DepositAccountService {

    private final DepositAccountRepository repository;
    private final AccountTypeRepository accountTypeRepository;

    public DepositAccountDTO create(DepositAccountDTO dto) {

        if (repository.existsByAccountNumber(dto.getAccountNumber())) {
            throw new RuntimeException("Account number already exists");
        }

        AccountType accountType = accountTypeRepository.findById(dto.getAccountTypeId())
                .orElseThrow(() -> new RuntimeException("AccountType not found"));

        DepositAccount entity = DepositAccountMapper.toEntity(dto, accountType);

        return DepositAccountMapper.toDTO(repository.save(entity));
    }

    public DepositAccountDTO update(String id, DepositAccountDTO dto) {

        DepositAccount existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("DepositAccount not found"));

        AccountType accountType = accountTypeRepository.findById(dto.getAccountTypeId())
                .orElseThrow(() -> new RuntimeException("AccountType not found"));

        existing.setName(dto.getName());
        existing.setAccountNumber(dto.getAccountNumber());
        existing.setAccountBranchCode(dto.getAccountBranchCode());
        existing.setAccountingChapter(dto.getAccountingChapter());
        existing.setDpType(dto.getDpType());
        existing.setRate(dto.getRate());
        existing.setType(dto.getType());
        existing.setAccountType(accountType);

        return DepositAccountMapper.toDTO(repository.save(existing));
    }

    public DepositAccountDTO getById(String id) {
        return repository.findById(id)
                .map(DepositAccountMapper::toDTO)
                .orElseThrow(() -> new RuntimeException("DepositAccount not found"));
    }

    public Page<DepositAccountDTO> getAll(Pageable pageable) {
        return repository.findAll(pageable)
                .map(DepositAccountMapper::toDTO);
    }

    public void delete(String id) {
        repository.deleteById(id);
    }
}
