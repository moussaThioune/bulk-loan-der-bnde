package com.galsendevs.fichetransmissionservice.services.parametrage.Workflow.mappers;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.galsendevs.fichetransmissionservice.dto.parametrage.workflow.WorkflowInstance;
import com.galsendevs.fichetransmissionservice.entite.parametrage.workflow.WorkflowInstanceEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class WorkflowInstanceMapper {

    private final ObjectMapper objectMapper;

    public WorkflowInstanceEntity toEntity(WorkflowInstance dto) {
        try {
            return WorkflowInstanceEntity.builder()
                    .instanceId(dto.getInstanceId())
                    .workflowId(dto.getWorkflowId())
                    .currentNodeId(dto.getCurrentNodeId())
                    .status(dto.getStatus())
                    .varsJson(objectMapper.writeValueAsString(
                            dto.getVars() == null ? Map.of() : dto.getVars()
                    ))
                    .createdAt(dto.getCreatedAt())
                    .updatedAt(dto.getUpdatedAt())
                    .build();
        } catch (Exception e) {
            throw new IllegalStateException("Unable to serialize workflow vars", e);
        }
    }

    public WorkflowInstance toDto(WorkflowInstanceEntity entity) {
        try {
            Map<String, Object> vars = new HashMap<>();
            if (entity.getVarsJson() != null && !entity.getVarsJson().isBlank()) {
                vars = objectMapper.readValue(entity.getVarsJson(), new TypeReference<Map<String, Object>>() {
                });
            }

            return WorkflowInstance.builder()
                    .instanceId(entity.getInstanceId())
                    .workflowId(entity.getWorkflowId())
                    .currentNodeId(entity.getCurrentNodeId())
                    .status(entity.getStatus())
                    .createdAt(entity.getCreatedAt())
                    .updatedAt(entity.getUpdatedAt())
                    .vars(vars)
                    .build();
        } catch (Exception e) {
            throw new IllegalStateException("Unable to deserialize workflow vars", e);
        }
    }
}
