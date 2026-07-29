package org.stt.sib_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UploadResponseDto {
    private String id;
    private String reference;
    private String openkmUuid;
    private String fileName;
    private String message;
}