package com.galsendevs.fichetransmissionservice.communication.controller;
import com.galsendevs.fichetransmissionservice.communication.dtos.CommunicationApiResponse;
import com.galsendevs.fichetransmissionservice.communication.services.CommunicationService;
import com.galsendevs.fichetransmissionservice.communication.records.SendMailRequest;
import com.galsendevs.fichetransmissionservice.communication.records.SendMailSmsRequest;
import com.galsendevs.fichetransmissionservice.communication.records.SendSmsRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;


@Slf4j
@RestController
@RequestMapping("/api/v1/communication")
@RequiredArgsConstructor
@Tag(name = "Communication", description = "Endpoints d'envoi de mails et SMS")
public class CommunicationController {

    private final CommunicationService communicationService;

    @PostMapping("/send-mail")
    @Operation(summary = "Envoyer un email via l'API de communication")
    public ResponseEntity<CommunicationApiResponse> sendMail(
            @Valid @RequestBody SendMailRequest request) {

        log.info("[CommunicationController] sendMail - template={}, to={}",
                request.templateCode(), request.toList());

        CommunicationApiResponse response = communicationService.sendMail(
                request.templateCode(),
                request.toList(),
                request.paramMessage(),
                request.subject(),
                request.ccList()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/send-sms")
    @Operation(summary = "Envoyer un SMS via l'API de communication")
    public ResponseEntity<CommunicationApiResponse> sendSms(
            @Valid @RequestBody SendSmsRequest request) {

        log.info("[CommunicationController] sendSms - template={}, tel={}",
                request.templateCode(), request.telDst());

        CommunicationApiResponse response = communicationService.sendSms(
                request.templateCode(),
                request.telDst(),
                request.message(),
                request.paramMessage()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/send-mail-sms")
    @Operation(summary = "Envoyer un email ET un SMS simultanément")
    public ResponseEntity<CommunicationApiResponse> sendMailAndSms(
            @Valid @RequestBody SendMailSmsRequest request) {

        log.info("[CommunicationController] sendMailAndSms - template={}, to={}, tel={}",
                request.templateCode(), request.toList(), request.telDst());

        CommunicationApiResponse response = communicationService.sendMailAndSms(
                request.templateCode(),
                request.toList(),
                request.telDst(),
                request.smsMessage(),
                request.paramMessage()
        );

        return ResponseEntity.ok(response);
    }
}