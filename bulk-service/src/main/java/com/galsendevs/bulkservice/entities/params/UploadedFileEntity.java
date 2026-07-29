package com.galsendevs.bulkservice.entities.params;

import com.galsendevs.bulkservice.enums.UploadedFileStatus;
import com.galsendevs.bulkservice.enums.BatchIndicator;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "uploaded_file")
@Getter
@Setter
public class UploadedFileEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false, length = 500)
    private String link;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private UploadedFileStatus status = UploadedFileStatus.EN_COURS;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private BatchIndicator indBatch = BatchIndicator.NOT;

    @Column(nullable = false)
    private Integer treatmentLevel = 0;

    @Column(nullable = false)
    private Long jobExecutionId = 0L;

    @Column(nullable = false)
    private Long jobFinancementId = 0L;

    @Column(length = 100)
    private String userCreate;
    private Instant dateCreated;

    @Column(length = 100)
    private String userValidate;
    private Instant dateValidated;

    @Column(length = 100)
    private String userVerification;
    private Instant dateVerified;

    @Column(length = 100)
    private String userTreatement;
    private Instant dateTreated;

    @Column(length = 100)
    private String userFinalValidation;
    private Instant dateFinalValidated;

    @Column(length = 100)
    private String userUpdate;
    private Instant lastUpdated;

    @PrePersist
    public void prePersist() {
        if (dateCreated == null) {
            dateCreated = Instant.now();
        }
    }

    @PreUpdate
    public void preUpdate() {
        lastUpdated = Instant.now();
    }
}
