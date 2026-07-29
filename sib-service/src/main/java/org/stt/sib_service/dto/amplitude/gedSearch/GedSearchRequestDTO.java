package org.stt.sib_service.dto.amplitude.gedSearch;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GedSearchRequestDTO {

    @JsonProperty("requestHeader")
    private RequestHeader requestHeader;

    @JsonProperty("getDocumentListRequest")
    private GetDocumentListRequest getDocumentListRequest;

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
    public static class GetDocumentListRequest {

        @JsonProperty("customer")
        private CustomerWrapper customer;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CustomerWrapper {

        @JsonProperty("customer")
        private Customer customer;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Customer {

        @JsonProperty("customerNumber")
        private String customerNumber;
    }
}