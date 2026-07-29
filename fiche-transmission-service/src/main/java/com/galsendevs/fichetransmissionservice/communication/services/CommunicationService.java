package com.galsendevs.fichetransmissionservice.communication.services;
import com.galsendevs.fichetransmissionservice.communication.dtos.CommunicationApiResponse;
import com.galsendevs.fichetransmissionservice.communication.dtos.SendCommunicationRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommunicationService {

    private final RestTemplate restTemplate;

    //@Value("${communication.api.url")
    private String communicationApiUrl;

    //@Value("${communication.etab-code}")
    private String etabCode;

    //@Value("${communication.source}")
    private String source;

    //@Value("${communication.email.from-address}")
    private String fromEmailAddress;

    //@Value("${communication.email.from-name}")
    private String fromName;

    //@Value("${communication.sms.sender-id}")
    private String smsSenderId;


    /**
     * Envoi d'un email via l'API de communication
     *
     * @param templateCode  Code du template à utiliser
     * @param toList        Liste des destinataires
     * @param paramMessage  Paramètres du message (par1, par2, ...)
     * @param subject       Sujet de l'email (optionnel si géré par le template)
     * @param ccList        Liste des destinataires en copie (optionnel)
     */
    public CommunicationApiResponse sendMail(
            String templateCode,
            List<String> toList,
            Map<String, String> paramMessage,
            String subject,
            List<String> ccList) {

        SendCommunicationRequest request = SendCommunicationRequest.builder()
                .etabCode(etabCode)
                .templateCode(templateCode)
                .paramMessage(paramMessage)
                .comEmail(SendCommunicationRequest.ComEmail.builder()
                        .fromEmailAddress(fromEmailAddress)
                        .fromName(fromName)
                        .toList(toList)
                        .ccList(ccList != null ? ccList : List.of())
                        .bccList(List.of())
                        .subject(subject != null ? subject : "")
                        .message("")
                        .attachmentList(List.of())
                        .build())
                .comSms(SendCommunicationRequest.ComSms.builder()
                        .senderID(smsSenderId)
                        .telDst("")
                        .message("")
                        .build())
                .typeMessage("MAIL")
                .source(source)
                .build();

        return callCommunicationApi(request);
    }

    /**
     * Envoi d'un SMS via l'API de communication
     *
     * @param templateCode  Code du template à utiliser
     * @param telDst        Numéro de téléphone du destinataire
     * @param message       Contenu du message SMS
     * @param paramMessage  Paramètres du message (optionnel)
     */
    public CommunicationApiResponse sendSms(
            String templateCode,
            String telDst,
            String message,
            Map<String, String> paramMessage) {

        SendCommunicationRequest request = SendCommunicationRequest.builder()
                .etabCode(etabCode)
                .templateCode(templateCode)
                .paramMessage(paramMessage)
                .comEmail(SendCommunicationRequest.ComEmail.builder()
                        .fromEmailAddress(fromEmailAddress)
                        .fromName(fromName)
                        .toList(List.of())
                        .ccList(List.of())
                        .bccList(List.of())
                        .subject("")
                        .message("")
                        .attachmentList(List.of())
                        .build())
                .comSms(SendCommunicationRequest.ComSms.builder()
                        .senderID(smsSenderId)
                        .telDst(telDst)
                        .message(message)
                        .build())
                .typeMessage("SMS")
                .source(source)
                .build();

        return callCommunicationApi(request);
    }

    /**
     * Envoi d'un Mail ET d'un SMS simultanément
     */
    public CommunicationApiResponse sendMailAndSms(
            String templateCode,
            List<String> toList,
            String telDst,
            String smsMessage,
            Map<String, String> paramMessage) {

        SendCommunicationRequest request = SendCommunicationRequest.builder()
                .etabCode(etabCode)
                .templateCode(templateCode)
                .paramMessage(paramMessage)
                .comEmail(SendCommunicationRequest.ComEmail.builder()
                        .fromEmailAddress(fromEmailAddress)
                        .fromName(fromName)
                        .toList(toList)
                        .ccList(List.of())
                        .bccList(List.of())
                        .subject("")
                        .message("")
                        .attachmentList(List.of())
                        .build())
                .comSms(SendCommunicationRequest.ComSms.builder()
                        .senderID(smsSenderId)
                        .telDst(telDst)
                        .message(smsMessage)
                        .build())
                .typeMessage("MAIL_SMS")
                .source(source)
                .build();

        return callCommunicationApi(request);
    }

    /**
     * Méthode générique : appel HTTP vers l'API externe
     */
    private CommunicationApiResponse callCommunicationApi(SendCommunicationRequest request) {
        log.info("[CommunicationService] Envoi communication - type={}, template={}, etab={}",
                request.getTypeMessage(), request.getTemplateCode(), request.getEtabCode());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<SendCommunicationRequest> entity = new HttpEntity<>(request, headers);

        try {
            ResponseEntity<CommunicationApiResponse> response = restTemplate.exchange(
                    communicationApiUrl,
                    HttpMethod.POST,
                    entity,
                    CommunicationApiResponse.class
            );

            log.info("[CommunicationService] Réponse API - status={}", response.getStatusCode());
            return response.getBody();

        } catch (HttpClientErrorException e) {
            log.error("[CommunicationService] Erreur client 4xx: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Erreur lors de l'envoi de la communication (4xx): " + e.getMessage(), e);

        } catch (HttpServerErrorException e) {
            log.error("[CommunicationService] Erreur serveur 5xx: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Erreur serveur de communication (5xx): " + e.getMessage(), e);

        } catch (Exception e) {
            log.error("[CommunicationService] Erreur inattendue: {}", e.getMessage(), e);
            throw new RuntimeException("Erreur inattendue lors de l'envoi: " + e.getMessage(), e);
        }
    }
}