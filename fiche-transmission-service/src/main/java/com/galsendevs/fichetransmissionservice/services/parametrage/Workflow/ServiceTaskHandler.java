package com.galsendevs.fichetransmissionservice.services.parametrage.Workflow;

import java.util.Map;

public interface ServiceTaskHandler {
    void execute(String operation, Map<String, Object> vars, Map<String, Object> input);

    String serviceId();
}

