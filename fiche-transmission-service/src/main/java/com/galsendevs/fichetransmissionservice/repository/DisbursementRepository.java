package com.galsendevs.fichetransmissionservice.repository;

import com.galsendevs.fichetransmissionservice.entite.loan.Disbursement;
import com.galsendevs.fichetransmissionservice.entite.loan.TransmissionFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DisbursementRepository extends JpaRepository<Disbursement, String> {
    List<Disbursement> findAllByTransmissionFile(TransmissionFile transmissionFile);
}
