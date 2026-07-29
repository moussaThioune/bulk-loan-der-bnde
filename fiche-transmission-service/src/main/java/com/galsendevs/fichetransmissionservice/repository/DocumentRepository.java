package com.galsendevs.fichetransmissionservice.repository;

import com.galsendevs.fichetransmissionservice.entite.Document;
import com.galsendevs.fichetransmissionservice.entite.parametrage.DocumentType;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentRepository extends JpaRepository<Document, String> {
    List<Document> findByCustomerCode(String customerCode);

    boolean existsByOpenkmUuid(String openkmUuid);

    Document findByOpenkmUuid(String openkmUuid);

    List<Document> findAllByDocumentTypeAndEntityId(@NotBlank DocumentType documentType, @NotBlank String entityId);

    void deleteByDocumentTypeAndEntityId(@NotBlank DocumentType documentType, @NotBlank String entityId);

    List<Document> findAllByEntityId(@NotBlank String entityId);
}
