package com.galsendevs.fichetransmissionservice.repository;

import com.galsendevs.fichetransmissionservice.entite.loan.TransmissionFile;
import com.galsendevs.fichetransmissionservice.entite.parametrage.Partner;
import com.galsendevs.fichetransmissionservice.enums.FileStatus;
import feign.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransmissionFileRepository extends JpaRepository<TransmissionFile, String>, JpaSpecificationExecutor<TransmissionFile> {

    @Query("select max(t.partenerReference) from TransmissionFile t where t.customerCode = :customerCode")
    String maxReference(@Param("customerCode") String customerCode);
    Page<TransmissionFile> findAll(Pageable pageable);

    TransmissionFile findByPartenerReference(String partenerReference);
}
