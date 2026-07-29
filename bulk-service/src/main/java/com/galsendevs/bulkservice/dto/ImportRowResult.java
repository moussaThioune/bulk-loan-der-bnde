package com.galsendevs.bulkservice.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.Map;

@Getter
@Builder
public class ImportRowResult {
    private int rowNumber;
    private boolean success;
    private String message;
    private Map<String, Object> values;
}
