package com.galsendevs.fichetransmissionservice.repository;

import com.galsendevs.fichetransmissionservice.entite.loan.LoanDeposit;
import com.galsendevs.fichetransmissionservice.entite.loan.TransmissionFile;
import com.galsendevs.fichetransmissionservice.entite.parametrage.DepositAccount;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanDepositRepository extends JpaRepository<LoanDeposit, String> {

    LoanDeposit findByTransmissionFileAndDepositAccount(TransmissionFile transmissionFile, DepositAccount depositAccount);


    Page<LoanDeposit> findAllByTransmissionFile(TransmissionFile transmissionFile, Pageable pageable);
}
