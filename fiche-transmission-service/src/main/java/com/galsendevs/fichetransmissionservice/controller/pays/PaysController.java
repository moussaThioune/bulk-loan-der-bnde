package com.galsendevs.fichetransmissionservice.controller.pays;

import com.galsendevs.fichetransmissionservice.entite.parametrage.general.Pays;
import com.galsendevs.fichetransmissionservice.services.parametrage.PaysService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/pays")
@Slf4j
public class PaysController {

    private final PaysService regionService;

    @PostMapping
    public Pays create(@RequestBody Pays pays){
        return regionService.create(pays);
    }

    @GetMapping
    public List<Pays> getAll(){
        return regionService.getAll();
    }

    @GetMapping("/{id}")
    public Pays getById(@PathVariable String id){
        return regionService.getById(id);
    }

    @PutMapping("/{id}")
    public Pays update(@PathVariable String id, @RequestBody Pays pays){
        return regionService.update(id, pays);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id){
        regionService.delete(id);
    }
}
