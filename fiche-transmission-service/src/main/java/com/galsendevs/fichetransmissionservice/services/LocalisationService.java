package com.galsendevs.fichetransmissionservice.services;
import com.galsendevs.fichetransmissionservice.dto.*;
import com.galsendevs.fichetransmissionservice.entite.parametrage.general.*;
import com.galsendevs.fichetransmissionservice.repository.*;
import com.galsendevs.fichetransmissionservice.repository.parametrage.DepartementRepository;
import com.galsendevs.fichetransmissionservice.repository.parametrage.PaysRepository;
import com.galsendevs.fichetransmissionservice.repository.parametrage.RegionRepository;
import com.galsendevs.fichetransmissionservice.repository.parametrage.VilleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LocalisationService {

    private final PaysRepository paysRepository;
    private final RegionRepository regionRepository;
    private final DepartementRepository departementRepository;
    private final VilleRepository villeRepository;


    public List<RegionDTO> getRegionsByCountry(String paysCode) {
        log.info("Récupération régions pour pays : {}", paysCode);

        if (!paysRepository.existsByCode(paysCode)) {
            throw new RuntimeException("Pays introuvable : " + paysCode);
        }

        List<Region> regions = regionRepository.findByPaysCode(paysCode);

        if (regions.isEmpty()) {
            log.warn("Aucune région pour le pays : {}", paysCode);
        }

        return regions.stream().map(this::toRegionDTO).collect(Collectors.toList());
    }

    public List<DepartementDTO> getDepartementsByRegion(String regionCode) {
        log.info("Récupération départements pour région : {}", regionCode);

        if (!regionRepository.existsByCode(regionCode)) {
            throw new RuntimeException("Région introuvable : " + regionCode);
        }

        List<Departement> departements = departementRepository.findByRegionCode(regionCode);

        if (departements.isEmpty()) {
            log.warn("Aucun département pour la région : {}", regionCode);
        }

        return departements.stream().map(this::toDepartementDTO).collect(Collectors.toList());
    }

    // ── Villes par Département ────────────────────────────────────
    public List<VilleDTO> getVillesByDepartement(String departementCode) {
        log.info("Récupération villes pour département : {}", departementCode);

        if (!departementRepository.existsByCode(departementCode)) {
            throw new RuntimeException("Département introuvable : " + departementCode);
        }

        List<Ville> villes = villeRepository.findByDepartementCode(departementCode);

        if (villes.isEmpty()) {
            log.warn("Aucune ville pour le département : {}", departementCode);
        }

        return villes.stream().map(this::toVilleDTO).collect(Collectors.toList());
    }

    // ── Mappers ───────────────────────────────────────────────────
    private RegionDTO toRegionDTO(Region region) {
        return RegionDTO.builder()
                .id(region.getId())
                .code(region.getCode())
                .libelle(region.getLibelle())
                .paysCode(region.getPays() != null ? region.getPays().getCode() : null)
                .paysLibelle(region.getPays() != null ? region.getPays().getLibelle() : null)
                .build();
    }

    private DepartementDTO toDepartementDTO(Departement departement) {
        return DepartementDTO.builder()
                .id(departement.getId())
                .code(departement.getCode())
                .libelle(departement.getLibelle())
                .regionCode(departement.getRegion() != null
                        ? departement.getRegion().getCode() : null)
                .regionLibelle(departement.getRegion() != null
                        ? departement.getRegion().getLibelle() : null)
                .build();
    }

    private VilleDTO toVilleDTO(Ville ville) {
        return VilleDTO.builder()
                .id(ville.getId())
                .code(ville.getCode())
                .libelle(ville.getLibelle())
                .departementCode(ville.getDepartement() != null
                        ? ville.getDepartement().getCode() : null)
                .departementLibelle(ville.getDepartement() != null
                        ? ville.getDepartement().getLibelle() : null)
                .build();
    }
}
