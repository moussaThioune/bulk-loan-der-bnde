package com.galsendevs.fichetransmissionservice.services.parametrage.Workflow;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.galsendevs.fichetransmissionservice.entite.parametrage.workflow.WorkflowHistoryEntity;
import com.galsendevs.fichetransmissionservice.repository.parametrage.workflow.WorkflowHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class WorkflowHistoryService {

    private final WorkflowHistoryRepository workflowHistoryRepository;
    private final ObjectMapper objectMapper;

    public void log(String instanceId,
                    String nodeId,
                    String action,
                    String status,
                    Map<String, Object> details,
                    String createdBy) {
        try {
            WorkflowHistoryEntity entity = WorkflowHistoryEntity.builder()
                    .instanceId(instanceId)
                    .nodeId(nodeId)
                    .action(action)
                    .status(status)
                    .detailsJson(details == null ? null : objectMapper.writeValueAsString(details))
                    .createdAt(Instant.now())
                    .createdBy(createdBy)
                    .build();

            workflowHistoryRepository.save(entity);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to write workflow history", e);
        }
    }
}
