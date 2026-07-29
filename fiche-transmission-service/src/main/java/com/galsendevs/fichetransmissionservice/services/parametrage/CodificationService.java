package com.galsendevs.fichetransmissionservice.services.parametrage;
import com.galsendevs.fichetransmissionservice.entite.parametrage.general.Codification;
import com.galsendevs.fichetransmissionservice.repository.parametrage.CodificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CodificationService {

    private final CodificationRepository codificationRepository;

    public Codification create(Codification codification) {
        return codificationRepository.save(codification);
    }

    public List<Codification> getAll() {
        return codificationRepository.findAll();
    }

    public Codification getById(String id) {
        return codificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Codification introuvable"));
    }

    public Codification update(String id, Codification codification) {
        Codification existing = getById(id);
        existing.setCode(codification.getCode());
        existing.setCodeSib(codification.getCodeSib());
        existing.setCodePartener(codification.getCodePartener());
        existing.setEntity(codification.getEntity());
        existing.setPartner(codification.getPartner());

        return codificationRepository.save(existing);
    }

    public void delete(String id) {
        codificationRepository.deleteById(id);
    }


}