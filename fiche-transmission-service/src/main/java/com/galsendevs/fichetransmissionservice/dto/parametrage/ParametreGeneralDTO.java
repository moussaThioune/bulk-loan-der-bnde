package com.galsendevs.fichetransmissionservice.dto.parametrage;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParametreGeneralDTO {

    private String code;
    private String description;
    private String valeur;
    private String type;

}
