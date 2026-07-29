package com.galsendevs.fichetransmissionservice.dto.transmissionFile;

import jakarta.persistence.Embeddable;
import lombok.Data;
import java.time.LocalDate;

@Data
@Embeddable
public class RccmDTO {
    private String issuePlace;
    private LocalDate issueDate;
    private String number;
}

