package com.galsendevs.fichetransmissionservice.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UploadResponseDto {
    private String documentId;
    private String openkmUuid;
    private String fileName;
}