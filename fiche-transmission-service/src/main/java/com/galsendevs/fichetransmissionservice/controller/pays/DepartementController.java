package com.galsendevs.fichetransmissionservice.controller.pays;
import com.galsendevs.fichetransmissionservice.entite.parametrage.general.Departement;
import com.galsendevs.fichetransmissionservice.services.parametrage.DepartementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/departements")
@Slf4j
public class DepartementController {

    private final DepartementService departementService;

    @PostMapping
    public Departement create(@RequestBody Departement departement){
        return departementService.create(departement);
    }

    @GetMapping
    public List<Departement> getAll(){
        return departementService.getAll();
    }

    @GetMapping("/{id}")
    public Departement getById(@PathVariable String id){
        return departementService.getById(id);
    }

    @PutMapping("/{id}")
    public Departement update(@PathVariable String id, @RequestBody Departement departement){
        return departementService.update(id, departement);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id){
        departementService.delete(id);
    }
}
