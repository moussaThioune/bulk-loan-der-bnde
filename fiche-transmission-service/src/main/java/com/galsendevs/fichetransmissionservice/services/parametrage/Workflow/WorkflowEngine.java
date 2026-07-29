package com.galsendevs.fichetransmissionservice.services.parametrage.Workflow;

import com.galsendevs.fichetransmissionservice.dto.parametrage.workflow.WorkflowInstance;
import com.galsendevs.fichetransmissionservice.dto.parametrage.workflow.mapping.WorkflowDefinitionDto;
import com.galsendevs.fichetransmissionservice.entite.parametrage.workflow.WorkflowInstanceEntity;
import com.galsendevs.fichetransmissionservice.repository.parametrage.workflow.WorkflowInstanceRepository;
import com.galsendevs.fichetransmissionservice.services.parametrage.Workflow.mappers.WorkflowInstanceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
public class WorkflowEngine {

    private final ExpressionEvaluator evaluator;
    private final ServiceTaskRegistry serviceTaskRegistry;
    private final WorkflowInstanceRepository workflowInstanceRepository;
    private final WorkflowInstanceMapper workflowInstanceMapper;
    private final WorkflowTaskService workflowTaskService;
    private final WorkflowHistoryService workflowHistoryService;

    @Transactional
    public WorkflowInstance start(WorkflowDefinitionDto def, Map<String, Object> initialVars) {
        String startNodeId = def.getWorkflow().getActivities().getNodes().stream()
                .filter(n -> "startEvent".equals(n.getType()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No startEvent"))
                .getId();

        WorkflowInstance inst = WorkflowInstance.builder()
                .instanceId(UUID.randomUUID().toString())
                .workflowId(def.getWorkflow().getId())
                .currentNodeId(startNodeId)
                .status("RUNNING")
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .vars(new HashMap<>(initialVars == null ? Map.of() : initialVars))
                .build();

        save(inst);

        workflowHistoryService.log(
                inst.getInstanceId(),
                startNodeId,
                "INSTANCE_STARTED",
                inst.getStatus(),
                inst.getVars(),
                null
        );

        return runToNextWaitOrEnd(def, inst);
    }

    @Transactional(readOnly = true)
    public WorkflowInstance get(String instanceId) {
        WorkflowInstanceEntity entity = workflowInstanceRepository.findById(instanceId)
                .orElseThrow(() -> new NoSuchElementException("Instance not found"));
        return workflowInstanceMapper.toDto(entity);
    }

    public WorkflowInstance submitUserTask(WorkflowDefinitionDto def, String instanceId, Map<String, Object> submittedVars) {
        WorkflowInstance inst = get(instanceId);

        WorkflowDefinitionDto.Node node = nodeById(def, inst.getCurrentNodeId());
        if (!"userTask".equals(node.getType())) {
            throw new IllegalStateException("Current node is not a userTask");
        }

        if (submittedVars != null) {
            inst.getVars().putAll(submittedVars);
        }

        workflowTaskService.completePendingTask(instanceId, node.getId());
        workflowHistoryService.log(
                instanceId,
                node.getId(),
                "USER_TASK_COMPLETED",
                "COMPLETED",
                submittedVars,
                null
        );

        String next = nextFrom(def, node.getId(), null);
        inst.setCurrentNodeId(next);
        inst.setStatus("RUNNING");
        inst.setUpdatedAt(Instant.now());

        save(inst);

        return runToNextWaitOrEnd(def, inst);
    }

    private WorkflowInstance runToNextWaitOrEnd(WorkflowDefinitionDto def, WorkflowInstance inst) {
        try {
            while (true) {
                WorkflowDefinitionDto.Node node = nodeById(def, inst.getCurrentNodeId());

                applyOnEnter(node, inst);

                workflowHistoryService.log(
                        inst.getInstanceId(),
                        node.getId(),
                        "NODE_ENTERED",
                        inst.getStatus(),
                        inst.getVars(),
                        null
                );

                switch (node.getType()) {
                    case "startEvent" -> {
                        inst.setCurrentNodeId(nextFrom(def, node.getId(), null));
                    }

                    case "serviceTask" -> {
                        workflowTaskService.createServiceTask(inst.getInstanceId(), node, inst.getVars());

                        executeServiceTask(node, inst);

                        workflowTaskService.completePendingTask(inst.getInstanceId(), node.getId());

                        workflowHistoryService.log(
                                inst.getInstanceId(),
                                node.getId(),
                                "SERVICE_TASK_EXECUTED",
                                "COMPLETED",
                                inst.getVars(),
                                null
                        );

                        inst.setCurrentNodeId(nextFrom(def, node.getId(), null));
                    }

                    case "exclusiveGateway" -> {
                        String condId = pickGatewayConditionId(node, inst);

                        workflowHistoryService.log(
                                inst.getInstanceId(),
                                node.getId(),
                                "GATEWAY_TAKEN",
                                "COMPLETED",
                                Map.of("conditionId", condId),
                                null
                        );

                        inst.setCurrentNodeId(nextFrom(def, node.getId(), condId));
                    }

                    case "userTask" -> {
                        workflowTaskService.createUserTask(inst.getInstanceId(), node, inst.getVars());

                        workflowHistoryService.log(
                                inst.getInstanceId(),
                                node.getId(),
                                "USER_TASK_CREATED",
                                "PENDING",
                                Map.of(
                                        "formId", node.getUi() != null ? node.getUi().getFormId() : null
                                ),
                                null
                        );

                        inst.setStatus("WAITING_USER");
                        inst.setUpdatedAt(Instant.now());
                        save(inst);
                        return inst;
                    }

                    case "endEvent" -> {
                        inst.setStatus("COMPLETED");
                        inst.setUpdatedAt(Instant.now());
                        save(inst);

                        workflowHistoryService.log(
                                inst.getInstanceId(),
                                node.getId(),
                                "INSTANCE_COMPLETED",
                                "COMPLETED",
                                inst.getVars(),
                                null
                        );

                        return inst;
                    }

                    default -> throw new IllegalStateException("Unsupported node type: " + node.getType());
                }

                inst.setUpdatedAt(Instant.now());
                save(inst);
            }
        } catch (Exception e) {
            try {
                WorkflowDefinitionDto.Node node = nodeById(def, inst.getCurrentNodeId());
                if ("serviceTask".equals(node.getType())) {
                    workflowTaskService.failPendingTask(inst.getInstanceId(), node.getId());
                }
            } catch (Exception ignored) {
            }

            inst.setStatus("ERROR");
            inst.setUpdatedAt(Instant.now());
            inst.getVars().put("lastError", e.getMessage());
            save(inst);

            workflowHistoryService.log(
                    inst.getInstanceId(),
                    inst.getCurrentNodeId(),
                    "INSTANCE_ERROR",
                    "ERROR",
                    Map.of("error", e.getMessage()),
                    null
            );

            throw e;
        }
    }

    private void applyOnEnter(WorkflowDefinitionDto.Node node, WorkflowInstance inst) {
        if (node.getOnEnter() == null) return;

        for (WorkflowDefinitionDto.OnEnterOp op : node.getOnEnter()) {
            if ("set".equals(op.getOp()) && op.getPath() != null && op.getPath().startsWith("$."))
                inst.getVars().put(op.getPath().substring(2), op.getValue());
        }
    }

    private void executeServiceTask(WorkflowDefinitionDto.Node node, WorkflowInstance inst) {
        var impl = node.getImplementation();
        if (impl == null || !"service".equals(impl.getType())) return;

        ServiceTaskHandler handler = serviceTaskRegistry.get(impl.getServiceId());
        if (handler == null) throw new IllegalStateException("Unknown serviceId: " + impl.getServiceId());

        handler.execute(impl.getOperation(), inst.getVars(), impl.getInput());
    }

    private String pickGatewayConditionId(WorkflowDefinitionDto.Node gateway, WorkflowInstance inst) {
        if (gateway.getConditions() == null || gateway.getConditions().isEmpty())
            throw new IllegalStateException("Gateway without conditions: " + gateway.getId());

        for (WorkflowDefinitionDto.Condition c : gateway.getConditions()) {
            String expr = c.getExpression();
            if ("true".equalsIgnoreCase(expr)) return c.getId();
            if (evaluator.evalBoolean(expr, inst.getVars())) return c.getId();
        }

        // fallback: condition "true" si elle existe
        return gateway.getConditions().stream()
                .filter(c -> "true".equalsIgnoreCase(c.getExpression()))
                .findFirst()
                .map(WorkflowDefinitionDto.Condition::getId)
                .orElseThrow(() -> new IllegalStateException("No gateway condition matched: " + gateway.getId()));
    }

    private WorkflowDefinitionDto.Node nodeById(WorkflowDefinitionDto def, String nodeId) {
        return def.getWorkflow().getActivities().getNodes().stream()
                .filter(n -> Objects.equals(n.getId(), nodeId))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Node not found: " + nodeId));
    }

    private String nextFrom(WorkflowDefinitionDto def, String from, String conditionId) {
        return def.getWorkflow().getActivities().getFlows().stream()
                .filter(f -> Objects.equals(f.getFrom(), from))
                .filter(f -> conditionId == null || Objects.equals(f.getCondition(), conditionId))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No outgoing flow from " + from + " cond=" + conditionId))
                .getTo();
    }

    private void save(WorkflowInstance inst) {
        workflowInstanceRepository.save(workflowInstanceMapper.toEntity(inst));
    }
}