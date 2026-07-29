package sn.sentrust.adminserver.dto;

import lombok.Data;

@Data
public class KeycloakUserDto {
    private String id;
    private String username;
    private String email;
    private Boolean enabled;
    private String firstName;
    private String lastName;
}
