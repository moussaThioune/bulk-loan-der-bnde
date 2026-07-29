package com.galsendevs.fichetransmissionservice.services.parametrage;


import com.galsendevs.fichetransmissionservice.entite.parametrage.Insurance;
import com.galsendevs.fichetransmissionservice.repository.parametrage.InsuranceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InsuranceServiceImpl implements InsuranceService {

    private final InsuranceRepository repository;

    @Override
    public Insurance create(Insurance insurance) {
        if (repository.existsByCode(insurance.getCode())) {
            throw new RuntimeException("Insurance with this code already exists");
        }
        return repository.save(insurance);
    }

    @Override
    public Insurance update(String id, Insurance insurance) {
        Insurance existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Insurance not found"));

        existing.setCode(insurance.getCode());
        existing.setName(insurance.getName());
        existing.setAccountNumber(insurance.getAccountNumber());
        existing.setAccountBranchCode(insurance.getAccountBranchCode());
        existing.setAmount(insurance.getAmount());
        existing.setRate(insurance.getRate());
        existing.setInsuranceFormula(insurance.getInsuranceFormula());

        return repository.save(existing);
    }

    @Override
    public Insurance getById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Insurance not found"));
    }

    @Override
    public List<Insurance> getAll() {
        return repository.findAll();
    }

    @Override
    public void delete(String id) {
        Insurance existing = getById(id);
        repository.delete(existing);
    }
}
