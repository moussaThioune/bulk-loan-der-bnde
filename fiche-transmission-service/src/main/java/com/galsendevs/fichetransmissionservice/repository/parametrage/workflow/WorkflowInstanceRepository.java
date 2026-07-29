package com.galsendevs.fichetransmissionservice.repository.parametrage.workflow;

import com.galsendevs.fichetransmissionservice.entite.parametrage.workflow.WorkflowInstanceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WorkflowInstanceRepository extends JpaRepository<WorkflowInstanceEntity, String> {
   Optional< WorkflowInstanceEntity> findByInstanceId(String instanceId);
}
