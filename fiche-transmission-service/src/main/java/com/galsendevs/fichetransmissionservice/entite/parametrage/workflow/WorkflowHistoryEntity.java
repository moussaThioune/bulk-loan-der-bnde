package com.galsendevs.fichetransmissionservice.entite.parametrage.workflow;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "workflow_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkflowHistoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "instance_id", nullable = false, length = 100)
    private String instanceId;

    @Column(name = "node_id", length = 150)
    private String nodeId;

    @Column(name = "action", nullable = false, length = 50)
    private String action;
    // INSTANCE_STARTED / NODE_ENTERED / USER_TASK_CREATED / USER_TASK_COMPLETED
    // SERVICE_TASK_EXECUTED / GATEWAY_TAKEN / INSTANCE_COMPLETED / INSTANCE_ERROR

    @Column(name = "status", length = 50)
    private String status;

    @Lob
    @Column(name = "details_json", columnDefinition = "TEXT")
    private String detailsJson;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "created_by", length = 150)
    private String createdBy;
}
