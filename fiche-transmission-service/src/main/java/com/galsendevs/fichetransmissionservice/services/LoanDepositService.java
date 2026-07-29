package com.galsendevs.fichetransmissionservice.services;

import com.galsendevs.fichetransmissionservice.dto.LoanDepositDTO;
import com.galsendevs.fichetransmissionservice.dto.LoanDepositMapper;
import com.galsendevs.fichetransmissionservice.entite.loan.LoanDeposit;
import com.galsendevs.fichetransmissionservice.entite.loan.TransmissionFile;
import com.galsendevs.fichetransmissionservice.entite.parametrage.DepositAccount;
import com.galsendevs.fichetransmissionservice.enums.FileEntityType;
import com.galsendevs.fichetransmissionservice.repository.LoanDepositRepository;
import com.galsendevs.fichetransmissionservice.repository.TransmissionFileRepository;
import com.galsendevs.fichetransmissionservice.repository.parametrage.DepositAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LoanDepositService {

    private final LoanDepositRepository repository;
    private final DepositAccountRepository depositAccountRepository;
    private final TransmissionFileRepository transmissionFileRepository;

    public LoanDepositDTO create(LoanDepositDTO dto) {

        DepositAccount depositAccount = null;
        TransmissionFile transmissionFile = null;

        if (dto.getDepositAccountId() != null) {
            depositAccount = depositAccountRepository.findById(dto.getDepositAccountId())
                    .orElseThrow(() -> new RuntimeException("DepositAccount not found"));
        }

        if (dto.getTransmissionFileId() != null) {
            transmissionFile = transmissionFileRepository.findById(dto.getTransmissionFileId())
                    .orElseThrow(() -> new RuntimeException("TransmissionFile not found"));
        }

        LoanDeposit entity = LoanDepositMapper.toEntity(dto, depositAccount, transmissionFile);

        return LoanDepositMapper.toDTO(repository.save(entity));
    }

    public LoanDepositDTO update(String id, LoanDepositDTO dto) {

        LoanDeposit existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("LoanDeposit not found"));

        DepositAccount depositAccount = null;

        if (dto.getDepositAccountId() != null) {
            depositAccount = depositAccountRepository.findById(dto.getDepositAccountId())
                    .orElseThrow(() -> new RuntimeException("DepositAccount not found"));
        }

        TransmissionFile transmissionFile = null;

        if (dto.getTransmissionFileId() != null) {
            transmissionFile = transmissionFileRepository.findById(dto.getTransmissionFileId())
                    .orElseThrow(() -> new RuntimeException("TransmissionFile not found"));
        }

        existing.setTransmissionFile(transmissionFile);
        existing.setDepositAccount(depositAccount);
        existing.setDebitedAccountNumber(dto.getDebitedAccountNumber());
        existing.setDebitedAccountBranchCode(dto.getDebitedAccountBranchCode());
        existing.setCreditedAccountNumber(dto.getCreditedAccountNumber());
        existing.setCreditedAccountBranchCode(dto.getCreditedAccountBranchCode());
        existing.setDepositAmount(dto.getDepositAmount());
        existing.setDepositRate(dto.getDepositRate());
        existing.setDepositAccountNumber(dto.getDepositAccountNumber());
        existing.setDepositAccountingChapter(dto.getDepositAccountingChapter());
        existing.setDepositType(dto.getDepositType());
        existing.setDepositName(dto.getDepositName());
        existing.setDepositDpType(dto.getDepositDpType());
        existing.setIndExtourne(dto.getIndExtourne());

        return LoanDepositMapper.toDTO(repository.save(existing));
    }

    public void delete(String id) {
        repository.deleteById(id);
    }

    public Page<LoanDepositDTO> getAll(Pageable pageable) {
        return repository.findAll(pageable)
                .map(LoanDepositMapper::toDTO);
    }

    public Page<LoanDepositDTO> getByFileEntity(
            TransmissionFile transmissionFile,
            Pageable pageable
    ) {
        return repository.findAllByTransmissionFile(transmissionFile, pageable)
                .map(LoanDepositMapper::toDTO);
    }
}
