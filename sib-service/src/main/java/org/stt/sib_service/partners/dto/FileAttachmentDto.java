package org.stt.sib_service.partners.dto;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class FileAttachmentDto {

    @JsonProperty("type_file")
    private String typeFile;          // ex: "CNI", "RCCM", etc.

    @JsonProperty("url")
    private String url;
}
