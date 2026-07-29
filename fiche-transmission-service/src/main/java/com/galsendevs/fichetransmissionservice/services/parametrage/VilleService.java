package com.galsendevs.fichetransmissionservice.services.parametrage;
import com.galsendevs.fichetransmissionservice.entite.parametrage.general.Ville;
import com.galsendevs.fichetransmissionservice.repository.parametrage.VilleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class VilleService {

    private final VilleRepository villeRepository;

    public Ville create(Ville ville){
        return villeRepository.save(ville);
    }

    public List<Ville> getAll(){
        return villeRepository.findAll();
    }

    public Ville getById(String id){
        return villeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Region non trouvée"));
    }

    public Ville update(String id, Ville ville){
        Ville r = getById(id);
        r.setCode(ville.getCode());
        r.setLibelle(ville.getLibelle());
        return villeRepository.save(r);
    }

    public void delete(String id){
        villeRepository.deleteById(id);
    }
}