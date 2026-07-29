package com.galsendevs.fichetransmissionservice.controller;

import com.galsendevs.fichetransmissionservice.dto.parametrage.AppResponse;
import com.galsendevs.fichetransmissionservice.dto.parametrage.workflow.*;
import com.galsendevs.fichetransmissionservice.dto.parametrage.workflow.mapping.WorkflowDefinitionDto;
import com.galsendevs.fichetransmissionservice.entite.parametrage.workflow.WorkflowDefinition;
import com.galsendevs.fichetransmissionservice.services.parametrage.Workflow.WorkflowDefinitionService;
import com.galsendevs.fichetransmissionservice.services.parametrage.Workflow.WorkflowEngine;
import lombok.Data;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/workflows/{appId}")
public class WorkflowDefinitionController {

    private final WorkflowDefinitionService service;
    private final WorkflowEngine engine;

    public WorkflowDefinitionController(WorkflowDefinitionService service, WorkflowEngine engine) {
        this.service = service;
        this.engine = engine;
    }

    // Dans ton vrai projet : user vient du token (Keycloak)

    private String user() {
        return "system";
    }

    @GetMapping
    public AppResponse<List<WorkflowResponse>> list(@PathVariable String appId) {
        var list = service.list(appId).stream().map(this::toResponse).toList();
        return new AppResponse<>(200, list);
    }

    @GetMapping("/{id}")
    public AppResponse<WorkflowResponseOne> get(@PathVariable String id, @PathVariable String appId) {
        return new AppResponse<>(200, toResponseXml(service.get(appId, id)));
    }

    @GetMapping("/creditType/{code}")
    public AppResponse<WorkflowResponseOne> getByTypeCredit(@PathVariable String code, @PathVariable String appId) {
        return new AppResponse<>(200, toResponseXml(service.getByTypeCredit(appId, code)));
    }

    @PostMapping
    public ResponseEntity<AppResponse<WorkflowResponse>> create(@PathVariable String appId,@RequestBody WorkflowCreateRequest req) {
        var wf = service.create(appId, user(), req);
        return ResponseEntity.status(201).body(new AppResponse<>(201, toResponse(wf)));
    }

    @PutMapping("/{id}")
    public AppResponse<WorkflowResponse> update(@PathVariable String id, @PathVariable String appId, @RequestBody WorkflowUpdateRequest req) {
        var wf = service.update(appId, id, user(), req);
        return new AppResponse<>(200, toResponse(wf));
    }

    @PostMapping("/{id}/activate")
    public AppResponse<Object> activate(@PathVariable String appId ,@PathVariable String id) {
        var wf = service.get(appId, id);
        service.activate(appId, wf.getWorkflowCode(), wf.getVersion(), user());
        return new AppResponse<>(200, java.util.Map.of("message", "Workflow activé", "id", id));
    }

    @DeleteMapping("/{id}")
    public AppResponse<Object> delete(@PathVariable String appId, @PathVariable String id) {
        service.delete(appId, id);
        return new AppResponse<>(200, java.util.Map.of("message", "Workflow supprimé", "id", id));
    }

    private WorkflowResponse toResponse(WorkflowDefinition wf) {
        return new WorkflowResponse(
                wf.getId(),
                wf.getAppId(),
                wf.getWorkflowCode(),
                wf.getVersion(),
                wf.getName(),
                wf.getDescription(),
                wf.getStatus().name()
        );
    }

    private WorkflowResponseOne toResponseXml(WorkflowDefinition wf) {
        return new WorkflowResponseOne(
                wf.getId(),
                wf.getAppId(),
                wf.getWorkflowCode(),
                wf.getVersion(),
                wf.getName(),
                wf.getDescription(),
                wf.getStatus().name(),
                wf.getBpmnXml()
        );
    }

    @PostMapping("/{workflowKey}/start")
    public WorkflowInstance start(@PathVariable String appId,
                                  @PathVariable String workflowKey,
                                  @RequestBody(required = false) StartWorkflowRequest req) {
        WorkflowDefinitionDto def = service.loadRuntimeDefinition(appId, workflowKey, req == null ? null : req.getVersion());
        return engine.start(def, req == null ? null : req.getVars());
    }

    @GetMapping("/instances/{instanceId}")
    public WorkflowInstance getInstance(@PathVariable String instanceId) {
        return engine.get(instanceId);
    }

    @PostMapping("/{workflowKey}/instances/{instanceId}/submit")
    public WorkflowInstance submit(@PathVariable String appId,
                                   @PathVariable String workflowKey,
                                   @PathVariable String instanceId,
                                   @RequestParam(required = false) String version,
                                   @RequestBody(required = false) Map<String, Object> vars) {
        WorkflowDefinitionDto def = service.loadRuntimeDefinition(appId, workflowKey, version);
        return engine.submitUserTask(def, instanceId, vars);
    }

    @Data
    public static class StartWorkflowRequest {
        private String version;
        private Map<String, Object> vars;
    }
}

