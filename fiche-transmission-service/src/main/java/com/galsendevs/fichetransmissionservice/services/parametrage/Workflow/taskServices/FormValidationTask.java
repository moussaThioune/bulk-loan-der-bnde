package com.galsendevs.fichetransmissionservice.services.parametrage.Workflow.taskServices;

import com.galsendevs.fichetransmissionservice.services.parametrage.Workflow.ServiceTaskHandler;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class FormValidationTask implements ServiceTaskHandler {

    @Override
    public String serviceId() {
        return "FormValidationService";
    }

    @Override
    public void execute(String operation, Map<String, Object> vars, Map<String, Object> input) {
        if (!"validate".equals(operation)) return;

        // exemple : valide si submissionId présent
        boolean isValid = vars.get("submissionId") != null && !vars.get("submissionId").toString().isBlank();

        // IMPORTANT: tes expressions utilisent ${isValid}
        vars.put("isValid", isValid);
    }
}
