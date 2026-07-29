package com.galsendevs.bulkservice.service;

import com.galsendevs.bulkservice.entities.params.FichierParam;
import com.galsendevs.bulkservice.repository.FichierParamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class FichierParamService {

    private final FichierParamRepository repository;

    @Transactional(readOnly = true)
    public List<FichierParam> findAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public FichierParam findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("FichierParam not found: " + id));
    }

    public FichierParam create(FichierParam entity) {
        entity.setId(null);
        return repository.save(entity);
    }

    public FichierParam update(Long id, FichierParam request) {
        FichierParam entity = findById(id);
        entity.setColumnName(request.getColumnName());
        entity.setOrdre(request.getOrdre());
        entity.setType(request.getType());
        entity.setRequired(request.getRequired());
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}
