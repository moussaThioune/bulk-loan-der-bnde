package com.galsendevs.bulkservice.service.batch;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class BatchLaunchResult {
    private boolean success;
    private String message;
    private Long jobExecutionId;
}
