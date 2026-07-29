package com.galsendevs.fichetransmissionservice.dto.transmissionFile;

import com.galsendevs.fichetransmissionservice.enums.FundsValidationType;
import jakarta.persistence.Embeddable;
import lombok.Data;

@Data
@Embeddable
public class FundsValidationDTO {
    private String fileTransmissionId;
    private FundsValidationType fundsValidationType;
}

