package org.stt.sib_service.dto.amplitude;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Builder
@Setter
public class CustomerLeaderDTO {

    private String leaderCode;
    private String leaderPosition;
    private String lastName;
    private String firstName;
    private String nationalityCode;
    private String nationalityDesignation;
    private String telephone;
    private String dateNaissance;
    private String paysNaissance;
    private String villeNaissance;
    private String typePiece;
    private String numeroPiece;
    private String paysResidence;
    private String genre;
}
