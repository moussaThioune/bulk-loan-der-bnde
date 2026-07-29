package com.galsendevs.fichetransmissionservice.services.parametrage.Workflow.taskServices;

import com.galsendevs.fichetransmissionservice.services.parametrage.Workflow.ServiceTaskHandler;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class SubmissionTask implements ServiceTaskHandler {

    @Override
    public String serviceId() {
        return "SubmissionService";
    }

    @Override
    public void execute(String operation, Map<String, Object> vars, Map<String, Object> input) {
        // Ici, le BPMN de référence met déjà status via executionListener.
        // Donc ce handler peut rester vide ou faire autre chose (notification, persistence, etc.)
        // Exemple:
        Object status = vars.get("status");
        vars.put("finalizedAt", System.currentTimeMillis());
        vars.put("finalStatus", status);
    }
}
