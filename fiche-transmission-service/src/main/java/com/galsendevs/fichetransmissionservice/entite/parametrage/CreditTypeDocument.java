package com.galsendevs.fichetransmissionservice.entite.parametrage;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "credit_type_document",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_credit_doc", columnNames = {"credit_type_id", "document_type_id"})
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreditTypeDocument extends BaseEntity {

    @Id
    @UuidGenerator
    private String id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "credit_type_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ctd_credit_type"))
    private CreditType creditType;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "document_type_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ctd_document_type"))
    private DocumentType documentType;

    @Column(nullable = false)
    private Boolean required = Boolean.TRUE;
}
