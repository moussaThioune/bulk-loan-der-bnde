package com.galsendevs.fichetransmissionservice.dto.transmissionFile;

import jakarta.persistence.Embeddable;
import lombok.Data;
import java.time.LocalDate;

@Data
@Embeddable
public class CidDTO {
    private LocalDate issueDate;
    private LocalDate expireDate;
    private String type; // ENUM_CID
    private String number;
}

