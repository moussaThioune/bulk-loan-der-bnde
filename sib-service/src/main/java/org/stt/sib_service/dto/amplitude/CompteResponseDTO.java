package org.stt.sib_service.dto.amplitude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class CompteResponseDTO {
    private String account;
    private String iban;
    private String branchCode;
}
