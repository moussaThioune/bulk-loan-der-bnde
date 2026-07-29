package com.galsendevs.fichetransmissionservice.dto.parametrage.workflow;

import lombok.Data;

import java.util.Map;

@Data
public class StartWorkflowRequest {
    private String version;              // optionnel
    private Map<String, Object> vars;     // variables initiales
}
