package com.galsendevs.fichetransmissionservice.controller.pays;
import com.galsendevs.fichetransmissionservice.entite.parametrage.general.Codification;
import com.galsendevs.fichetransmissionservice.services.parametrage.CodificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/codifications")
@RequiredArgsConstructor
public class CodificationController {

    private final CodificationService codificationService;

    @PostMapping
    public Codification create(@RequestBody Codification codification) {
        return codificationService.create(codification);
    }

    @GetMapping
    public List<Codification> getAll() {
        return codificationService.getAll();
    }

    @GetMapping("/{id}")
    public Codification getById(@PathVariable String id) {
        return codificationService.getById(id);
    }

    @PutMapping("/{id}")
    public Codification update(@PathVariable String id, @RequestBody Codification codification) {
        return codificationService.update(id, codification);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        codificationService.delete(id);
    }
}
