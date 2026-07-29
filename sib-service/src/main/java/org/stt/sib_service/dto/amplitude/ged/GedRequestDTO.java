package org.stt.sib_service.dto.amplitude.ged;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GedRequestDTO {

    @JsonProperty("requestHeader")
    private RequestHeader requestHeader;

    @JsonProperty("createDocumentRequest")
    private CreateDocumentRequest createDocumentRequest;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RequestHeader {

        @JsonProperty("requestId")
        private String requestId;

        @JsonProperty("serviceName")
        private String serviceName;

        @JsonProperty("timestamp")
        private String timestamp;

        @JsonProperty("languageCode")
        private String languageCode;

        @JsonProperty("userCode")
        private String userCode;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateDocumentRequest {

        @JsonProperty("creationMode")
        private String creationMode;

        @JsonProperty("customerCode")
        private String customerCode;

        @JsonProperty("documentNatureCode")
        private String documentNatureCode;

        @JsonProperty("documentName")
        private String documentName;

        @JsonProperty("confidential")
        private Boolean confidential;

        @JsonProperty("file")
        private FileContent file;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FileContent {

        @JsonProperty("fileContent")
        private String fileContent;
    }
}