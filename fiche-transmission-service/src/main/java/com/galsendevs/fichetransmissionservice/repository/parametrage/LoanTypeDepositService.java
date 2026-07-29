package com.galsendevs.fichetransmissionservice.repository.parametrage;


import com.galsendevs.fichetransmissionservice.controller.LoanTypeDepositDTO;
import com.galsendevs.fichetransmissionservice.entite.parametrage.CreditType;
import com.galsendevs.fichetransmissionservice.entite.parametrage.DepositAccount;
import com.galsendevs.fichetransmissionservice.entite.parametrage.LoanTypeDeposit;

import com.galsendevs.fichetransmissionservice.entite.parametrage.LoanTypeDepositMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanTypeDepositService {

    private final LoanTypeDepositRepository repository;
    private final DepositAccountRepository depositAccountRepository;
    private final CreditTypeRepository creditTypeRepository;

    public LoanTypeDepositDTO create(LoanTypeDepositDTO dto) {

        DepositAccount depositAccount = depositAccountRepository.findById(dto.getDepositAccountId())
                .orElseThrow(() -> new RuntimeException("DepositAccount not found"));

        CreditType creditType = creditTypeRepository.findById(dto.getCreditTypeId())
                .orElseThrow(() -> new RuntimeException("CreditType not found"));

        LoanTypeDeposit entity = LoanTypeDepositMapper.toEntity(dto, depositAccount, creditType);

        return LoanTypeDepositMapper.toDTO(repository.save(entity));
    }

    public LoanTypeDepositDTO update(String id, LoanTypeDepositDTO dto) {

        LoanTypeDeposit existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("LoanTypeDeposit not found"));

        DepositAccount depositAccount = depositAccountRepository.findById(dto.getDepositAccountId())
                .orElseThrow(() -> new RuntimeException("DepositAccount not found"));

        CreditType creditType = creditTypeRepository.findById(dto.getCreditTypeId())
                .orElseThrow(() -> new RuntimeException("CreditType not found"));

        existing.setDepositAccount(depositAccount);
        existing.setCreditType(creditType);

        return LoanTypeDepositMapper.toDTO(repository.save(existing));
    }

    public LoanTypeDepositDTO getById(String id) {
        return repository.findById(id)
                .map(LoanTypeDepositMapper::toDTO)
                .orElseThrow(() -> new RuntimeException("LoanTypeDeposit not found"));
    }

    public Page<LoanTypeDepositDTO> getAll(Pageable pageable) {
        return repository.findAll(pageable)
                .map(LoanTypeDepositMapper::toDTO);
    }

    public List<LoanTypeDeposit> getBycreditType(CreditType creditType) {
        return repository.findAllByCreditType(creditType);
    }

    public void delete(String id) {
        repository.deleteById(id);
    }
}
