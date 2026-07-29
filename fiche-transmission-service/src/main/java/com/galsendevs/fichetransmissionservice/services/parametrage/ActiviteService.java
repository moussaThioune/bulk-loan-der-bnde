package com.galsendevs.fichetransmissionservice.services.parametrage;
import com.galsendevs.fichetransmissionservice.entite.parametrage.general.Activite;
import com.galsendevs.fichetransmissionservice.entite.parametrage.general.ActiviteDTO;
import com.galsendevs.fichetransmissionservice.entite.parametrage.general.Secteur;
import com.galsendevs.fichetransmissionservice.repository.parametrage.ActiviteRepository;
import com.galsendevs.fichetransmissionservice.repository.parametrage.SecteurRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ActiviteService {

    private final ActiviteRepository activiteRepository;
    private final SecteurRepository secteurRepository;


    @Transactional
    public ActiviteDTO.Response create(ActiviteDTO.Request request) {
        log.info("Création activité : code={}, secteur={}", request.getCode(), request.getSecteurCode());

        if (activiteRepository.existsByCode(request.getCode())) {
            throw new RuntimeException("Une activité avec le code '"
                    + request.getCode() + "' existe déjà");
        }

        Secteur secteur = secteurRepository.findByCode(request.getSecteurCode())
                .orElseThrow(() -> new RuntimeException(
                        "Secteur introuvable : " + request.getSecteurCode()));

        Activite activite = Activite.builder()
                .code(request.getCode())
                .libelle(request.getLibelle())
                .secteur(secteur)
                .build();

        Activite saved = activiteRepository.save(activite);
        log.info("Activité créée : id={}", saved.getId());

        return toResponse(saved);
    }

    public List<ActiviteDTO.Response> getAll() {
        log.info("Récupération de toutes les activités");
        return activiteRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }


    public ActiviteDTO.Response getById(String id) {
        log.info("Récupération activité : id={}", id);
        Activite activite = activiteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Activité introuvable : " + id));
        return toResponse(activite);
    }

    public List<ActiviteDTO.Response> getBySecteur(String secteurCode) {
        log.info("Récupération activités par secteur : secteurCode={}", secteurCode);

        if (!secteurRepository.existsByCode(secteurCode)) {
            throw new RuntimeException("Secteur introuvable : " + secteurCode);
        }

        return activiteRepository.findBySecteurCode(secteurCode)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public ActiviteDTO.Response update(String id, ActiviteDTO.Request request) {
        log.info("Mise à jour activité : id={}", id);

        Activite activite = activiteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Activité introuvable : " + id));

        if (!activite.getCode().equals(request.getCode())
                && activiteRepository.existsByCode(request.getCode())) {
            throw new RuntimeException("Une activité avec le code '"
                    + request.getCode() + "' existe déjà");
        }

        Secteur secteur = secteurRepository.findByCode(request.getSecteurCode())
                .orElseThrow(() -> new RuntimeException(
                        "Secteur introuvable : " + request.getSecteurCode()));

        activite.setCode(request.getCode());
        activite.setLibelle(request.getLibelle());
        activite.setSecteur(secteur);

        Activite updated = activiteRepository.save(activite);
        log.info("Activité mise à jour : id={}", updated.getId());

        return toResponse(updated);
    }

    @Transactional
    public void delete(String id) {
        log.info("Suppression activité : id={}", id);

        if (!activiteRepository.existsById(id)) {
            throw new RuntimeException("Activité introuvable : " + id);
        }

        activiteRepository.deleteById(id);
        log.info("Activité supprimée : id={}", id);
    }

    private ActiviteDTO.Response toResponse(Activite activite) {
        return ActiviteDTO.Response.builder()
                .id(activite.getId())
                .code(activite.getCode())
                .libelle(activite.getLibelle())
                .secteurId(activite.getSecteur() != null ? activite.getSecteur().getId() : null)
                .secteurCode(activite.getSecteur() != null ? activite.getSecteur().getCode() : null)
                .secteurLibelle(activite.getSecteur() != null ? activite.getSecteur().getLibelle() : null)
                .build();
    }
}
