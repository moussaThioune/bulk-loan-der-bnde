package com.galsendevs.fichetransmissionservice.dto.parametrage.workflow;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record WorkflowCreateRequest(
        @NotBlank @NotNull
        String workflowCode,
        @NotBlank @NotNull
        String version,
        @NotBlank @NotNull
        String name,
        String description,
        @NotBlank @NotNull
        String bpmnXml
) {
}
