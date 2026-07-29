package com.galsendevs.fichetransmissionservice.entite.parametrage.workflow;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;

@Entity
@Table(name = "workflow_definition",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_workflow_code_version_assureur",
                        columnNames = {"app_id", "workflow_code", "version"})
        },
        indexes = {
                @Index(name = "idx_workflow_code_app", columnList = "app_id,workflow_code"),
                @Index(name = "idx_workflow_status_app", columnList = "app_id,status")
        })
@Getter
@Setter
public class WorkflowDefinition {

    @Id
    @UuidGenerator
    private String id;

    @Column(name = "app_id", nullable = false)
    private String appId;

    @Column(name = "workflow_code", nullable = false, length = 120)
    private String workflowCode;

    @Column(name = "version", nullable = false, length = 30)
    private String version; // ex: "1.0"

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "description", length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private Status status = Status.DRAFT; // DRAFT, ACTIVE, RETIRED

    @JsonIgnore
    //@Lob
    @Column(name = "bpmn_xml", nullable = false, columnDefinition = "TEXT")
    private String bpmnXml; // XML BPMN-like

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "updated_by")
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
