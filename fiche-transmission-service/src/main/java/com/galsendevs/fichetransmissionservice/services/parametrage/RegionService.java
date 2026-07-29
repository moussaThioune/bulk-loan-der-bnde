package com.galsendevs.fichetransmissionservice.services.parametrage;
import com.galsendevs.fichetransmissionservice.entite.parametrage.general.Region;
import com.galsendevs.fichetransmissionservice.entite.parametrage.general.RegionDTO;
import com.galsendevs.fichetransmissionservice.repository.parametrage.PaysRepository;
import com.galsendevs.fichetransmissionservice.repository.parametrage.RegionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RegionService {

    private final RegionRepository regionRepository;
    private final PaysRepository paysRepository;

    public Region create(Region region){
        return regionRepository.save(region);
    }

    public List<Region> getAll(){
        return regionRepository.findAll();
    }

    public Region getById(String id){
        return regionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Region non trouvée"));
    }

    public Region update(String id, Region region){
        Region r = getById(id);
        r.setCode(region.getCode());
        r.setLibelle(region.getLibelle());
        return regionRepository.save(r);
    }

    public void delete(String id){
        regionRepository.deleteById(id);
    }


    public List<RegionDTO> getRegionsByCountry(String paysCode) {
        log.info("Récupération des régions pour le pays : {}", paysCode);

        boolean paysExiste = paysRepository.existsByCode(paysCode);
        if (!paysExiste) {
            throw new RuntimeException("Pays introuvable avec le code : " + paysCode);
        }

        List<Region> regions = regionRepository.findByPaysCode(paysCode);

        if (regions.isEmpty()) {
            log.warn("Aucune région trouvée pour le pays : {}", paysCode);
        }

        return regions.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    private RegionDTO toDTO(Region region) {
        return RegionDTO.builder()
                .id(region.getId())
                .code(region.getCode())
                .libelle(region.getLibelle())
                .paysCode(region.getPays() != null ? region.getPays().getCode() : null)
                .paysLibelle(region.getPays() != null ? region.getPays().getLibelle() : null)
                .build();
    }
}