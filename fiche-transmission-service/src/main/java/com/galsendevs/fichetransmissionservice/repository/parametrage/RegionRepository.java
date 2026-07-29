package com.galsendevs.fichetransmissionservice.repository.parametrage;
import com.galsendevs.fichetransmissionservice.entite.parametrage.general.Region;
import feign.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RegionRepository extends JpaRepository<Region, String> {
    List<Region> findByPaysCode(String paysCode);

    List<Region> findByPaysId(String paysId);

    @Query("SELECT r FROM Region r JOIN FETCH r.pays p WHERE p.code = :paysCode")
    List<Region> findRegionsByPaysCode(@Param("paysCode") String paysCode);

    boolean existsByCode(String code);

    Optional<Region> findByCode(String code);
}
