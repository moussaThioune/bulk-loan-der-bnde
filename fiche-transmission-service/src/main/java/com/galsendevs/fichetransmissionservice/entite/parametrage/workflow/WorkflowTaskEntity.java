package com.galsendevs.fichetransmissionservice.entite.parametrage.workflow;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "workflow_task")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkflowTaskEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "instance_id", nullable = false, length = 100)
    private String instanceId;

    @Column(name = "node_id", nullable = false, length = 150)
    private String nodeId;

    @Column(name = "task_type", nullable = false, length = 30)
    private String taskType; // USER_TASK / SERVICE_TASK

    @Column(name = "task_name", length = 255)
    private String taskName;

    @Column(name = "form_id", length = 150)
    private String formId;

    @Column(name = "assignee", length = 150)
    private String assignee;

    @Column(name = "status", nullable = false, length = 30)
    private String status; // PENDING / COMPLETED / FAILED / CANCELLED

    //@Lob
    @Column(name = "payload_json", columnDefinition = "TEXT")
    private String payloadJson;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "completed_at")
    private Instant completedAt;
}
