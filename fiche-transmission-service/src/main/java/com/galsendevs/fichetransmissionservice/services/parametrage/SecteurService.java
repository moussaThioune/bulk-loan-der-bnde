package com.galsendevs.fichetransmissionservice.services.parametrage;
import com.galsendevs.fichetransmissionservice.entite.parametrage.general.Secteur;
import com.galsendevs.fichetransmissionservice.repository.parametrage.SecteurRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SecteurService {

    private final SecteurRepository secteurRepository;

    public Secteur create(Secteur secteur){
        return secteurRepository.save(secteur);
    }

    public List<Secteur> getAll(){
        return secteurRepository.findAll();
    }

    public Secteur getById(String id){
        return secteurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Region non trouvée"));
    }

    public Secteur update(String id, Secteur secteur){
        Secteur r = getById(id);
        r.setCode(secteur.getCode());
        r.setLibelle(secteur.getLibelle());
        return secteurRepository.save(r);
    }

    public void delete(String id){
        secteurRepository.deleteById(id);
    }
}