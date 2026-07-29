package com.galsendevs.bulkservice.service.batch;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class NoopBatchLauncherFacade implements BatchLauncherFacade {
    @Override
    public BatchLaunchResult launch(String batchName, Map<String, Object> parameters) {
        return BatchLaunchResult.builder()
                .success(true)
                .message("Batch launch simulated")
                .jobExecutionId(System.currentTimeMillis())
                .build();
    }
}
