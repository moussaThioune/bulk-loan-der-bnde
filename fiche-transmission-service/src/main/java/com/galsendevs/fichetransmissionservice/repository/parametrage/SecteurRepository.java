package com.galsendevs.fichetransmissionservice.repository.parametrage;
import com.galsendevs.fichetransmissionservice.entite.parametrage.general.Secteur;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SecteurRepository extends JpaRepository<Secteur, String> {

    Optional<Secteur> findByCode(@NotBlank(message = "Le code secteur est obligatoire") String secteurCode);

    boolean existsByCode(String secteurCode);
}
