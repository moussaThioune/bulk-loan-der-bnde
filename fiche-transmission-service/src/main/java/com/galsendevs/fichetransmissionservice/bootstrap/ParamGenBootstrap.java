package com.galsendevs.fichetransmissionservice.bootstrap;


import com.galsendevs.fichetransmissionservice.entite.parametrage.general.*;
import com.galsendevs.fichetransmissionservice.enums.ParamGen;
import com.galsendevs.fichetransmissionservice.exception.ApiException;
import com.galsendevs.fichetransmissionservice.repository.parametrage.*;
import com.nimbusds.jose.shaded.gson.JsonArray;
import com.nimbusds.jose.shaded.gson.JsonElement;
import com.nimbusds.jose.shaded.gson.JsonParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class ParamGenBootstrap implements CommandLineRunner {

    private final ParametreGeneralRepository repository;
    private final PaysRepository paysRepository;
    private final RegionRepository regionRepository;
    private final DepartementRepository departementRepository;
    private final VilleRepository villeRepository;
    private final SecteurRepository secteurRepository;
    private final ActiviteRepository activiteRepository;

    @Override
    public void run(String... args) throws Exception {
        for (ParamGen param : ParamGen.values()) {
            if (!repository.existsByCode(param.getCode())) {
                ParametreGeneral entity = new ParametreGeneral();
                entity.setCode(param.getCode());
                entity.setDescription(param.getDescription());
                entity.setValeur(param.getValeur());
                entity.setType(param.getType());
                entity.setContext(param.getContext());
                repository.save(entity);
                log.info("Paramètre bootstrap ajouté : {}", param.getCode());
            }

            initPays();
            initRegion();
            initDepartement();
            initVille();

            initSecteur();
            initSousSecteur();
        }
    }

    private void initPays() throws Exception{
        ClassPathResource resource = new ClassPathResource("data/defaultParams/countries.json");
        if (!resource.exists() || paysRepository.count() > 0) {
            return;
        }

        String json = IOUtils.toString(resource.getInputStream(), StandardCharsets.UTF_8);
        JsonArray jsonArray = JsonParser.parseString(json).getAsJsonArray();
        if (jsonArray.isEmpty()) {
            return;
        }

        System.out.println("HHHH----------------> Chargement liste des pays !");
        for (JsonElement jsonElement : jsonArray) {
            Optional<Pays> paysOptional = paysRepository.findByCode(jsonElement.getAsJsonObject().get("code").getAsString());
            if (paysOptional.isEmpty()) {
                Pays pays = new Pays();
                pays.setCode(jsonElement.getAsJsonObject().get("code").getAsString());
                pays.setCodeNumerique(jsonElement.getAsJsonObject().get("codeNumerique").getAsString());
                pays.setLibelle(jsonElement.getAsJsonObject().get("libelle").getAsString());
                paysRepository.save(pays);
            }
        }
        System.out.println("HHHH--------------> "+jsonArray.size()+" pays chargés avec succès !");
    }

    private void initRegion() throws Exception{
        ClassPathResource resource = new ClassPathResource("data/defaultParams/region.json");
        if (!resource.exists() || regionRepository.count() > 0) {
            return;
        }

        String json = IOUtils.toString(resource.getInputStream(), StandardCharsets.UTF_8);
        JsonArray jsonArray = JsonParser.parseString(json).getAsJsonArray();
        if (jsonArray.isEmpty()) {
            return;
        }

        System.out.println("HHHH----------------> Chargement liste des régions !");
        for (JsonElement jsonElement : jsonArray) {
            Optional<Region> regionOptional = regionRepository.findByCode(jsonElement.getAsJsonObject().get("code").getAsString());
            if (regionOptional.isEmpty()) {
                Optional<Pays> paysOp = paysRepository.findByCode(jsonElement.getAsJsonObject().get("country").getAsString());
                if(paysOp.isEmpty()) {
                    throw new ApiException(HttpStatus.BAD_REQUEST, " Le pays avec le code "+jsonElement.getAsJsonObject().get("country").getAsString()+" n'existe pas");
                }
                Region region = new Region();
                region.setCode(jsonElement.getAsJsonObject().get("code").getAsString());
                region.setLibelle(jsonElement.getAsJsonObject().get("name").getAsString());
                region.setPays(paysOp.get());
                regionRepository.save(region);
            }
        }
        System.out.println("HHHH--------------> "+jsonArray.size()+" régions chargées avec succès !");
    }

    private void initDepartement() throws Exception{
        ClassPathResource resource = new ClassPathResource("data/defaultParams/departement.json");
        if (!resource.exists() || departementRepository.count() > 0) {
            return;
        }

        String json = IOUtils.toString(resource.getInputStream(), StandardCharsets.UTF_8);
        JsonArray jsonArray = JsonParser.parseString(json).getAsJsonArray();
        if (jsonArray.isEmpty()) {
            return;
        }

        System.out.println("HHHH----------------> Chargement liste des départements !");
        for (JsonElement jsonElement : jsonArray) {
            Optional<Departement> departementOptional = departementRepository.findByCode(jsonElement.getAsJsonObject().get("code").getAsString());
            if (departementOptional.isEmpty()) {
                Optional<Region> regionOp = regionRepository.findByCode(jsonElement.getAsJsonObject().get("region").getAsString());
                if(regionOp.isEmpty()) {
                    throw new ApiException(HttpStatus.BAD_REQUEST, " La région avec le code "+jsonElement.getAsJsonObject().get("region").getAsString()+" n'existe pas");
                }
                Departement departement = new Departement();
                departement.setCode(jsonElement.getAsJsonObject().get("code").getAsString());
                departement.setLibelle(jsonElement.getAsJsonObject().get("name").getAsString());
                departement.setRegion(regionOp.get());
                departementRepository.save(departement);
            }
        }
        System.out.println("HHHH--------------> "+jsonArray.size()+" départements chargés avec succès !");
    }

    private void initVille() throws Exception{
        ClassPathResource resource = new ClassPathResource("data/defaultParams/town.json");
        if (!resource.exists() || villeRepository.count() > 0) {
            return;
        }

        String json = IOUtils.toString(resource.getInputStream(), StandardCharsets.UTF_8);
        JsonArray jsonArray = JsonParser.parseString(json).getAsJsonArray();
        if (jsonArray.isEmpty()) {
            return;
        }

        System.out.println("HHHH----------------> Chargement liste des villes !");
        for (JsonElement jsonElement : jsonArray) {
            Optional<Ville> villeOptional = villeRepository.findByCode(jsonElement.getAsJsonObject().get("code").getAsString());
            if (villeOptional.isEmpty()) {
                Optional<Departement> departementOp = departementRepository.findByCode(jsonElement.getAsJsonObject().get("department").getAsString());
                if(departementOp.isEmpty()) {
                    throw new ApiException(HttpStatus.BAD_REQUEST, " Le département avec le code "+jsonElement.getAsJsonObject().get("department").getAsString()+" n'existe pas");
                }
                Ville ville = new Ville();
                ville.setCode(jsonElement.getAsJsonObject().get("code").getAsString());
                ville.setLibelle(jsonElement.getAsJsonObject().get("name").getAsString());
                ville.setDepartement(departementOp.get());
                villeRepository.save(ville);
            }
        }
        System.out.println("HHHH--------------> "+jsonArray.size()+" villes chargées avec succès !");
    }

    private void initSecteur() throws Exception{
        ClassPathResource resource = new ClassPathResource("data/defaultParams/secteur.json");
        if (!resource.exists() || secteurRepository.count() > 0) {
            return;
        }
        String json = IOUtils.toString(resource.getInputStream(), StandardCharsets.UTF_8);
        JsonArray jsonArray = JsonParser.parseString(json).getAsJsonArray();
        if (jsonArray.isEmpty()) {
            return;
        }
        System.out.println("HHHH----------------> Chargement liste des secteurs !");
        for (JsonElement jsonElement : jsonArray) {
            Optional<Secteur> secteurOptional = secteurRepository.findByCode(jsonElement.getAsJsonObject().get("code").getAsString());
            if (secteurOptional.isEmpty()) {
                Secteur secteur = new Secteur();
                secteur.setCode(jsonElement.getAsJsonObject().get("code").getAsString());
                secteur.setLibelle(jsonElement.getAsJsonObject().get("name").getAsString());
                secteurRepository.save(secteur);
            }
        }
        System.out.println("HHHH--------------> "+jsonArray.size()+" secteurs chargés avec succès !");
    }

    private void initSousSecteur() throws Exception{
        ClassPathResource resource = new ClassPathResource("data/defaultParams/sousSecteur.json");
        if (!resource.exists() || activiteRepository.count() > 0) {
            return;
        }

        String json = IOUtils.toString(resource.getInputStream(), StandardCharsets.UTF_8);
        JsonArray jsonArray = JsonParser.parseString(json).getAsJsonArray();
        if (jsonArray.isEmpty()) {
            return;
        }

        System.out.println("HHHH----------------> Chargement liste des sous secteurs (activités) !");
        for (JsonElement jsonElement : jsonArray) {
            Optional<Activite> activiteOptional = activiteRepository.findByCode(jsonElement.getAsJsonObject().get("code").getAsString());
            if (activiteOptional.isEmpty()) {
                Optional<Secteur> secteurOp = secteurRepository.findByCode(jsonElement.getAsJsonObject().get("sector").getAsString());
                if(secteurOp.isEmpty()) {
                    throw new ApiException(HttpStatus.BAD_REQUEST, " Le secteur avec le code "+jsonElement.getAsJsonObject().get("sector").getAsString()+" n'existe pas");
                }
                Activite activite = new Activite();
                activite.setCode(jsonElement.getAsJsonObject().get("code").getAsString());
                activite.setLibelle(jsonElement.getAsJsonObject().get("name").getAsString());
                activite.setSecteur(secteurOp.get());
                activiteRepository.save(activite);
            }
        }
        System.out.println("HHHH--------------> "+jsonArray.size()+" sous secteurs (activités) chargées avec succès !");
    }
}
