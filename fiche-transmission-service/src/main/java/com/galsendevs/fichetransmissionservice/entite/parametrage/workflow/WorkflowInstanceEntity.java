package com.galsendevs.fichetransmissionservice.entite.parametrage.workflow;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "workflow_instance")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkflowInstanceEntity {

    @Id
    @Column(name = "instance_id", nullable = false, length = 100)
    private String instanceId;

    @Column(name = "workflow_id", nullable = false, length = 150)
    private String workflowId;

    @Column(name = "current_node_id", nullable = false, length = 150)
    private String currentNodeId;

    @Column(name = "status", nullable = false, length = 50)
    private String status;

   // @Lob
    @Column(name = "vars_json", columnDefinition = "TEXT")
    private String varsJson;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}

