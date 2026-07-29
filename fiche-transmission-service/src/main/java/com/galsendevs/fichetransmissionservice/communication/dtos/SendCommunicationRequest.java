package com.galsendevs.fichetransmissionservice.communication.dtos;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SendCommunicationRequest {

    private String etabCode;
    private String templateCode;
    private Map<String, String> paramMessage;
    private ComEmail comEmail;
    private ComSms comSms;
    private String typeMessage;
    private String source;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ComEmail {
        private String fromEmailAddress;
        private String fromName;
        private List<String> toList;
        private List<String> ccList;
        private List<String> bccList;
        private String subject;
        private String message;
        private List<String> attachmentList;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ComSms {
        private String senderID;
        private String telDst;
        private String message;
    }
}