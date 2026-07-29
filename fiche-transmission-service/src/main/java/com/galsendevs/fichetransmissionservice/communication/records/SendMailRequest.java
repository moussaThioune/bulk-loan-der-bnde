package com.galsendevs.fichetransmissionservice.communication.records;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.Map;

public record SendMailRequest(
        @NotBlank(message = "Le templateCode est obligatoire")
        String templateCode,

        @NotEmpty(message = "Au moins un destinataire est requis")
        List<@Email String> toList,

        Map<String, String> paramMessage,
        String subject,
        List<String> ccList
) {}