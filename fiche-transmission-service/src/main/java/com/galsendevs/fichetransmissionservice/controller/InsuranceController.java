package com.galsendevs.fichetransmissionservice.controller;

import com.galsendevs.fichetransmissionservice.entite.parametrage.Insurance;
import com.galsendevs.fichetransmissionservice.services.parametrage.InsuranceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/insurances")
@RequiredArgsConstructor
public class InsuranceController {

    private final InsuranceService service;

    @PostMapping
    public Insurance create(@Valid @RequestBody Insurance insurance) {
        return service.create(insurance);
    }

    @PutMapping("/{id}")
    public Insurance update(@PathVariable String id,
                            @Valid @RequestBody Insurance insurance) {
        return service.update(id, insurance);
    }

    @GetMapping("/{id}")
    public Insurance getById(@PathVariable String id) {
        return service.getById(id);
    }

    @GetMapping
    public List<Insurance> getAll() {
        return service.getAll();
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        service.delete(id);
    }
}
