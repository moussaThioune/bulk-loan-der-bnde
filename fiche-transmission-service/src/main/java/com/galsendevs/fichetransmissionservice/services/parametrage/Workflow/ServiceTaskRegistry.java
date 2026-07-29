package com.galsendevs.fichetransmissionservice.services.parametrage.Workflow;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

@Component
public class ServiceTaskRegistry {
    private final Map<String, ServiceTaskHandler> handlers;

    public ServiceTaskRegistry(List<ServiceTaskHandler> list) {
        this.handlers = list.stream().collect(java.util.stream.Collectors.toMap(ServiceTaskHandler::serviceId, Function.identity()));
    }

    public ServiceTaskHandler get(String serviceId) {
        return handlers.get(serviceId);
    }
}

