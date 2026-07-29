package com.galsendevs.fichetransmissionservice.entite;
import com.galsendevs.fichetransmissionservice.dto.transmissionFile.EntityType;
import com.galsendevs.fichetransmissionservice.entite.parametrage.DocumentType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;


@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class Document {

    @Id
    @UuidGenerator
    private String id;

    @NotNull(message = "documentType is required")
    @ManyToOne
    @JoinColumn(name = "document_type_id")
    DocumentType documentType;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "entityType is required")
    private EntityType entityType;

    @NotBlank
    private String entityId;

    @NotBlank
    private String openkmUuid;

    @NotBlank
    private String customerCode; //Le nom du repertoire dans openKM pour le code client

    private String fileName;

}
