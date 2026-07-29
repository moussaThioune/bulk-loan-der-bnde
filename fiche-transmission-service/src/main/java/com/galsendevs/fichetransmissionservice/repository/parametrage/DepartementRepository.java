package com.galsendevs.fichetransmissionservice.repository.parametrage;
import com.galsendevs.fichetransmissionservice.entite.parametrage.general.Departement;
import feign.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepartementRepository extends JpaRepository<Departement, String> {

    List<Departement> findByRegionCode(String regionCode);

    List<Departement> findByRegionId(String regionId);

    boolean existsByCode(String code);

    @Query("SELECT d FROM Departement d JOIN FETCH d.region r WHERE r.code = :regionCode")
    List<Departement> findDepartementsByRegionCode(@Param("regionCode") String regionCode);

    Optional<Departement> findByCode(String code);
}
