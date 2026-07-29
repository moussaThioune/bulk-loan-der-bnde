package com.galsendevs.fichetransmissionservice.services.parametrage;


import com.galsendevs.fichetransmissionservice.dto.parametrage.LoanTypeInsuranceDTO;
import com.galsendevs.fichetransmissionservice.entite.parametrage.*;
import com.galsendevs.fichetransmissionservice.repository.*;
import com.galsendevs.fichetransmissionservice.repository.parametrage.CreditTypeRepository;
import com.galsendevs.fichetransmissionservice.repository.parametrage.InsuranceRepository;
import com.galsendevs.fichetransmissionservice.repository.parametrage.LoanTypeInsuranceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanTypeInsuranceServiceImpl implements LoanTypeInsuranceService {

    private final LoanTypeInsuranceRepository repository;
    private final CreditTypeRepository creditTypeRepository;
    private final InsuranceRepository insuranceRepository;

    @Override
    public LoanTypeInsurance create(LoanTypeInsuranceDTO loanTypeInsuranceDTO) {

        CreditType creditType = creditTypeRepository.findById(loanTypeInsuranceDTO.getCreditTypeId())
                .orElseThrow(() -> new RuntimeException("CreditType not found"));

        Insurance insurance = insuranceRepository.findById(loanTypeInsuranceDTO.getInsuranceId())
                .orElseThrow(() -> new RuntimeException("Insurance not found"));

        LoanTypeInsurance loanTypeInsurance = new LoanTypeInsurance();
        loanTypeInsurance.setCreditType(creditType);
        loanTypeInsurance.setInsurance(insurance);
        loanTypeInsurance.setAmount(loanTypeInsuranceDTO.getAmount());
        loanTypeInsurance.setRate(loanTypeInsuranceDTO.getRate());

        return repository.save(loanTypeInsurance);
    }

    @Override
    public LoanTypeInsurance update(String id, String creditTypeId, String insuranceId, LoanTypeInsurance entity) {

        LoanTypeInsurance existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("LoanTypeInsurance not found"));

        CreditType creditType = creditTypeRepository.findById(creditTypeId)
                .orElseThrow(() -> new RuntimeException("CreditType not found"));

        Insurance insurance = insuranceRepository.findById(insuranceId)
                .orElseThrow(() -> new RuntimeException("Insurance not found"));

        existing.setCreditType(creditType);
        existing.setInsurance(insurance);
        existing.setAmount(entity.getAmount());
        existing.setRate(entity.getRate());

        return repository.save(existing);
    }

    @Override
    public LoanTypeInsurance getById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("LoanTypeInsurance not found"));
    }

    @Override
    public List<LoanTypeInsurance> getAll() {
        return repository.findAll();
    }

    @Override
    public List<LoanTypeInsurance> getByCreditType(String creditTypeId) {
        return repository.findByCreditTypeId(creditTypeId);
    }

    @Override
    public List<LoanTypeInsurance> getByInsurance(String insuranceId) {
        return repository.findByInsuranceId(insuranceId);
    }

    @Override
    public void delete(String id) {
        LoanTypeInsurance existing = getById(id);
        repository.delete(existing);
    }
}
