package com.galsendevs.fichetransmissionservice.services.parametrage.Workflow;

import com.galsendevs.fichetransmissionservice.dto.parametrage.workflow.WorkflowCreateRequest;
import com.galsendevs.fichetransmissionservice.dto.parametrage.workflow.WorkflowUpdateRequest;
import com.galsendevs.fichetransmissionservice.dto.parametrage.workflow.mapping.BpmnWorkflowParser;
import com.galsendevs.fichetransmissionservice.dto.parametrage.workflow.mapping.WorkflowDefinitionDto;
import com.galsendevs.fichetransmissionservice.entite.parametrage.CreditType;
import com.galsendevs.fichetransmissionservice.entite.parametrage.workflow.WorkflowDefinition;
import com.galsendevs.fichetransmissionservice.exception.ApiException;
import com.galsendevs.fichetransmissionservice.repository.parametrage.CreditTypeRepository;
import com.galsendevs.fichetransmissionservice.repository.parametrage.workflow.WorkflowDefinitionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class WorkflowDefinitionService {

    private final WorkflowDefinitionRepository repo;
    private final BpmnWorkflowParser parser;
    private final CreditTypeRepository creditTypeRepository;

    public WorkflowDefinitionService(
            WorkflowDefinitionRepository repo,
            BpmnWorkflowParser parser, CreditTypeRepository creditTypeRepository) {
        this.repo = repo;
        this.parser = parser;
        this.creditTypeRepository = creditTypeRepository;
    }

    @Transactional(readOnly = true)
    public List<WorkflowDefinition> list(String appId) {
        return repo.findByAppIdOrderByCreatedAtDesc(appId);
    }

    @Transactional(readOnly = true)
    public WorkflowDefinition get(String appId, String id) {
        WorkflowDefinition wf = repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("WORKFLOW_NOT_FOUND"));
        if (!wf.getAppId().equals(appId)) {
            throw new IllegalArgumentException("FORBIDDEN");
        }
        return wf;
    }

    @Transactional(readOnly = true)
    public WorkflowDefinition getByTypeCredit(String appId, String code) {
        CreditType creditType = creditTypeRepository.findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("CREDIT_TYPE_NOT_FOUND"));
        WorkflowDefinition wf = creditType.getWorkflowDefinition();
        if(wf == null) {
            throw new IllegalArgumentException("WORKFLOW_NOT_FOUND");
        }
        if (!wf.getAppId().equals(appId)) {
            throw new IllegalArgumentException("FORBIDDEN");
        }
        return wf;
    }

    @Transactional
    public WorkflowDefinition create(String appId, String user, WorkflowCreateRequest req) {
        // validation minimale
        if (req.workflowCode() == null || req.workflowCode().isBlank())
            throw new IllegalArgumentException("WORKFLOW_CODE_REQUIRED");
        if (req.version() == null || req.version().isBlank()) throw new IllegalArgumentException("VERSION_REQUIRED");
        if (req.name() == null || req.name().isBlank()) throw new IllegalArgumentException("NAME_REQUIRED");
        if (req.bpmnXml() == null || req.bpmnXml().isBlank())
            throw new IllegalArgumentException("DEFINITION_REQUIRED");

        // Empêche doublon code+version
        repo.findByAppIdAndWorkflowCodeAndVersion(appId, req.workflowCode(), req.version())
                .ifPresent(x -> {
                    throw new IllegalArgumentException("WORKFLOW_VERSION_ALREADY_EXISTS");
                });

        WorkflowDefinition wf = new WorkflowDefinition();
        wf.setAppId(appId);
        wf.setWorkflowCode(req.workflowCode());
        wf.setVersion(req.version());
        wf.setName(req.name());
        wf.setDescription(req.description());
        wf.setBpmnXml(req.bpmnXml());
        wf.setStatus(WorkflowDefinition.Status.DRAFT);
        wf.setCreatedBy(user);
        wf.setUpdatedBy(user);

        return repo.save(wf);
    }

    @Transactional
    public WorkflowDefinition update(String appId, String id, String user, WorkflowUpdateRequest req) {
        WorkflowDefinition wf = get(appId, id);

        if (req.name() != null && !req.name().isBlank()) wf.setName(req.name());
        if (req.description() != null) wf.setDescription(req.description());
        if (req.bpmnXml() != null && !req.bpmnXml().isBlank()) wf.setBpmnXml(req.bpmnXml());

        if (req.status() != null && !req.status().isBlank()) {
            WorkflowDefinition.Status newStatus = WorkflowDefinition.Status.valueOf(req.status());
            if (newStatus == WorkflowDefinition.Status.ACTIVE) {
                activate(appId, wf.getWorkflowCode(), wf.getVersion(), user);
                return repo.findById(id).orElseThrow();
            }
            wf.setStatus(newStatus);
        }

        wf.setUpdatedBy(user);
        return repo.save(wf);
    }

    @Transactional
    public void delete(String appId, String id) {
        WorkflowDefinition wf = get(appId, id);
        // simple règle: on ne supprime pas si ACTIVE
        if (wf.getStatus() == WorkflowDefinition.Status.ACTIVE) {
            throw new IllegalArgumentException("CANNOT_DELETE_ACTIVE_WORKFLOW");
        }
        repo.delete(wf);
    }

    @Transactional
    public void activate(String appId, String workflowCode, String version, String user) {
        WorkflowDefinition target = repo.findByAppIdAndWorkflowCodeAndVersion(appId, workflowCode, version)
                .orElseThrow(() -> new IllegalArgumentException("WORKFLOW_NOT_FOUND"));

        // Désactiver l'actif actuel
        repo.findByAppIdAndWorkflowCodeAndStatus(appId, workflowCode, WorkflowDefinition.Status.ACTIVE)
                .ifPresent(active -> {
                    active.setStatus(WorkflowDefinition.Status.RETIRED);
                    active.setUpdatedBy(user);
                    repo.save(active);
                });

        target.setStatus(WorkflowDefinition.Status.ACTIVE);
        target.setUpdatedBy(user);
        repo.save(target);
    }

    @Transactional
    public WorkflowDefinition getEntity(String appId, String key, String version) {
        log.info("HHHHHHH ------------> AppId = "+appId+", key = "+key+", version = "+version);
        if (version != null && !version.isBlank()) {
            return repo.findByAppIdAndWorkflowCodeAndVersionAndStatus(appId, key, version.trim(), WorkflowDefinition.Status.ACTIVE)
                    .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "WorkflowDefinition not found: key/version or statut not active"));
        }
        return repo.findFirstByAppIdAndWorkflowCodeAndStatusOrderByVersionDesc(appId, key, WorkflowDefinition.Status.ACTIVE)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "WorkflowDefinition not found: key"));
    }

    @Transactional
    public WorkflowDefinitionDto loadRuntimeDefinition(String appId, String key, String version) {
        WorkflowDefinition entity = getEntity(appId, key, version);
        return parser.parse(entity.getBpmnXml(), entity.getWorkflowCode(), entity.getVersion());
    }
}

