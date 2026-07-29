package com.galsendevs.fichetransmissionservice.services.parametrage;

import com.galsendevs.fichetransmissionservice.dto.parametrage.LoanTypeInsuranceDTO;
import com.galsendevs.fichetransmissionservice.entite.parametrage.LoanTypeInsurance;

import java.util.List;

public interface LoanTypeInsuranceService {

    LoanTypeInsurance create(LoanTypeInsuranceDTO loanTypeInsuranceDTO);

    LoanTypeInsurance update(String id, String creditTypeId, String insuranceId, LoanTypeInsurance entity);

    LoanTypeInsurance getById(String id);

    List<LoanTypeInsurance> getAll();

    List<LoanTypeInsurance> getByCreditType(String creditTypeId);

    List<LoanTypeInsurance> getByInsurance(String insuranceId);

    void delete(String id);
}