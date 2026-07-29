package org.stt.sib_service.dto.amplitude;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CustomerDetailRequestDTO {
    private String customerCode;

    private String typeCompte;

    private String customerTypePi;

    private String numeroCompte;

    private String agenceCompte;

    private boolean preConfirmation;

    private String  typeAlias;

    private String valeurAlias;
    //@CreationTimestamp
    private Instant creationDate = Instant.now();
}
