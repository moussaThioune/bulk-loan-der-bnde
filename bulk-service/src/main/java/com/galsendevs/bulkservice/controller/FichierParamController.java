package com.galsendevs.bulkservice.controller;

import com.galsendevs.bulkservice.entities.params.FichierParam;
import com.galsendevs.bulkservice.service.FichierParamService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fichier-params")
@RequiredArgsConstructor
public class FichierParamController {

    private final FichierParamService service;

    @GetMapping
    public List<FichierParam> list() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public FichierParam get(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FichierParam create(@RequestBody FichierParam request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public FichierParam update(@PathVariable Long id, @RequestBody FichierParam request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
