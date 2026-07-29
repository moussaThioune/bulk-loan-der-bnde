package com.galsendevs.fichetransmissionservice.repository;

import com.galsendevs.fichetransmissionservice.entite.loan.Rccm;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RccmRepository extends CrudRepository<Rccm, String> {
}
