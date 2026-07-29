package com.galsendevs.fichetransmissionservice.repository.parametrage;

import com.galsendevs.fichetransmissionservice.entite.parametrage.CreditType;
import feign.Param;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface CreditTypeRepository extends JpaRepository<CreditType, Long> {
    Optional<CreditType> findByCode(String code);

    boolean existsByCode(String code);

    @Query("""
  select c from CreditType c
  where (:code is null or :code = '' or c.code ilike :code)
    and (
      :q is null or :q = '' or
      c.code ilike concat('%', :q, '%') or
      c.libelle ilike concat('%', :q, '%')
    )
""")
    Page<CreditType> search(@Param("q") String q,
                            @Param("code") String code,
                            Pageable pageable);

    Optional<CreditType> findById(String id);

    CreditType getById(@NotBlank(message = "Loan type id  is required") String partner);

    CreditType getByCode(String code);

    boolean existsById(String id);

    void deleteById(String id);
}
