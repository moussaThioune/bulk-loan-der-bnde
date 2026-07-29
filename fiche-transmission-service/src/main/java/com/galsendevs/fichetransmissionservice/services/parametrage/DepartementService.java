package com.galsendevs.fichetransmissionservice.services.parametrage;

import com.galsendevs.fichetransmissionservice.entite.parametrage.general.Departement;
import com.galsendevs.fichetransmissionservice.repository.parametrage.DepartementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DepartementService {

    private final DepartementRepository departementRepository;

    public Departement create(Departement departement){
        return departementRepository.save(departement);
    }

    public List<Departement> getAll(){
        return departementRepository.findAll();
    }

    public Departement getById(String id){
        return departementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Region non trouvée"));
    }

    public Departement update(String id, Departement departement){
        Departement r = getById(id);
        r.setCode(departement.getCode());
        r.setLibelle(departement.getLibelle());
        return departementRepository.save(r);
    }

    public void delete(String id){
        departementRepository.deleteById(id);
    }
}