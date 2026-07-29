package sn.sentrust.adminserver.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class KeycloakUserRequestDTO {
    private String username;
    private String email;
    private String password;
   // private String role;
}
