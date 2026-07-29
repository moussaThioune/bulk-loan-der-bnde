package com.galsendevs.fichetransmissionservice.dto.partner;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnnulationDTO {
    private String reference;
    private String motif;
    private String reference_der;
}