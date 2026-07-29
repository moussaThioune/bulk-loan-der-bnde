package com.galsendevs.fichetransmissionservice.dto.parametrage.workflow.mapping;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class WorkflowDefinitionDto {

    private String workflowVersion;
    private Workflow workflow;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Workflow {
        private String id;
        private String name;
        private Map<String, String> variables; // optionnel
        private Activities activities;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Activities {
        private List<Node> nodes;
        private List<Flow> flows;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Node {
        private String id;
        private String type; // startEvent, userTask, serviceTask, exclusiveGateway, endEvent
        private String name;

        private Ui ui; // userTask
        private List<OnEnterOp> onEnter; // set status
        private Implementation implementation; // serviceTask
        private List<Condition> conditions; // exclusiveGateway
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Ui {
        private String formId;
        private List<String> allowedActions;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class OnEnterOp {
        private String op;     // "set"
        private String path;   // "$.status"
        private Object value;  // "DRAFT"
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Implementation {
        private String type;      // "service"
        private String serviceId; // "FormValidationService" ou bean name
        private String operation; // "validate", "setStatus", ...
        private Map<String, Object> input; // optionnel
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Condition {
        private String id;          // conditionId (ici = id du sequenceFlow)
        private String expression;  // "${grandTotal} >= 1000000"
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Flow {
        private String from;
        private String to;
        private String condition; // conditionId (ici = id du sequenceFlow) ou null
    }
}