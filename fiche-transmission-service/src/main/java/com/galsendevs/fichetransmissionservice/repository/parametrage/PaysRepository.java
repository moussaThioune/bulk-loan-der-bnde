package com.galsendevs.fichetransmissionservice.repository.parametrage;
import com.galsendevs.fichetransmissionservice.entite.parametrage.general.Pays;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PaysRepository extends JpaRepository<Pays, String> {
    boolean existsByCode(String code);

    java.util.Optional<Pays> findByCode(String code);

}
