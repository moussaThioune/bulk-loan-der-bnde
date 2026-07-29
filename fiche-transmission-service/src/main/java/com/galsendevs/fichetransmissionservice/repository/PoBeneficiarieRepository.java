package com.galsendevs.fichetransmissionservice.repository;

import com.galsendevs.fichetransmissionservice.entite.loan.PaymentOrder;
import com.galsendevs.fichetransmissionservice.entite.loan.PoBeneficiarie;
import com.galsendevs.fichetransmissionservice.entite.loan.TransmissionFile;
import feign.Param;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface PoBeneficiarieRepository extends CrudRepository<PoBeneficiarie, String> {
    List<PoBeneficiarie> findAllByTransmissionFile(@NotBlank TransmissionFile transmissionFile);

    List<PoBeneficiarie> findByPaymentOrderOrderByDateCreationAsc(PaymentOrder paymentOrder);

    @Query("SELECT SUM(p.amountToBeDisbursed) " +
            "FROM PoBeneficiarie p " +
            "WHERE p.transmissionFile = :transmissionFile")
    BigDecimal sumAmountToBeDisbursed(@Param("transmissionFile") TransmissionFile transmissionFile);
}
