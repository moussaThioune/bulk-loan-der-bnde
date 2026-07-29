package com.galsendevs.fichetransmissionservice.controller.pays;
import com.galsendevs.fichetransmissionservice.entite.parametrage.general.Ville;
import com.galsendevs.fichetransmissionservice.services.parametrage.VilleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/villes")
@Slf4j
public class VilleController {

    private final VilleService villeService;

    @PostMapping
    public Ville create(@RequestBody Ville ville){
        return villeService.create(ville);
    }

    @GetMapping
    public List<Ville> getAll(){
        return villeService.getAll();
    }

    @GetMapping("/{id}")
    public Ville getById(@PathVariable String id){
        return villeService.getById(id);
    }

    @PutMapping("/{id}")
    public Ville update(@PathVariable String id, @RequestBody Ville ville){
        return villeService.update(id, ville);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id){
        villeService.delete(id);
    }
}
