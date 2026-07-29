package com.galsendevs.fichetransmissionservice.communication.records;
import jakarta.validation.constraints.NotBlank;
import java.util.Map;

public record SendSmsRequest(
        @NotBlank(message = "Le templateCode est obligatoire")
        String templateCode,

        @NotBlank(message = "Le numéro de téléphone est obligatoire")
        String telDst,

        @NotBlank(message = "Le message SMS est obligatoire")
        String message,

        Map<String, String> paramMessage
) {}
