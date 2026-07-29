package com.galsendevs.fichetransmissionservice.controller.pays;
import com.galsendevs.fichetransmissionservice.entite.parametrage.general.ActiviteDTO;
import com.galsendevs.fichetransmissionservice.services.parametrage.ActiviteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/activites")
@RequiredArgsConstructor
@Slf4j
public class ActiviteController {

    private final ActiviteService activiteService;

    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ActiviteDTO.Response> create(
            @Valid @RequestBody ActiviteDTO.Request request) {

        log.info("Requête création activité - code={}", request.getCode());
        ActiviteDTO.Response response = activiteService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ActiviteDTO.Response>> getAll() {

        log.info("Requête liste toutes les activités");
        return ResponseEntity.ok(activiteService.getAll());
    }

    @GetMapping(
            value = "/{id}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ActiviteDTO.Response> getById(@PathVariable String id) {

        log.info("Requête activité par id - id={}", id);
        return ResponseEntity.ok(activiteService.getById(id));
    }


    @GetMapping(
            value = "/secteur/{secteurCode}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<List<ActiviteDTO.Response>> getBySecteur(
            @PathVariable String secteurCode) {

        log.info("Requête activités par secteur - secteurCode={}", secteurCode);
        return ResponseEntity.ok(activiteService.getBySecteur(secteurCode));
    }


    @PutMapping(
            value = "/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<ActiviteDTO.Response> update(
            @PathVariable String id,
            @Valid @RequestBody ActiviteDTO.Request request) {

        log.info("Requête mise à jour activité - id={}", id);
        return ResponseEntity.ok(activiteService.update(id, request));
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {

        log.info("Requête suppression activité - id={}", id);
        activiteService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
