package com.galsendevs.fichetransmissionservice.entite.parametrage.general;

import com.galsendevs.fichetransmissionservice.entite.parametrage.Partner;
import com.galsendevs.fichetransmissionservice.enums.ParamEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Codification {
    @Id
    @UuidGenerator
    private String id;

    @ManyToOne
    @JoinColumn(name = "partner_id")
    private Partner partner;

    @NotNull(message = "Entity required")
    @Enumerated(EnumType.STRING)
    private ParamEntity entity;

    private String code;

    @NotNull(message = "CodeSib is required")
    private String codeSib;

    @NotNull(message = "CodePartener is required")
    private String codePartener;
}
