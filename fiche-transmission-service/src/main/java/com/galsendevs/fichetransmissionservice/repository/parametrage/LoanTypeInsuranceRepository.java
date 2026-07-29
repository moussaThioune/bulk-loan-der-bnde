package com.galsendevs.fichetransmissionservice.repository.parametrage;

import com.galsendevs.fichetransmissionservice.entite.parametrage.CreditType;
import com.galsendevs.fichetransmissionservice.entite.parametrage.LoanTypeInsurance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanTypeInsuranceRepository extends JpaRepository<LoanTypeInsurance, String> {

    List<LoanTypeInsurance> findByCreditTypeId(String creditTypeId);

    List<LoanTypeInsurance> findByInsuranceId(String insuranceId);

    List<LoanTypeInsurance> findAllByCreditType(CreditType creditType);
}
