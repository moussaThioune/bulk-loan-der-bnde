package sn.sentrust.adminserver.repository;

import feign.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import sn.sentrust.adminserver.entities.Privillege;

import java.util.List;
import java.util.Optional;

@Repository
public interface PrivillegeRepository extends JpaRepository<Privillege, String> {

    List<Privillege> findByParentPrivillege(Privillege parent);

    List<Privillege> findAllByParentPrivillege(Privillege parentPrivillege);

    List<Privillege> findPrivillegeByParentPrivillegeId(String parentId);
    List<Privillege> findByParentPrivillegeIsNull();

    @Query("SELECT a.privillege FROM Autorisation a WHERE a.roleCode IN :roles")
    List<Privillege> findPrivillegesByRoles(@Param("roles") List<String> roles);

    @Query("SELECT p FROM Privillege p JOIN p.autorisations a WHERE a.roleCode = :roleCode AND p.menu = true ORDER BY p.ordre")
    List<Privillege> findMenuByRoleCode(@Param("roleCode") String roleCode);

    List<Privillege> findByParentPrivillegeId(String parentId);

    List<Privillege> findByMenuTrue();

    Optional<Privillege> findByCode(String code);

}
