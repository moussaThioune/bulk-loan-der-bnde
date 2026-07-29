package com.galsendevs.fichetransmissionservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreateCompteResultDTO {
    private String numeroCompte;
    private String agenceCompte;
    private String designation;
    private String iban;
    private String title;
    private Integer statusCode;
    private String message;
    private Boolean accountIsCreated;
}

