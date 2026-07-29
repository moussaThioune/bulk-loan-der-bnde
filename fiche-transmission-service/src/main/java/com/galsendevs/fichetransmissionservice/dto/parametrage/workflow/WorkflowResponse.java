package com.galsendevs.fichetransmissionservice.dto.parametrage.workflow;

public record WorkflowResponse(
        String id,
        String appId,
        String workflowCode,
        String version,
        String name,
        String description,
        String status
) {
}


