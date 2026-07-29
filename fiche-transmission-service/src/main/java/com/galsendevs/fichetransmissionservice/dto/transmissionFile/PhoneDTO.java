package com.galsendevs.fichetransmissionservice.dto.transmissionFile;

import jakarta.persistence.Embeddable;
import lombok.Data;

@Data
@Embeddable
public class PhoneDTO {
    private String phone1;
    private String phone2;
    private String phone3;
}

