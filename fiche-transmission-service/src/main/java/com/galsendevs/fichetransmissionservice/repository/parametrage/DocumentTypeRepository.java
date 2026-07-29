package com.galsendevs.fichetransmissionservice.repository.parametrage;

import com.galsendevs.fichetransmissionservice.entite.parametrage.CreditType;
import com.galsendevs.fichetransmissionservice.entite.parametrage.DocumentType;
import com.galsendevs.fichetransmissionservice.enums.EntiteType;
import feign.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface DocumentTypeRepository extends JpaRepository<DocumentType, Long> {
    Optional<DocumentType> findByCode(String code);

    boolean existsByCode(String code);

    @Query("""
  select d from DocumentType d
  where (:code is null or :code = '' or d.code ilike :code)
    and (:entite is null or d.entite = :entite)
    and (:extension is null or :extension = '' or d.extension ilike :extension)
    and (
      :q is null or :q = '' or
      d.code ilike concat('%', :q, '%') or
      d.libelle ilike concat('%', :q, '%')
    )
""")
    Page<DocumentType> search(@Param("q") String q,
                              @Param("code") String code,
                              @Param("entite") EntiteType entite,
                              @Param("extension") String extension,
                              Pageable pageable);

    Optional<DocumentType> findById(String id);

    boolean existsById(String id);

    void deleteById(String id);
}

