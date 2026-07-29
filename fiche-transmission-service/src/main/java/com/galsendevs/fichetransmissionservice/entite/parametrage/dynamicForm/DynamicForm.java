package com.galsendevs.fichetransmissionservice.entite.parametrage.dynamicForm;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;

@Entity
@Table(name = "dynamic_form",
        uniqueConstraints = @UniqueConstraint(name = "uk_form_code_version", columnNames = {"form_code", "version"}),
        indexes = {
                @Index(name = "idx_form_code", columnList = "form_code"),
                @Index(name = "idx_form_status", columnList = "status"),
                @Index(name = "idx_form_module", columnList = "module")
        }
)
@Getter
@Setter
public class DynamicForm {

    @Id
    @UuidGenerator
    private String id;

    @Column(name = "form_code", nullable = false, length = 120)
    private String formCode;

    @Column(name = "version", nullable = false, length = 30)
    private String version;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "module", length = 80)
    private String module;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private Status status = Status.DRAFT;

    @JsonIgnore
    //@Lob
    @Column(name = "schema_json", nullable = false, columnDefinition = "TEXT")
    private String schemaJson;

    @JsonIgnore
    //@Lob
    @Column(name = "ui_json", columnDefinition = "TEXT")
    private String uiJson;

    @Column(name = "created_by", length = 120)
    private String createdBy;

    @Column(name = "updated_by", length = 120)
    private String updatedBy;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = Instant.now();
    }

    public enum Status {DRAFT, ACTIVE, RETIRED}

    // getters/setters
}
