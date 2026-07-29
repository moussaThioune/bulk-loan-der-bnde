package com.galsendevs.fichetransmissionservice.dto.parametrage.workflow;

import lombok.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkflowInstance {
    private String instanceId;
    private String workflowId;
    private String currentNodeId;
    private String status; // RUNNING / WAITING_USER / COMPLETED
    private Instant createdAt;
    private Instant updatedAt;

    @Builder.Default
    private Map<String, Object> vars = new HashMap<>();
}
