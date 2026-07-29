package sn.sentrust.adminserver.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class KeycloakTokenResponseDTO {
    private String access_token;
    private String refresh_token;
    private String token_type;
    private long expires_in;
}
