package com.galsendevs.fichetransmissionservice.repository;

import com.galsendevs.fichetransmissionservice.dto.PaymentOrderSearchDto;
import com.galsendevs.fichetransmissionservice.entite.loan.PaymentOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;

@Repository
public interface PaymentOrderRepository extends CrudRepository<PaymentOrder, String>, JpaSpecificationExecutor<PaymentOrder> {
    Page<PaymentOrder> findAll(Pageable pageable);

    @Query("""
    SELECT new com.galsendevs.fichetransmissionservice.dto.PaymentOrderSearchDto(
        p.id,
        p.date,
        p.numero,
        p.amount,
        p.accountNumber,
        p.partnerCode,
        p.dateCreation
    )
    FROM PaymentOrder p
    WHERE
        (:numero IS NULL OR p.numero LIKE %:numero%)
        AND (:accountNumber IS NULL OR p.accountNumber LIKE %:accountNumber%)
        AND (:partnerCode IS NULL OR p.partnerCode LIKE %:partnerCode%)
        AND (:minAmount IS NULL OR p.amount >= :minAmount)
        AND (:maxAmount IS NULL OR p.amount <= :maxAmount)
        AND (:startDate IS NULL OR p.date >= :startDate)
        AND (:endDate IS NULL OR p.date <= :endDate)
""")
    Page<PaymentOrderSearchDto> search(
            @Param("numero") String numero,
            @Param("accountNumber") String accountNumber,
            @Param("partnerCode") String partnerCode,
            @Param("minAmount") BigDecimal minAmount,
            @Param("maxAmount") BigDecimal maxAmount,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable);
}
