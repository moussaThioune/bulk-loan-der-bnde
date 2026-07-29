package com.galsendevs.fichetransmissionservice.repository;

import com.galsendevs.fichetransmissionservice.entite.loan.LoanInsurance;
import com.galsendevs.fichetransmissionservice.entite.loan.TransmissionFile;
import com.galsendevs.fichetransmissionservice.entite.parametrage.Insurance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanInssuranceRepository extends JpaRepository<LoanInsurance, String> {
    List<LoanInsurance> findAllByTransmissionFile(TransmissionFile transmissionFile);

    LoanInsurance findByTransmissionFileAndInsurance(TransmissionFile transmissionFile, Insurance insurance);
}
