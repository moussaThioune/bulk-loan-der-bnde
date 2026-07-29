package sn.sentrust.adminserver.repository;

import feign.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import sn.sentrust.adminserver.entities.Autorisation;
import sn.sentrust.adminserver.entities.KeycloakUserRequest;
import sn.sentrust.adminserver.entities.Privillege;

import java.util.List;
import java.util.Optional;

@Repository
public interface KeycloakUserRequestRepository extends JpaRepository<KeycloakUserRequest, String> {


}

