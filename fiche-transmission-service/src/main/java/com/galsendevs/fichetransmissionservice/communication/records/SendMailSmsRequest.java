package com.galsendevs.fichetransmissionservice.communication.records;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.Map;

public record SendMailSmsRequest(
        @NotBlank(message = "Le templateCode est obligatoire")
        String templateCode,

        @NotEmpty(message = "Au moins un destinataire email est requis")
        List<@Email String> toList,

        @NotBlank(message = "Le numéro de téléphone est obligatoire")
        String telDst,

        @NotBlank(message = "Le message SMS est obligatoire")
        String smsMessage,

        Map<String, String> paramMessage
) {}