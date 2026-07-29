package com.galsendevs.fichetransmissionservice.controller;


import com.galsendevs.fichetransmissionservice.dto.transmissionFile.AccountTypeDTO;
import com.galsendevs.fichetransmissionservice.services.parametrage.AccountTypeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/account-types")
@RequiredArgsConstructor
public class AccountTypeController {

    private final AccountTypeService service;

    @PostMapping
    public AccountTypeDTO create(@Valid  @RequestBody AccountTypeDTO dto) {
        return service.create(dto);
    }

    @PutMapping("/{id}")
    public AccountTypeDTO update(@PathVariable String id, @Valid @RequestBody AccountTypeDTO dto) {
        return service.update(id, dto);
    }

    @GetMapping("/{id}")
    public AccountTypeDTO getById(@PathVariable String id) {
        return service.getById(id);
    }

    /**
     * Exemple d’appel API: GET /api/account-types?page=0&size=10&sort=code,asc
     * page → numéro de page (0-based)
     * size → nombre d’éléments
     * sort → champ,asc|desc
     * @param pageable
     * @return
     */
    @GetMapping
    public Page<AccountTypeDTO> getAll(@PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return service.getAll(pageable);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        service.delete(id);
    }
}