package com.galsendevs.fichetransmissionservice.repository.parametrage;

import com.galsendevs.fichetransmissionservice.entite.parametrage.Partner;
import feign.Param;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface PartnerRepository extends JpaRepository<Partner, String> {
    Optional<Partner> findByCode(String code);

    boolean existsByCode(String code);

    @Query("""
  select p from Partner p
  where (:code is null or :code = '' or p.code ilike :code)
    and (:baseUrl is null or :baseUrl = '' or p.baseUrl ilike concat('%', :baseUrl, '%'))
    and (
      :q is null or :q = '' or
      p.code ilike concat('%', :q, '%') or
      p.libelle ilike concat('%', :q, '%') or
      p.username ilike concat('%', :q, '%')
    )
""")
    Page<Partner> search(@Param("q") String q,
                         @Param("code") String code,
                         @Param("baseUrl") String baseUrl,
                         Pageable pageable);

    Partner getByCode(String code);
}
