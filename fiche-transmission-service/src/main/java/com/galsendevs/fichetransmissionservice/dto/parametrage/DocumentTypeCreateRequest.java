package com.galsendevs.fichetransmissionservice.dto.parametrage;

import com.galsendevs.fichetransmissionservice.enums.EntiteType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DocumentTypeCreateRequest {
    @NotBlank
    private String code;
    @NotBlank
    private String libelle;
    @NotNull
    private EntiteType entite;
    @NotBlank
    private String extension;
}
