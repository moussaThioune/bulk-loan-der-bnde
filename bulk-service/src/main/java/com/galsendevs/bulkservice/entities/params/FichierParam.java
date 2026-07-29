package com.galsendevs.bulkservice.entities.params;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

@Entity
@Table(name = "fichier_param")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
public class FichierParam {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @Column(name = "column_name", nullable = false, length = 255)
    private String columnName;

    @Column(nullable = false)
    private Integer ordre;

    @Column(nullable = false, length = 100)
    private String type;

    @Column(name = "is_required")
    private Boolean required;

    @CreatedBy
    @Column(name = "user_create", updatable = false, length = 150)
    private String userCreate;

    @LastModifiedBy
    @Column(name = "user_update", length = 150)
    private String userUpdate;

    @CreatedDate
    @Column(name = "date_created", updatable = false)
    private Instant dateCreated;

    @LastModifiedDate
    @Column(name = "last_updated")
    private Instant lastUpdated;
}
