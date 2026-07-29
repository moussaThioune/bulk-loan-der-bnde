package com.galsendevs.fichetransmissionservice.dto.parametrage.workflow;

import lombok.Data;

import java.util.Map;

@Data
public class SubmitTaskRequest {
    private Map<String, Object> vars; // variables soumises via formulaire
}
