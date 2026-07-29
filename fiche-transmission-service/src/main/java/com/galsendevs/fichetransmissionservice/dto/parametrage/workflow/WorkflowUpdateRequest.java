package com.galsendevs.fichetransmissionservice.dto.parametrage.workflow;

public record WorkflowUpdateRequest(
        String name,
        String description,
        String bpmnXml,
        String status // optionnel: DRAFT/ACTIVE/RETIRED
) {
}
