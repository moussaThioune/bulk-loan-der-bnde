package com.galsendevs.fichetransmissionservice.services.parametrage.Workflow.taskServices;

import com.galsendevs.fichetransmissionservice.exception.ApiException;
import com.galsendevs.fichetransmissionservice.services.parametrage.Workflow.ServiceTaskHandler;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class CommityValidation implements ServiceTaskHandler {

    @Override
    public String serviceId() {
        return "commitee_validation";
    }

    @Override
    public void execute(String operation, Map<String, Object> vars, Map<String, Object> input) {

        boolean isValid = vars.get("idFiche") != null && !vars.get("idFiche").toString().isBlank();

        vars.put("isValid", isValid);
    }
}