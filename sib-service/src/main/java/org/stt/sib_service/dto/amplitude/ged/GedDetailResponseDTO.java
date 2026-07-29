package org.stt.sib_service.dto.amplitude.ged;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GedDetailResponseDTO {

    @JsonProperty("responseHeader")
    private ResponseHeader responseHeader;

    @JsonProperty("responseStatus")
    private ResponseStatus responseStatus;

    @JsonProperty("fileContent")
    private String fileContent;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResponseHeader {

        @JsonProperty("requestId")
        private String requestId;

        @JsonProperty("responseId")
        private String responseId;

        @JsonProperty("timestamp")
        private String timestamp;

        @JsonProperty("serviceVersion")
        private String serviceVersion;

        @JsonProperty("language")
        private Language language;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Language {

        @JsonProperty("code")
        private String code;

        @JsonProperty("designation")
        private String designation;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResponseStatus {

        @JsonProperty("statusCode")
        private String statusCode;
    }
}
