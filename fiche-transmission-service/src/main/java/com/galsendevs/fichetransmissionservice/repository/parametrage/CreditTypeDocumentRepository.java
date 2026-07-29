package com.galsendevs.fichetransmissionservice.repository.parametrage;

import com.galsendevs.fichetransmissionservice.entite.parametrage.CreditType;
import com.galsendevs.fichetransmissionservice.entite.parametrage.CreditTypeDocument;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CreditTypeDocumentRepository extends JpaRepository<CreditTypeDocument, Long> {
    boolean existsByCreditType_IdAndDocumentType_Id(String creditTypeId, String documentTypeId);

    List<CreditTypeDocument> findByCreditType_Id(String creditTypeId);

    void deleteByCreditType_IdAndDocumentType_Id(String creditTypeId, String documentTypeId);

    List<CreditTypeDocument> findAllByCreditTypeAndRequired(CreditType creditType, Boolean required);

    List<CreditTypeDocument> findAllByCreditType(CreditType creditType);
}
