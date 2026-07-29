package com.galsendevs.fichetransmissionservice.entite.parametrage;

import com.galsendevs.fichetransmissionservice.enums.EntiteType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "document_type",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_doc_type_code", columnNames = "code")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentType extends BaseEntity {

    @Id
    @UuidGenerator
    private String id;

    @Column(nullable = false, length = 40)
    private String code;

    @Column(nullable = false, length = 200)
    private String libelle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private EntiteType entite; // PP, PM, TCR

    // "pdf", "jpg", "png"...
    @Column(nullable = false, length = 20)
    private String extension;
}
