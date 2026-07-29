package com.galsendevs.fichetransmissionservice.services.parametrage;
import com.galsendevs.fichetransmissionservice.entite.parametrage.general.Pays;
import com.galsendevs.fichetransmissionservice.repository.parametrage.PaysRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaysService {

    private final PaysRepository paysRepository;

    public Pays create(Pays region){
        return paysRepository.save(region);
    }

    public List<Pays> getAll(){
        return paysRepository.findAll();
    }

    public Pays getById(String id){
        return paysRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Region non trouvée"));
    }

    public Pays update(String id, Pays pays){
        Pays r = getById(id);
        r.setCode(pays.getCode());
        r.setLibelle(pays.getLibelle());
        return paysRepository.save(r);
    }

    public void delete(String id){
        paysRepository.deleteById(id);
    }
}