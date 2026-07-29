package com.galsendevs.fichetransmissionservice.repository.parametrage;
import com.galsendevs.fichetransmissionservice.entite.parametrage.general.Ville;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VilleRepository extends JpaRepository<Ville, String> {

    List<Ville> findByDepartementCode(String departementCode);

    List<Ville> findByDepartementId(String departementId);

    boolean existsByCode(String code);

    @Query("SELECT v FROM Ville v JOIN FETCH v.departement d WHERE d.code = :departementCode")
    List<Ville> findVillesByDepartementCode(@Param("departementCode") String departementCode);

    Optional<Ville> findByCode(String code);
}