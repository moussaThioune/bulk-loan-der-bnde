package com.galsendevs.fichetransmissionservice.dto.transmissionFile;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;


@Data
public class FileDTO {

    @NotBlank(message = "typeFile is required")
    private String typeFile;

    @NotBlank(message = "fileId is required")
    private String fileId;
}
