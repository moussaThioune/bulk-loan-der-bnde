package com.galsendevs.fichetransmissionservice.controller.pays;
import com.galsendevs.fichetransmissionservice.dto.DepartementDTO;
import com.galsendevs.fichetransmissionservice.dto.VilleDTO;
import com.galsendevs.fichetransmissionservice.entite.parametrage.general.RegionDTO;
import com.galsendevs.fichetransmissionservice.services.LocalisationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/localisation")
@RequiredArgsConstructor
@Slf4j
public class LocalisationController {

    private final LocalisationService localisationService;

    @GetMapping(
            value = "/pays/{paysCode}/regions",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<List<RegionDTO>> getRegionsByCountry(
            @PathVariable String paysCode) {

        log.info("Requête régions par pays - paysCode={}", paysCode);

        List<RegionDTO> regions = localisationService.getRegionsByCountry(paysCode);
        return ResponseEntity.ok(regions);
    }

    @GetMapping(
            value = "/regions/{regionCode}/departements",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<List<DepartementDTO>> getDepartementsByRegion(
            @PathVariable String regionCode) {

        log.info("Requête départements par région - regionCode={}", regionCode);

        List<DepartementDTO> departements = localisationService.getDepartementsByRegion(regionCode);
        return ResponseEntity.ok(departements);
    }


    @GetMapping(
            value = "/departements/{departementCode}/villes",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<List<VilleDTO>> getVillesByDepartement(
            @PathVariable String departementCode) {

        log.info("Requête villes par département - departementCode={}", departementCode);

        List<VilleDTO> villes = localisationService.getVillesByDepartement(departementCode);
        return ResponseEntity.ok(villes);
    }
}