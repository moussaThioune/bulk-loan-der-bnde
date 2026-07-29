package com.galsendevs.fichetransmissionservice.repository.parametrage.workflow;

import com.galsendevs.fichetransmissionservice.entite.parametrage.workflow.WorkflowTaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WorkflowTaskRepository extends JpaRepository<WorkflowTaskEntity, Long> {

    List<WorkflowTaskEntity> findByInstanceIdOrderByCreatedAtAsc(String instanceId);

    Optional<WorkflowTaskEntity> findFirstByInstanceIdAndNodeIdAndStatusOrderByCreatedAtDesc(
            String instanceId,
            String nodeId,
            String status
    );
}

