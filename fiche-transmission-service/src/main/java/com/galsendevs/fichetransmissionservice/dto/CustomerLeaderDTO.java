package com.galsendevs.fichetransmissionservice.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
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
