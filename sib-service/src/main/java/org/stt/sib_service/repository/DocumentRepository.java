package org.stt.sib_service.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.stt.sib_service.entities.Document;

import java.util.List;


@Repository
public interface DocumentRepository extends JpaRepository<Document, String> {

    List<Document> findByReference(String reference);

    boolean existsByOpenkmUuid(String openkmUuid);

    Document findByOpenkmUuid(String openkmUuid);
}