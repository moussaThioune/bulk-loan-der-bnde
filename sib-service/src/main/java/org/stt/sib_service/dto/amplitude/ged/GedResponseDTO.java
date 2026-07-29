package org.stt.sib_service.dto.amplitude.ged;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GedResponseDTO {

    @JsonProperty("responseHeader")
    private ResponseHeader responseHeader;

    @JsonProperty("createDocumentResponse")
    private CreateDocumentResponse createDocumentResponse;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResponseHeader {

        @JsonProperty("requestId")
        private String requestId;

        @JsonProperty("serviceName")
        private String serviceName;

        @JsonProperty("timestamp")
        private String timestamp;

        @JsonProperty("statusCode")
        private String statusCode;

        @JsonProperty("statusMessage")
        private String statusMessage;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateDocumentResponse {

        @JsonProperty("documentId")
        private String documentId;

        @JsonProperty("documentName")
        private String documentName;

        @JsonProperty("customerCode")
        private String customerCode;
    }
}
