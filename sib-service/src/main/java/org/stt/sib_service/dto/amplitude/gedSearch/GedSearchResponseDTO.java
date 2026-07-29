package org.stt.sib_service.dto.amplitude.gedSearch;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GedSearchResponseDTO {

    @JsonProperty("responseHeader")
    private ResponseHeader responseHeader;

    @JsonProperty("responseStatus")
    private ResponseStatus responseStatus;

    @JsonProperty("documents")
    private List<Document> documents;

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

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Document {

        @JsonProperty("documentCode")
        private String documentCode;

        @JsonProperty("pagingInformation")
        private PagingInformation pagingInformation;

        @JsonProperty("customer")
        private Customer customer;

        @JsonProperty("module")
        private Module module;

        @JsonProperty("fileReference")
        private String fileReference;

        @JsonProperty("documentNature")
        private DocumentNature documentNature;

        @JsonProperty("version")
        private String version;

        @JsonProperty("documentName")
        private String documentName;

        @JsonProperty("documentSituation")
        private String documentSituation;

        @JsonProperty("documentCreationDate")
        private String documentCreationDate;

        @JsonProperty("documentSize")
        private Long documentSize;

        @JsonProperty("stockageIdentifier")
        private String stockageIdentifier;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PagingInformation {

        @JsonProperty("startingIndex")
        private Integer startingIndex;

        @JsonProperty("endingIndex")
        private Integer endingIndex;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Customer {

        @JsonProperty("customerNumber")
        private String customerNumber;

        @JsonProperty("displayedName")
        private String displayedName;

        @JsonProperty("customerType")
        private String customerType;

        @JsonProperty("activeProfile")
        private CodeDesignation activeProfile;

        @JsonProperty("nationalIdentifier")
        private String nationalIdentifier;

        @JsonProperty("customerOfficer")
        private CustomerOfficer customerOfficer;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CodeDesignation {

        @JsonProperty("code")
        private String code;

        @JsonProperty("designation")
        private String designation;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CustomerOfficer {

        @JsonProperty("code")
        private String code;

        @JsonProperty("name")
        private String name;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Module {

        @JsonProperty("code")
        private String code;

        @JsonProperty("name")
        private String name;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DocumentNature {

        @JsonProperty("code")
        private String code;

        @JsonProperty("designation")
        private String designation;
    }
}

