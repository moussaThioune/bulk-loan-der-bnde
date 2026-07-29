package com.galsendevs.fichetransmissionservice.controller.pays;
import com.galsendevs.fichetransmissionservice.entite.parametrage.general.Secteur;
import com.galsendevs.fichetransmissionservice.services.parametrage.SecteurService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/secteurs")
@Slf4j
public class SecteurController {

    private final SecteurService secteurService;

    @PostMapping
    public Secteur create(@RequestBody Secteur secteur){
        return secteurService.create(secteur);
    }

    @GetMapping
    public List<Secteur> getAll(){
        return secteurService.getAll();
    }

    @GetMapping("/{id}")
    public Secteur getById(@PathVariable String id){
        return secteurService.getById(id);
    }

    @PutMapping("/{id}")
    public Secteur update(@PathVariable String id, @RequestBody Secteur secteur){
        return secteurService.update(id, secteur);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id){
        secteurService.delete(id);
    }
}
