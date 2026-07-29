package com.galsendevs.fichetransmissionservice.services.parametrage.Workflow;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.galsendevs.fichetransmissionservice.dto.parametrage.workflow.mapping.WorkflowDefinitionDto;
import com.galsendevs.fichetransmissionservice.entite.parametrage.workflow.WorkflowTaskEntity;
import com.galsendevs.fichetransmissionservice.repository.parametrage.workflow.WorkflowTaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class WorkflowTaskService {

    private final WorkflowTaskRepository workflowTaskRepository;
    private final ObjectMapper objectMapper;

    public WorkflowTaskEntity createUserTask(String instanceId,
                                             WorkflowDefinitionDto.Node node,
                                             Map<String, Object> payload) {
        try {
            WorkflowTaskEntity entity = WorkflowTaskEntity.builder()
                    .instanceId(instanceId)
                    .nodeId(node.getId())
                    .taskType("USER_TASK")
                    .taskName(node.getName())
                    .formId(node.getUi() != null ? node.getUi().getFormId() : null)
                    .status("PENDING")
                    .payloadJson(payload == null ? null : objectMapper.writeValueAsString(payload))
                    .createdAt(Instant.now())
                    .build();

            return workflowTaskRepository.save(entity);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to create workflow user task", e);
        }
    }

    public WorkflowTaskEntity createServiceTask(String instanceId,
                                                WorkflowDefinitionDto.Node node,
                                                Map<String, Object> payload) {
        try {
            WorkflowTaskEntity entity = WorkflowTaskEntity.builder()
                    .instanceId(instanceId)
                    .nodeId(node.getId())
                    .taskType("SERVICE_TASK")
                    .taskName(node.getName())
                    .status("PENDING")
                    .payloadJson(payload == null ? null : objectMapper.writeValueAsString(payload))
                    .createdAt(Instant.now())
                    .build();

            return workflowTaskRepository.save(entity);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to create workflow service task", e);
        }
    }

    public void completePendingTask(String instanceId, String nodeId) {
        WorkflowTaskEntity entity = workflowTaskRepository
                .findFirstByInstanceIdAndNodeIdAndStatusOrderByCreatedAtDesc(instanceId, nodeId, "PENDING")
                .orElseThrow(() -> new NoSuchElementException("Pending task not found"));

        entity.setStatus("COMPLETED");
        entity.setCompletedAt(Instant.now());
        workflowTaskRepository.save(entity);
    }

    public void failPendingTask(String instanceId, String nodeId) {
        WorkflowTaskEntity entity = workflowTaskRepository
                .findFirstByInstanceIdAndNodeIdAndStatusOrderByCreatedAtDesc(instanceId, nodeId, "PENDING")
                .orElseThrow(() -> new NoSuchElementException("Pending task not found"));

        entity.setStatus("FAILED");
        entity.setCompletedAt(Instant.now());
        workflowTaskRepository.save(entity);
    }
}
