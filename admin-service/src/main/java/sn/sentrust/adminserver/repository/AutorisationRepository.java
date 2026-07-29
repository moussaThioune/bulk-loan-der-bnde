package sn.sentrust.adminserver.repository;

import feign.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import sn.sentrust.adminserver.entities.Autorisation;
import sn.sentrust.adminserver.entities.Privillege;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface AutorisationRepository extends JpaRepository<Autorisation, String> {
    List<Autorisation> findAllByRoleCode(String roleCode);

    Optional<Autorisation> findByRoleCodeAndPrivillege_Code(String roleCode, String privillegeCode);

    List<Autorisation> findAllByRoleCodeIn(List<String> roles);

    List<Autorisation> findAllByPrivillegeInAndRoleCodeIn(List<Privillege> privillegeList, List<String> roles);

    List<Autorisation> findByRoleCode(String roleCode);
    Autorisation findByRoleCodeAndPrivillege(String roleCode, Privillege privillege);
    @Query("SELECT a.privillege FROM Autorisation a WHERE a.roleCode IN :roles")
    List<Privillege> findPrivillegesByRoles(@Param("roles") List<String> roles);

    List<Autorisation> findByRoleCodeIn(List<String> roleCodes);

    boolean existsByRoleCodeAndPrivillegeCode(String roleCode, String privilegeCode);

    Optional<Autorisation> findByRoleCodeAndPrivillegeId(String roleCode, String privilegeId);

    void deleteByRoleCode(String roleCode);
}
