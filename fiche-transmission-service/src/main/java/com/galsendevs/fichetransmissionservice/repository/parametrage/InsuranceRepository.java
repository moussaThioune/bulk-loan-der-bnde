package com.galsendevs.fichetransmissionservice.repository.parametrage;

import com.galsendevs.fichetransmissionservice.entite.parametrage.Insurance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InsuranceRepository extends JpaRepository<Insurance, String> {

    Optional<Insurance> findByCode(String code);

    boolean existsByCode(String code);
}
