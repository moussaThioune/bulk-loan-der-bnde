package com.galsendevs.fichetransmissionservice.dto.parametrage;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParametreContextDTO {

    private String context;
    private List<ParametreGeneralDTO> parametres;

}
