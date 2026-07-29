package org.stt.sib_service.dto.amplitude.ged;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GedDetailRequestDTO {

    @JsonProperty("requestHeader")
    private RequestHeader requestHeader;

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
}

