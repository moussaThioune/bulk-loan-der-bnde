package sn.sentrust.adminserver.dto;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class UserDTO {

    private String userId;
    private String aliasId;
    private String customerCode;
    private String numeroCompte;
    private String agenceCompte;
    private String displayedName;
    private String username;
    private String valeurAlias;
    private String codeActivite;

    private String accountClass;
    private boolean firstConnexion;
    private String token;
    private String iban;
    private boolean isActivated;
    private LocalDateTime tokenExpiration;

    private Set<RoleDTO> roles = new HashSet<>();
}
