package com.galsendevs.fichetransmissionservice.repository.parametrage.workflow;

import com.galsendevs.fichetransmissionservice.entite.parametrage.workflow.WorkflowHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkflowHistoryRepository extends JpaRepository<WorkflowHistoryEntity, Long> {

    List<WorkflowHistoryEntity> findByInstanceIdOrderByCreatedAtAsc(String instanceId);
}
