package com.galsendevs.fichetransmissionservice.repository.parametrage;
import com.galsendevs.fichetransmissionservice.entite.parametrage.general.Codification;
import com.galsendevs.fichetransmissionservice.enums.ParamEntity;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CodificationRepository extends JpaRepository<Codification, String> {

    Codification findByEntityAndCodeSib(@NotNull(message = "Entity required") ParamEntity entity, @NotNull(message = "CodeSib is required") String codeSib);
}
