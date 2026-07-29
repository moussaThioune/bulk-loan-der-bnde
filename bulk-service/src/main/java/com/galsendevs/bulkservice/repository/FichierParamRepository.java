package com.galsendevs.bulkservice.repository;

import com.galsendevs.bulkservice.entities.params.FichierParam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FichierParamRepository extends JpaRepository<FichierParam, Long> {
}
