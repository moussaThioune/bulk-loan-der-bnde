package com.galsendevs.fichetransmissionservice.repository.parametrage.workflow;

import com.galsendevs.fichetransmissionservice.entite.parametrage.workflow.WorkflowDefinition;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WorkflowDefinitionRepository extends JpaRepository<WorkflowDefinition, Long> {

    List<WorkflowDefinition> findByAppIdAndWorkflowCodeOrderByCreatedAtDesc(String appId, String workflowCode);

    Optional<WorkflowDefinition> findByAppIdAndWorkflowCodeAndVersion(String appId, String workflowCode, String version);
    Optional<WorkflowDefinition> findByAppIdAndWorkflowCodeAndVersionAndStatus(String appId, String workflowCode, String version, WorkflowDefinition.Status status);
    Optional<WorkflowDefinition> findFirstByAppIdAndWorkflowCodeAndStatusOrderByVersionDesc(String appId, String workflowCode, WorkflowDefinition.Status status);

    Optional<WorkflowDefinition> findByAppIdAndWorkflowCodeAndStatus(String appId, String workflowCode, WorkflowDefinition.Status status);

    List<WorkflowDefinition> findByAppIdOrderByCreatedAtDesc(String appId);

    Optional<WorkflowDefinition> findById(String id);
}
