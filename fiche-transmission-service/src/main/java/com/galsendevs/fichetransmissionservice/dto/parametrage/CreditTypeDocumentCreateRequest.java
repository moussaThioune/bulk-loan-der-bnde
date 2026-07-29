package com.galsendevs.fichetransmissionservice.dto.parametrage;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreditTypeDocumentCreateRequest {
    @NotNull
    private String creditTypeId;
    @NotNull
    private String documentTypeId;
    private Boolean required = Boolean.TRUE;
}
