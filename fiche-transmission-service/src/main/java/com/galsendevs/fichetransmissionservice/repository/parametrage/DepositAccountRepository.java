package com.galsendevs.fichetransmissionservice.repository.parametrage;

import com.galsendevs.fichetransmissionservice.entite.parametrage.DepositAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DepositAccountRepository extends JpaRepository<DepositAccount, String> {

    Optional<DepositAccount> findByAccountNumber(String accountNumber);

    boolean existsByAccountNumber(String accountNumber);
}
