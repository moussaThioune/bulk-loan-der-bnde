package com.galsendevs.fichetransmissionservice.repository.parametrage;

import com.galsendevs.fichetransmissionservice.entite.parametrage.general.ParametreGeneral;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ParametreGeneralRepository extends JpaRepository<ParametreGeneral, String> {

    boolean existsByCode(String code);

    List<ParametreGeneral> findAll();

}
