package com.galsendevs.fichetransmissionservice.controller;

import com.galsendevs.fichetransmissionservice.entite.parametrage.CreditType;
import com.galsendevs.fichetransmissionservice.entite.parametrage.LoanTypeDeposit;
import com.galsendevs.fichetransmissionservice.entite.parametrage.LoanTypeInsurance;
import com.galsendevs.fichetransmissionservice.exception.ApiException;
import com.galsendevs.fichetransmissionservice.repository.parametrage.CreditTypeRepository;
import com.galsendevs.fichetransmissionservice.repository.parametrage.LoanTypeDepositService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loan-type-deposits")
@RequiredArgsConstructor
public class LoanTypeDepositController {

    private final LoanTypeDepositService service;
    private final CreditTypeRepository creditTypeRepository;

    @PostMapping
    public LoanTypeDepositDTO create(@Valid @RequestBody LoanTypeDepositDTO dto) {
        return service.create(dto);
    }

    @PutMapping("/{id}")
    public LoanTypeDepositDTO update(@PathVariable String id,
                                     @Valid @RequestBody LoanTypeDepositDTO dto) {
        return service.update(id, dto);
    }

    @GetMapping("/{id}")
    public LoanTypeDepositDTO getById(@PathVariable String id) {
        return service.getById(id);
    }

    @GetMapping
    public Page<LoanTypeDepositDTO> getAll(
            @PageableDefault(size = 20) Pageable pageable) {
        return service.getAll(pageable);
    }

    @GetMapping("/by-credit-type/{creditTypeId}")
    public List<LoanTypeDeposit> getBycreditType(@PathVariable String creditTypeId) {
        CreditType creditType = creditTypeRepository.findById(creditTypeId).orElseThrow(()-> new ApiException(HttpStatus.BAD_REQUEST, "Credit type not found"));
        return service.getBycreditType(creditType);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        service.delete(id);
    }
}
