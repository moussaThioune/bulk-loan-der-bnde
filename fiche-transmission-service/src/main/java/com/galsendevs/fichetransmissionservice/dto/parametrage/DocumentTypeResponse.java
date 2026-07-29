package com.galsendevs.fichetransmissionservice.dto.parametrage;

import com.galsendevs.fichetransmissionservice.enums.EntiteType;
import lombok.Data;

@Data
public class DocumentTypeResponse {
    private String id;
    private String code;
    private String libelle;
    private EntiteType entite;
    private String extension;
}
