package com.galsendevs.bulkservice.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ImportUploadRequest {
    private String description;
    private String modelCode;
    private String batchName;
}
