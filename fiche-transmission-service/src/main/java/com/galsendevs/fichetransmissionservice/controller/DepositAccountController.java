package com.galsendevs.fichetransmissionservice.controller;

import com.galsendevs.fichetransmissionservice.dto.transmissionFile.DepositAccountDTO;
import com.galsendevs.fichetransmissionservice.services.parametrage.DepositAccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/deposit-accounts")
@RequiredArgsConstructor
public class DepositAccountController {

    private final DepositAccountService service;

    @PostMapping
    public DepositAccountDTO create(@Valid @RequestBody DepositAccountDTO dto) {
        return service.create(dto);
    }

    @PutMapping("/{id}")
    public DepositAccountDTO update(@PathVariable String id, @Valid @RequestBody DepositAccountDTO dto) {
        return service.update(id, dto);
    }

    @GetMapping("/{id}")
    public DepositAccountDTO getById(@PathVariable String id) {
        return service.getById(id);
    }

    /**
     * * Exemple d’appel API: GET /api/deposit-accounts?page=0&size=10&sort=code,asc
     *      * page → numéro de page (0-based)
     *      * size → nombre d’éléments
     *      * sort → champ,asc|desc
     * @param pageable
     * @return
     */
    @GetMapping
    public Page<DepositAccountDTO> getAll(
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return service.getAll(pageable);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        service.delete(id);
    }
}
