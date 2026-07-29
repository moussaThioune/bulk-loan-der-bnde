package com.galsendevs.fichetransmissionservice.dto.parametrage;

import lombok.Data;

@Data
public class CreditTypeDocumentResponse {
    private String id;
    private String creditTypeId;
    private String creditTypeCode;
    private String creditTypeLibelle;
    private String documentTypeId;
    private String documentTypeCode;
    private String documentTypeLibelle;
    private Boolean required;
}


