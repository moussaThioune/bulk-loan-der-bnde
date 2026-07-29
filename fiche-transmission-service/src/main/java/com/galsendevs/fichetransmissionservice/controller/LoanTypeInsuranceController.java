package com.galsendevs.fichetransmissionservice.controller;

import com.galsendevs.fichetransmissionservice.dto.parametrage.LoanTypeInsuranceDTO;
import com.galsendevs.fichetransmissionservice.entite.parametrage.LoanTypeInsurance;
import com.galsendevs.fichetransmissionservice.services.parametrage.LoanTypeInsuranceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loan-type-insurances")
@RequiredArgsConstructor
public class LoanTypeInsuranceController {

    private final LoanTypeInsuranceService service;

    @PostMapping
    public LoanTypeInsurance create(@RequestBody LoanTypeInsuranceDTO loanTypeInsuranceDTO) {
        return service.create(loanTypeInsuranceDTO);
    }

    @PutMapping("/{id}")
    public LoanTypeInsurance update(@PathVariable String id,
                                    @RequestParam String creditTypeId,
                                    @RequestParam String insuranceId,
                                    @RequestBody LoanTypeInsurance entity) {
        return service.update(id, creditTypeId, insuranceId, entity);
    }

    @GetMapping("/{id}")
    public LoanTypeInsurance getById(@PathVariable String id) {
        return service.getById(id);
    }

    @GetMapping
    public List<LoanTypeInsurance> getAll() {
        return service.getAll();
    }

    @GetMapping("/by-credit-type/{creditTypeId}")
    public List<LoanTypeInsurance> getByCreditType(@PathVariable String creditTypeId) {
        return service.getByCreditType(creditTypeId);
    }

    @GetMapping("/by-insurance/{insuranceId}")
    public List<LoanTypeInsurance> getByInsurance(@PathVariable String insuranceId) {
        return service.getByInsurance(insuranceId);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        service.delete(id);
    }
}
