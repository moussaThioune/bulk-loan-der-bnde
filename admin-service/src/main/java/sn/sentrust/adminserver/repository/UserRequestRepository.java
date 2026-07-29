package sn.sentrust.adminserver.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sn.sentrust.adminserver.entities.KeycloakUserRequest;
import sn.sentrust.adminserver.entities.User;

@Repository
public interface UserRequestRepository extends JpaRepository<User, String> {


}

