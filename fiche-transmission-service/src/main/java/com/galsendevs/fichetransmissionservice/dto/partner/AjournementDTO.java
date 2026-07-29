package com.galsendevs.fichetransmissionservice.dto.partner;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AjournementDTO {
    private String comment;
    private String status;
    private String reference_der;
}