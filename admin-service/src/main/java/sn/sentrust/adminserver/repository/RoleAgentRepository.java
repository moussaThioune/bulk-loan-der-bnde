package sn.sentrust.adminserver.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import sn.sentrust.adminserver.entities.Privillege;
import sn.sentrust.adminserver.entities.RoleAgent;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoleAgentRepository extends JpaRepository<RoleAgent, String> {

    @Query("SELECT r FROM RoleAgent r")
    List<RoleAgent> getAllRolesAgents();
    Optional<RoleAgent> findByRoleCode(String roleCode);

}

