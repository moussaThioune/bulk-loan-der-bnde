package com.galsendevs.fichetransmissionservice.controller.pays;
import com.galsendevs.fichetransmissionservice.entite.parametrage.general.Region;
import com.galsendevs.fichetransmissionservice.entite.parametrage.general.RegionDTO;
import com.galsendevs.fichetransmissionservice.services.parametrage.RegionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/regions")
@Slf4j
public class RegionController {

    private final RegionService regionService;

    @PostMapping
    public Region create(@RequestBody Region region){
        return regionService.create(region);
    }

    @GetMapping
    public List<Region> getAll(){
        return regionService.getAll();
    }

    @GetMapping("/{id}")
    public Region getById(@PathVariable String id){
        return regionService.getById(id);
    }

    @PutMapping("/{id}")
    public Region update(@PathVariable String id, @RequestBody Region region){
        return regionService.update(id, region);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id){
        regionService.delete(id);
    }

    @GetMapping("/by-country/{paysCode}")
    public ResponseEntity<?> getRegionsByCountry(
            @PathVariable String paysCode) {
        try {
            log.info("GET /api/regions/by-country/{}", paysCode);
            List<RegionDTO> regions = regionService.getRegionsByCountry(paysCode);
            return ResponseEntity.ok(regions);

        } catch (RuntimeException e) {
            log.error("Erreur métier getRegionsByCountry : {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "error",     e.getMessage(),
                            "paysCode",  paysCode,
                            "timestamp", OffsetDateTime.now().toString()
                    ));

        } catch (Exception e) {
            log.error("Erreur technique getRegionsByCountry", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur technique : " + e.getMessage()));
        }
    }


}
