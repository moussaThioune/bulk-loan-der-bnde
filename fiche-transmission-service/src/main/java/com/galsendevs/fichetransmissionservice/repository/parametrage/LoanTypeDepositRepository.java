package com.galsendevs.fichetransmissionservice.repository.parametrage;

import com.galsendevs.fichetransmissionservice.entite.parametrage.CreditType;
import com.galsendevs.fichetransmissionservice.entite.parametrage.LoanTypeDeposit;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanTypeDepositRepository extends JpaRepository<LoanTypeDeposit, String> {
    List<LoanTypeDeposit> findAllByCreditType(@NotNull(message = "creditType is required") CreditType creditType);
}