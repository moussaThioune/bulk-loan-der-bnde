package org.stt.sib_service.service.amplitude;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.ssl.SSLContextBuilder;
import org.apache.http.util.EntityUtils;
import org.codehaus.jettison.json.JSONArray;
import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;
import org.codehaus.jettison.json.JSONTokener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.stt.sib_service.client.AmplitudeFeignClient;
import org.stt.sib_service.constantes.Constantes;
import org.stt.sib_service.dto.CreateTransferResponseDto;
import org.stt.sib_service.dto.amplitude.*;
import javax.net.ssl.SSLContext;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class AmplitudeService {
    private final SttServicvice sttServicvice;
    @Value("${amp.listes.comptes.uri}")
    private String listesComptesUrl;
    @Value("${amp.url}")
    private String ampUr;
    @Value("${amp.representantUri}")
    private String representantUri;
    @Value("${amp.thirdPartyRepresentantUri}")
    private String thirdPartyRepresentantUri;
    @Value("${amp.customerDetail.uri}")
    private String detailCustomer;
    private final TokenService tokenService;
    @Value("${amp.customerDetail.uri}")
    private String getCustomerByCodeUri;
    @Value("${amp.account.detail.uri}")
    private String getAccountDetailsUri;
    @Value("${amp.url}")
    private String amplitudeBaseUrl;
    @Value("${amp.createAccountUri}")
    private String API_CREATE_COMPTE_URL;

    @Value("${amp.createTransfertUri}")
    private String API_CREATE_TRANSFERT_URL;

    @Value("${amp.userCode}")
    private String API_USER_CODE;

    @Value("${amp.loan.uri}")
    private String API_CREATE_LOAN_URL;
    @Value("${amp.base-url}")
    private String ampBaseUrl;
    private final ObjectMapper objectMapper;
    private final AmplitudeFeignClient amplitudeFeignClient;



    public CreateCompteResultDTO createCompteAmplitude(CreateCompteRequestDTO dto) throws Exception {
        String apiUrl = amplitudeBaseUrl+API_CREATE_COMPTE_URL;
        String accessToken = tokenService.getAccessToken();
        log.info("createCompteAmplitude token : {}", accessToken);

        CreateCompteResultDTO createCompteResultDTO;

        SSLContext sslContext = SSLContextBuilder.create()
                .loadTrustMaterial((chain, authType) -> true)
                .build();

        try (CloseableHttpClient httpClient = HttpClients.custom()
                .setSSLContext(sslContext)
                .setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)
                .build()) {

            HttpPost httpPost = new HttpPost(apiUrl);
            httpPost.setHeader(HttpHeaders.CONTENT_TYPE, "application/json");
            httpPost.setHeader(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken);

            JSONObject requestHeader = new JSONObject();
            requestHeader.put("requestId", UUID.randomUUID().toString());
            requestHeader.put("serviceName", "createAccount");
            requestHeader.put("timestamp", OffsetDateTime.now().toString());
            requestHeader.put("userCode", API_USER_CODE);

            JSONObject createAccountRequest = new JSONObject();
            createAccountRequest.put("branchCode", dto.getBranchCode());
            createAccountRequest.put("currencyCode", dto.getCurrencyCode());
            createAccountRequest.put("customerCode", dto.getCustomerCode());
            createAccountRequest.put("accountType", dto.getAccountType());

            JSONObject requestFlow = new JSONObject();
            requestFlow.put("requestHeader", requestHeader);
            requestFlow.put("createAccountRequest", createAccountRequest);

            JSONObject root = new JSONObject();
            root.put("createAccountRequestFlow", requestFlow);

            httpPost.setEntity(new StringEntity(root.toString(), StandardCharsets.UTF_8));

            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                int statusCode = response.getStatusLine().getStatusCode();
                String rawResponse = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
                log.info("Status HTTP : {}", statusCode);
                log.info("Réponse brute : {}", rawResponse);

                JSONObject json = new JSONObject(rawResponse);

                JSONObject createAccountResponseFlow = json
                        .getJSONObject("Envelope")
                        .getJSONObject("Body")
                        .getJSONObject("createAccountResponseFlow");

                // Vérification du statut
                JSONObject responseStatus = createAccountResponseFlow.getJSONObject("responseStatus");
                Integer statusCodeAmplitude = Integer.parseInt(responseStatus.getString("statusCode"));
                log.info("Amplitude statusCode : {}", statusCodeAmplitude);

                String message = "";
                if(responseStatus.has("messages")) {
                    JSONObject messages = responseStatus.getJSONObject("messages");
                    JSONObject messageLine = messages.getJSONObject("message");
                    message = messageLine.getString("line");
                }

                if(statusCodeAmplitude < 0){
                    createCompteResultDTO = new CreateCompteResultDTO();
                    createCompteResultDTO.setAccountIsCreated(false);
                    createCompteResultDTO.setMessage(message);
                }
                else {
                    // Extraction des données du compte créé
                    JSONObject accountIdentifier = createAccountResponseFlow
                            .getJSONObject("createAccountResponse")
                            .getJSONObject("accountIdentifier");

                    JSONObject internalFormat = accountIdentifier
                            .getJSONObject("identifier")
                            .getJSONObject("internalFormatAccountOurBranch");

                    String numeroCompte = internalFormat.getString("account");
                    String agenceCompte = internalFormat.getJSONObject("branch").getString("code");
                    String designation = internalFormat.getJSONObject("branch").getString("designation");
                    String iban = accountIdentifier
                            .getJSONObject("identifier")
                            .getJSONObject("ibanFormatAccount")
                            .getString("value");
                    String title = accountIdentifier.getString("title");

                    log.info("Compte créé : numeroCompte={}, agence={}, iban={}", numeroCompte, agenceCompte, iban);

                    createCompteResultDTO = CreateCompteResultDTO.builder()
                            .numeroCompte(numeroCompte)
                            .agenceCompte(agenceCompte)
                            .designation(designation)
                            .iban(iban)
                            .title(title)
                            .statusCode(statusCodeAmplitude)
                            .accountIsCreated(true)
                            .message("Compte créé avec succès")
                            .build();
                }
            }
        }

        return createCompteResultDTO;
    }


    public CreateTransferResponseDto createTransferAmplitude(CreateTransferRequestDto dto) throws Exception {
        String apiUrl = amplitudeBaseUrl+API_CREATE_TRANSFERT_URL;
        String accessToken = tokenService.getAccessToken();
        log.info("createTransferAmplitude token : {}", accessToken);

        CreateTransferResponseDto createTransferResponseDto = new CreateTransferResponseDto();

        SSLContext sslContext = SSLContextBuilder.create()
                .loadTrustMaterial((chain, authType) -> true)
                .build();

        try (CloseableHttpClient httpClient = HttpClients.custom()
                .setSSLContext(sslContext)
                .setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)
                .build()) {

            HttpPost httpPost = new HttpPost(apiUrl);
            httpPost.setHeader(HttpHeaders.CONTENT_TYPE, "application/json");
            httpPost.setHeader(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken);

            JSONObject requestHeader = new JSONObject();
            requestHeader.put("requestId", UUID.randomUUID().toString());
            requestHeader.put("serviceName", "createTransfer");
            requestHeader.put("timestamp", OffsetDateTime.now().toString());
            requestHeader.put("userCode", API_USER_CODE);

            JSONObject createTransferRequest = new JSONObject();
            createTransferRequest.put("msgId", sttServicvice.generateMsgId());
            createTransferRequest.put("valueDate", sttServicvice.getDateFormat(LocalDateTime.now(), "yyyy-MM-dd'T'HH:mm:ss"));
            createTransferRequest.put("totalAmount", dto.getTotalAmount());
            createTransferRequest.put("pmtInfId", UUID.randomUUID().toString().replaceAll("-", ""));
            createTransferRequest.put("transactionDate", sttServicvice.getDateFormat(LocalDateTime.now(), "yyyy-MM-dd"));
            createTransferRequest.put("orderedName", dto.getOrderedName());
            createTransferRequest.put("accountToDebited", dto.getAccountToDebited());
            createTransferRequest.put("branchToDebited", dto.getBranchToDebited());
            createTransferRequest.put("instrId", UUID.randomUUID().toString().replaceAll("-", ""));
            createTransferRequest.put("endToEndId", UUID.randomUUID().toString().replaceAll("-", ""));
            createTransferRequest.put("branchToCredited", dto.getBranchToCredited());
            createTransferRequest.put("accountToCredited", dto.getAccountToCredited());
            createTransferRequest.put("benefName", dto.getBenefName());
            createTransferRequest.put("transferReason", dto.getTransferReason());

            JSONObject requestFlow = new JSONObject();
            requestFlow.put("requestHeader", requestHeader);
            requestFlow.put("createTransferRequest", createTransferRequest);

            JSONObject root = new JSONObject();
            root.put("createTransferRequestFlow", requestFlow);

            httpPost.setEntity(new StringEntity(root.toString(), StandardCharsets.UTF_8));

            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                int statusCode = response.getStatusLine().getStatusCode();
                String rawResponse = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
                log.info("createTransferAmplitude Status HTTP : {}", statusCode);
                log.info("createTransferAmplitude Réponse brute : {}", rawResponse);

                JSONObject json = new JSONObject(rawResponse);

                JSONObject createTransferResponseFlow = json
                        .getJSONObject("Envelope")
                        .getJSONObject("Body")
                        .getJSONObject("createTransferResponseFlow");

                // Vérification du statut
                JSONObject responseStatus = createTransferResponseFlow.getJSONObject("responseStatus");
                Integer statusCodeAmplitude = Integer.parseInt(responseStatus.getString("statusCode"));
                String message = "";
                if(responseStatus.has("messages")) {
                    JSONObject messages = responseStatus.getJSONObject("messages");
                    JSONObject messageLine = messages.getJSONObject("message");
                    message = messageLine.getString("line");
                }
                log.info("Amplitude statusCode : {}", statusCodeAmplitude);

                if(statusCodeAmplitude < 0){
                    createTransferResponseDto.setTransferSuccess(false);
                    createTransferResponseDto.setMessage(message);
                }

                JSONObject createTransferResponse = createTransferResponseFlow.getJSONObject("createTransferResponse");
                String pain002 = createTransferResponse.getString("pain002");
                if (!pain002.contains(Constantes.TRANSFER_SUCCESS_TXSTS)) {
                    createTransferResponseDto.setTransferSuccess(false);
                    createTransferResponseDto.setMessage("Amplitude error create transfer. the pain002 has not contains: "+ Constantes.TRANSFER_SUCCESS_TXSTS+", statusCode: "+statusCodeAmplitude+", message: "+message);
                }
            }

            createTransferResponseDto.setTransferSuccess(true);
            createTransferResponseDto.setMessage("Transfert effectué avec succès");
        }
        catch (Exception e) {
            log.error(e.getMessage(), e);
            createTransferResponseDto.setTransferSuccess(false);
            createTransferResponseDto.setMessage(e.getMessage());
        }

        return createTransferResponseDto;
    }

    public CreateLoanResultDTO createLoan(CreateLoanRequestDTO dto) throws Exception {
        String apiUrl = ampBaseUrl+API_CREATE_LOAN_URL;
        String accessToken = tokenService.getAccessToken();
        log.info("createLoan token : {}", accessToken);
        log.info("createLoan DTO : {}", dto);

        SSLContext sslContext = SSLContextBuilder.create()
                .loadTrustMaterial((chain, authType) -> true)
                .build();

        try (CloseableHttpClient httpClient = HttpClients.custom()
                .setSSLContext(sslContext)
                .setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)
                .build()) {
            log.info("HHHHHHHHHHHHHHH ----------> 0 "+apiUrl);
            HttpPost httpPost = new HttpPost(apiUrl);
            httpPost.setHeader(HttpHeaders.CONTENT_TYPE, "application/json");
            httpPost.setHeader(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken);

            JSONObject requestHeader = new JSONObject();
            requestHeader.put("requestId", UUID.randomUUID().toString());
            requestHeader.put("serviceName", "createAmortizableLoan");
            requestHeader.put("timestamp", OffsetDateTime.now().toString());
            requestHeader.put("userCode", "STT");

            JSONObject generalInfos = new JSONObject();
            generalInfos.put("branchCode", dto.getBranchCode());
            generalInfos.put("currencyCode", dto.getCurrencyCode());
            generalInfos.put("loanTypeCode", dto.getLoanTypeCode());
            generalInfos.put("customerCode", dto.getCustomerCode());

            JSONObject indexedRate = new JSONObject();
            indexedRate.put("baseRateCode", dto.getBaseRateCode());
            indexedRate.put("marginValue", dto.getMarginValue());

            JSONObject interestInformation = new JSONObject();
            interestInformation.put("indexedRate", indexedRate);

            JSONObject loanFileDescription = new JSONObject();
            loanFileDescription.put("establishmentDate", dto.getEstablishmentDate());
            loanFileDescription.put("firstInstallmentDate", dto.getFirstInstallmentDate());
            loanFileDescription.put("installmentsNumber", dto.getInstallmentsNumber());
            loanFileDescription.put("calculationBasedOnRealNumber", dto.getCalculationBasedOnRealNumber());
            loanFileDescription.put("deferralPeriodManagement", dto.getDeferralPeriodManagement());
            loanFileDescription.put("interestType", dto.getInterestType());
            loanFileDescription.put("interestInformation", interestInformation);
            loanFileDescription.put("scheduleType", dto.getScheduleType());
            loanFileDescription.put("periodicityUnit", dto.getPeriodicityUnit());
            loanFileDescription.put("realAnnualNumberOfDays", dto.getRealAnnualNumberOfDays());
            loanFileDescription.put("periodUsedForCalculationInterestUnpaidAmount",
                    dto.getPeriodUsedForCalculationInterestUnpaidAmount());

            JSONObject capital = new JSONObject();
            capital.put("capitalAmount", dto.getCapitalAmount());
            capital.put("capitalMaturity", dto.getCapitalMaturity());
            capital.put("capitalPeriodicity", dto.getCapitalPeriodicity());

            JSONObject interest = new JSONObject();
            interest.put("interestRate", dto.getInterestRate());
            interest.put("interestMaturity", dto.getInterestMaturity());
            interest.put("interestPeriodicity", dto.getInterestPeriodicity());

            JSONObject feesAmountOrRate = new JSONObject();
            feesAmountOrRate.put("rate", dto.getFeesRate());

            JSONObject fees = new JSONObject();
            fees.put("feesAmountOrRate", feesAmountOrRate);
            fees.put("feesMaturity", dto.getFeesMaturity());
            fees.put("feesPeriodicity", dto.getFeesPeriodicity());
            fees.put("feesCollectionMethod", dto.getFeesCollectionMethod());

            JSONObject loanFileAccessories = new JSONObject();
            loanFileAccessories.put("capital", capital);
            loanFileAccessories.put("interest", interest);
            loanFileAccessories.put("fees", fees);

            JSONObject customerOrThirdPartyCode = new JSONObject();
            customerOrThirdPartyCode.put("customerCode", dto.getCustomerCode());

            JSONObject actor = new JSONObject();
            actor.put("actorType", dto.getActorType());
            actor.put("customerOrThirdPartyCode", customerOrThirdPartyCode);
            actor.put("paymentMethod", dto.getPaymentMethod());
            actor.put("distributedRate", dto.getDistributedRate());

            JSONObject loanFileInstallmentDistribution = new JSONObject();
            loanFileInstallmentDistribution.put("actor", actor);

            JSONObject repaymentAccount = new JSONObject();
            repaymentAccount.put("branch", dto.getRepaymentBranch());
            repaymentAccount.put("currency", dto.getRepaymentCurrency());
            repaymentAccount.put("account", dto.getRepaymentAccount());

            JSONObject bankAccount = new JSONObject();
            bankAccount.put("repaymentAccount", repaymentAccount);

            JSONObject loanFileRepaymentInformation = new JSONObject();
            loanFileRepaymentInformation.put("bankAccount", bankAccount);

            JSONObject createAmortizableLoanRequest = new JSONObject();
            createAmortizableLoanRequest.put("loanFileGeneralInformations", generalInfos);
            createAmortizableLoanRequest.put("loanFileDescription", loanFileDescription);
            createAmortizableLoanRequest.put("loanFileAccessories", loanFileAccessories);
            createAmortizableLoanRequest.put("loanFileInstallmentDistribution", loanFileInstallmentDistribution);
            createAmortizableLoanRequest.put("loanFileRepaymentInformation", loanFileRepaymentInformation);

            JSONObject requestFlow = new JSONObject();
            requestFlow.put("requestHeader", requestHeader);
            requestFlow.put("createAmortizableLoanRequest", createAmortizableLoanRequest);

            JSONObject root = new JSONObject();
            root.put("createAmortizableLoanRequestFlow", requestFlow);

            log.info("createLoan request body : {}", root.toString());
            httpPost.setEntity(new StringEntity(root.toString(), StandardCharsets.UTF_8));
            log.info("HHHHHHHHHHHHHHH ----------> 1");
            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                log.info("HHHHHHHHHHHHHHH ----------> 2");
                int statusCode = response.getStatusLine().getStatusCode();
                String rawResponse = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
                log.info("Status HTTP : {}", statusCode);
                log.info("Réponse brute : {}", rawResponse);

                JSONObject json = new JSONObject(rawResponse);

                JSONObject responseFlow = json
                        .getJSONObject("Envelope")
                        .getJSONObject("Body")
                        .getJSONObject("createAmortizableLoanResponseFlow");

                JSONObject responseStatus = responseFlow.getJSONObject("responseStatus");
                Integer statusCodeAmplitude = Integer.parseInt(responseStatus.getString("statusCode"));
                log.info("Amplitude statusCode : {}", statusCodeAmplitude);

                String message = "";
                if(responseStatus.has("messages")) {
                    JSONObject messages = responseStatus.getJSONObject("messages");
                    JSONObject messageLine = messages.getJSONObject("message");
                    message = messageLine.getString("line");
                }

                if(statusCodeAmplitude < 0){
                    return CreateLoanResultDTO.builder()
                            .statusCode(String.valueOf(statusCodeAmplitude))
                            .message(message)
                            .build();
                }

                JSONObject loanResponse = responseFlow.getJSONObject("createAmortizableLoanResponse");
                JSONObject loanIdentifier = loanResponse.getJSONObject("amortizableLoanIdentifier");
                String loanNumber = loanIdentifier.optString("fileNumber");
                String orderNumber = loanIdentifier.optString("orderNumber");
                String amendmentNumber = loanIdentifier.optString("amendmentNumber");
                String agence = loanIdentifier.optJSONObject("branch").getString("code");


                return CreateLoanResultDTO.builder()
                        .loanNumber(loanNumber)
                        .branchCode(agence)
                        .orderNumber(orderNumber)
                        .amendmentNumber(amendmentNumber)
                        .statusCode(String.valueOf(statusCodeAmplitude))
                        .message("Crédit créé avec succès")
                        .build();
            }
        }
    }

    private String extractAmplitudeErrorMessages(JSONObject responseStatus) {
        try {
            JSONObject messages = responseStatus.getJSONObject("messages");
            Object messageObj = messages.get("message");
            StringBuilder sb = new StringBuilder();

            if (messageObj instanceof JSONArray messageArray) {
                for (int i = 0; i < messageArray.length(); i++) {
                    appendErrorMessage(sb, messageArray.getJSONObject(i));
                }
            } else if (messageObj instanceof JSONObject msg) {
                appendErrorMessage(sb, msg);
            }

            String result = sb.toString().replaceAll("\\s*\\|\\s*$", "").trim();
            return result.isEmpty() ? "Erreur inconnue dans la réponse Amplitude" : result;

        } catch (Exception e) {
            log.error("Erreur parsing message Amplitude", e);
            return "Erreur inconnue dans la réponse Amplitude";
        }
    }

    private void appendErrorMessage(StringBuilder sb, JSONObject msg) {
        String nature = msg.optString("nature", "");
        String code = msg.optString("code", "");
        String line = msg.optString("line", "");
        if ("ERROR".equals(nature) && !line.isBlank()) {
            sb.append(String.format("[%s] code=%s - %s | ", nature, code, line));
        }
    }


    public CancelFundReservationResultDTO cancelReservation(CancelFundReservationRequestDTO dto) throws Exception {
        log.info("cancelReservation : branch={}, operation={}, event={}, nature={}",
                dto.getBranch(), dto.getOperation(), dto.getEvent(), dto.getNature());

        String accessToken = tokenService.getAccessToken();
        log.info("cancelReservation token : {}", accessToken);

        JSONObject requestHeader = new JSONObject();
        requestHeader.put("requestId", UUID.randomUUID().toString());
        requestHeader.put("serviceName", "cancelFundReservation");
        requestHeader.put("timestamp", OffsetDateTime.now().toString());
        requestHeader.put("userCode", "STT");

        JSONObject fundReservationID = new JSONObject();
        fundReservationID.put("branch", dto.getBranch());
        fundReservationID.put("operation", dto.getOperation());
        fundReservationID.put("event", dto.getEvent());
        fundReservationID.put("nature", dto.getNature());

        JSONObject fundReservationIdentifier = new JSONObject();
        fundReservationIdentifier.put("fundReservationID", fundReservationID);

        JSONObject cancelFundReservationRequest = new JSONObject();
        cancelFundReservationRequest.put("fundReservationIdentifier", fundReservationIdentifier);

        JSONObject requestFlow = new JSONObject();
        requestFlow.put("requestHeader", requestHeader);
        requestFlow.put("cancelFundReservationRequest", cancelFundReservationRequest);

        JSONObject root = new JSONObject();
        root.put("cancelFundReservationRequestFlow", requestFlow);

        log.info("cancelReservation request body : {}", root.toString());

        ResponseEntity<String> response = amplitudeFeignClient.cancelFundReservation(
                "Bearer " + accessToken,
                root.toString()
        );

        String rawResponse = response.getBody();
        log.info("cancelReservation réponse brute : {}", rawResponse);

        JSONObject json = new JSONObject(rawResponse);

        JSONObject responseFlow = json
                .getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("cancelFundReservationResponseFlow");

        JSONObject responseStatus = responseFlow.getJSONObject("responseStatus");
        String statusCodeAmplitude = responseStatus.getString("statusCode");
        log.info("Amplitude statusCode : {}", statusCodeAmplitude);

        if ("-1".equals(statusCodeAmplitude)) {
            String errorMessage = extractAmplitudeErrorMessage(responseStatus);
            log.error("Erreur Amplitude cancelReservation : {}", errorMessage);
            throw new RuntimeException(errorMessage);
        }

        return CancelFundReservationResultDTO.builder()
                .statusCode(statusCodeAmplitude)
                .message("Réservation annulée avec succès")
                //
                // .rawResponse(rawResponse)
                .build();
    }


    public GetAmortizableLoanDetailResultDTO getAmortizableLoanDetail(GetAmortizableLoanDetailRequestDTO dto) throws Exception {
        log.info("getAmortizableLoanDetail : branchCode={}, fileNumber={}, orderNumber={}, amendmentNumber={}",
                dto.getBranchCode(), dto.getFileNumber(), dto.getOrderNumber(), dto.getAmendmentNumber());

        String accessToken = tokenService.getAccessToken();
        log.info("getAmortizableLoanDetail token : {}", accessToken);

        JSONObject requestHeader = new JSONObject();
        requestHeader.put("requestId", UUID.randomUUID().toString());
        requestHeader.put("serviceName", "getAmortizableLoanDetail");
        requestHeader.put("timestamp", OffsetDateTime.now().toString());
        requestHeader.put("userCode", "STT");

        JSONObject amortizableLoanIdentifier = new JSONObject();
        amortizableLoanIdentifier.put("branchCode", dto.getBranchCode());
        amortizableLoanIdentifier.put("fileNumber", dto.getFileNumber());
        amortizableLoanIdentifier.put("orderNumber", dto.getOrderNumber());
        amortizableLoanIdentifier.put("amendmentNumber", dto.getAmendmentNumber());

        JSONObject getAmortizableLoanDetailRequest = new JSONObject();
        getAmortizableLoanDetailRequest.put("amortizableLoanIdentifier", amortizableLoanIdentifier);

        JSONObject requestFlow = new JSONObject();
        requestFlow.put("requestHeader", requestHeader);
        requestFlow.put("getAmortizableLoanDetailRequest", getAmortizableLoanDetailRequest);

        JSONObject root = new JSONObject();
        root.put("getAmortizableLoanDetailRequestFlow", requestFlow);

        log.info("getAmortizableLoanDetail request body : {}", root.toString());

        ResponseEntity<String> response = amplitudeFeignClient.getAmortizableLoanDetail(
                "Bearer " + accessToken,
                root.toString()
        );

        String rawResponse = response.getBody();
        log.info("getAmortizableLoanDetail réponse brute : {}", rawResponse);

        JSONObject json = new JSONObject(rawResponse);

        JSONObject responseFlow = json
                .getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getAmortizableLoanDetailResponseFlow");

        JSONObject responseStatus = responseFlow.getJSONObject("responseStatus");
        String statusCodeAmplitude = responseStatus.getString("statusCode");
        log.info("Amplitude statusCode : {}", statusCodeAmplitude);

        if ("-1".equals(statusCodeAmplitude)) {
            String errorMessage = extractAmplitudeErrorMessage(responseStatus);
            log.error("Erreur Amplitude getAmortizableLoanDetail : {}", errorMessage);
            throw new RuntimeException(errorMessage);
        }

        return GetAmortizableLoanDetailResultDTO.builder()
                .statusCode(statusCodeAmplitude)
                .rawResponse(rawResponse)
                .build();
    }


    public CreateFinalValidationStepResultDTO createFinalValidationStep(CreateFinalValidationStepRequestDTO dto) throws Exception {
        log.info("createFinalValidationStep : branchCode={}, fileNumber={}, orderNumber={}, amendmentNumber={}",
                dto.getBranchCode(), dto.getFileNumber(), dto.getOrderNumber(), dto.getAmendmentNumber());

        String accessToken = tokenService.getAccessToken();
        log.info("createFinalValidationStep token : {}", accessToken);

        JSONObject requestHeader = new JSONObject();
        requestHeader.put("requestId", UUID.randomUUID().toString());
        requestHeader.put("serviceName", "createAmortizableLoanFinalValidationStep");
        requestHeader.put("timestamp", OffsetDateTime.now().toString());
        requestHeader.put("userCode", "STT");

        JSONObject amortizableLoanIdentifier = new JSONObject();
        amortizableLoanIdentifier.put("branchCode", dto.getBranchCode());
        amortizableLoanIdentifier.put("fileNumber", dto.getFileNumber());
        amortizableLoanIdentifier.put("orderNumber", dto.getOrderNumber());
        amortizableLoanIdentifier.put("amendmentNumber", dto.getAmendmentNumber());

        // ---- createAmortizableLoanFinalValidationStepRequest ----
        JSONObject createAmortizableLoanFinalValidationStepRequest = new JSONObject();
        createAmortizableLoanFinalValidationStepRequest.put("amortizableLoanIdentifier", amortizableLoanIdentifier);
        createAmortizableLoanFinalValidationStepRequest.put("customerStoppageOverride", dto.getCustomerStoppageOverride());
        createAmortizableLoanFinalValidationStepRequest.put("chargeRepaymentMethodAtImplementation", dto.getChargeRepaymentMethodAtImplementation());

        JSONObject requestFlow = new JSONObject();
        requestFlow.put("requestHeader", requestHeader);
        requestFlow.put("createAmortizableLoanFinalValidationStepRequest", createAmortizableLoanFinalValidationStepRequest);

        JSONObject root = new JSONObject();
        root.put("createAmortizableLoanFinalValidationStepRequestFlow", requestFlow);

        log.info("createFinalValidationStep request body : {}", root.toString());

        ResponseEntity<String> response = amplitudeFeignClient.createAmortizableLoanFinalValidationStep(
                "Bearer " + accessToken,
                root.toString()
        );

        String rawResponse = response.getBody();
        log.info("createFinalValidationStep réponse brute : {}", rawResponse);

        JSONObject json = new JSONObject(rawResponse);

        JSONObject responseFlow = json
                .getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("createAmortizableLoanFinalValidationStepResponseFlow");

        JSONObject responseStatus = responseFlow.getJSONObject("responseStatus");
        Integer statusCodeAmplitude = Integer.parseInt(responseStatus.getString("statusCode"));
        log.info("Amplitude statusCode : {}", statusCodeAmplitude);

        String message = "";
        if(responseStatus.has("messages")) {
            JSONObject messages = responseStatus.getJSONObject("messages");
            JSONObject messageLine = messages.getJSONObject("message");
            message = messageLine.getString("line");
        }

        if(statusCodeAmplitude < 0){
            return CreateFinalValidationStepResultDTO.builder()
                    .statusCode(String.valueOf(statusCodeAmplitude))
                    .message(message)
                    .rawResponse(rawResponse)
                    .build();
        }
        else {
            return CreateFinalValidationStepResultDTO.builder()
                    .statusCode(String.valueOf(statusCodeAmplitude))
                    .message("Validation intermédiaire effectuée avec succès")
                    .rawResponse(rawResponse)
                    .build();
        }
    }


    public CreateIntermediateValidationStepResultDTO createIntermediateValidationStep(
            CreateIntermediateValidationStepRequestDTO dto) throws Exception {

        log.info("createIntermediateValidationStep : branchCode={}, fileNumber={}, orderNumber={}, amendmentNumber={}, validationType={}",
                dto.getBranchCode(), dto.getFileNumber(), dto.getOrderNumber(),
                dto.getAmendmentNumber(), dto.getValidationType());

        String accessToken = tokenService.getAccessToken();
        log.info("createIntermediateValidationStep token : {}", accessToken);

        JSONObject requestHeader = new JSONObject();
        requestHeader.put("requestId", UUID.randomUUID().toString());
        requestHeader.put("serviceName", "createAmortizableLoanIntermediateValidationStep");
        requestHeader.put("timestamp", OffsetDateTime.now().toString());
        requestHeader.put("userCode", "STT");

        JSONObject amortizableLoanIdentifier = new JSONObject();
        amortizableLoanIdentifier.put("branchCode", dto.getBranchCode());
        amortizableLoanIdentifier.put("fileNumber", dto.getFileNumber());
        amortizableLoanIdentifier.put("orderNumber", dto.getOrderNumber());
        amortizableLoanIdentifier.put("amendmentNumber", dto.getAmendmentNumber());

        JSONObject createAmortizableLoanIntermediateValidationStepRequest = new JSONObject();
        createAmortizableLoanIntermediateValidationStepRequest.put("amortizableLoanIdentifier", amortizableLoanIdentifier);
        createAmortizableLoanIntermediateValidationStepRequest.put("validationType", dto.getValidationType());

        JSONObject requestFlow = new JSONObject();
        requestFlow.put("requestHeader", requestHeader);
        requestFlow.put("createAmortizableLoanIntermediateValidationStepRequest",
                createAmortizableLoanIntermediateValidationStepRequest);

        JSONObject root = new JSONObject();
        root.put("createAmortizableLoanIntermediateValidationStepRequestFlow", requestFlow);

        log.info("createIntermediateValidationStep request body : {}", root.toString());

        ResponseEntity<String> response = amplitudeFeignClient.createAmortizableLoanIntermediateValidationStep(
                "Bearer " + accessToken,
                root.toString()
        );

        String rawResponse = response.getBody();
        log.info("createIntermediateValidationStep réponse brute : {}", rawResponse);

        JSONObject json = new JSONObject(rawResponse);

        JSONObject responseFlow = json
                .getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("createAmortizableLoanIntermediateValidationStepResponseFlow");

        JSONObject responseStatus = responseFlow.getJSONObject("responseStatus");
        Integer statusCodeAmplitude = Integer.parseInt(responseStatus.getString("statusCode"));
        log.info("Amplitude statusCode : {}", statusCodeAmplitude);

        String message = "";
        if(responseStatus.has("messages")) {
            JSONObject messages = responseStatus.getJSONObject("messages");
            JSONObject messageLine = messages.getJSONObject("message");
            message = messageLine.getString("line");
        }

        if(statusCodeAmplitude < 0){
            return CreateIntermediateValidationStepResultDTO.builder()
                    .statusCode(String.valueOf(statusCodeAmplitude))
                    .message(message)
                    .rawResponse(rawResponse)
                    .build();
        }
        else {
            return CreateIntermediateValidationStepResultDTO.builder()
                    .statusCode(String.valueOf(statusCodeAmplitude))
                    .message("Validation intermédiaire effectuée avec succès")
                    .rawResponse(rawResponse)
                    .build();
        }
    }


    public CreateFundsReleaseResultDTO createFundsRelease(CreateFundsReleaseRequestDTO dto) throws Exception {
        log.info("createFundsRelease : branchCode={}, fileNumber={}, orderNumber={}, amendmentNumber={}",
                dto.getBranchCode(), dto.getFileNumber(), dto.getOrderNumber(), dto.getAmendmentNumber());

        String accessToken = tokenService.getAccessToken();
        log.info("createFundsRelease token : {}", accessToken);

        JSONObject requestHeader = new JSONObject();
        requestHeader.put("requestId", UUID.randomUUID().toString());
        requestHeader.put("serviceName", "createAmortizableLoanFundsRelease");
        requestHeader.put("timestamp", OffsetDateTime.now().toString());
        requestHeader.put("userCode", "STT");

        JSONObject amortizableLoanIdentifier = new JSONObject();
        amortizableLoanIdentifier.put("branchCode", dto.getBranchCode());
        amortizableLoanIdentifier.put("fileNumber", dto.getFileNumber());
        amortizableLoanIdentifier.put("orderNumber", dto.getOrderNumber());
        amortizableLoanIdentifier.put("amendmentNumber", dto.getAmendmentNumber());

        JSONObject customerPaymentMethod = new JSONObject();
        customerPaymentMethod.put("customerPaymentMethod", dto.getCustomerPaymentMethod());

        JSONObject fundsReleaseMethodInformation = new JSONObject();
        fundsReleaseMethodInformation.put("paymentMethod", customerPaymentMethod);

        JSONObject createAmortizableLoanFundsReleaseRequest = new JSONObject();
        createAmortizableLoanFundsReleaseRequest.put("amortizableLoanIdentifier", amortizableLoanIdentifier);
        createAmortizableLoanFundsReleaseRequest.put("fundsReleaseMethodInformation", fundsReleaseMethodInformation);
        createAmortizableLoanFundsReleaseRequest.put("customerStoppageOverride", dto.getCustomerStoppageOverride());

        JSONObject requestFlow = new JSONObject();
        requestFlow.put("requestHeader", requestHeader);
        requestFlow.put("createAmortizableLoanFundsReleaseRequest", createAmortizableLoanFundsReleaseRequest);

        JSONObject root = new JSONObject();
        root.put("createAmortizableLoanFundsReleaseRequestFlow", requestFlow);

        log.info("createFundsRelease request body : {}", root.toString());

        ResponseEntity<String> response = amplitudeFeignClient.createAmortizableLoanFundsRelease(
                "Bearer " + accessToken,
                root.toString()
        );

        String rawResponse = response.getBody();
        log.info("createFundsRelease réponse brute : {}", rawResponse);

        JSONObject json = new JSONObject(rawResponse);

        JSONObject responseFlow = json
                .getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("createAmortizableLoanFundsReleaseResponseFlow");

        JSONObject responseStatus = responseFlow.getJSONObject("responseStatus");
        String statusCodeAmplitude = responseStatus.getString("statusCode");
        log.info("Amplitude statusCode : {}", statusCodeAmplitude);

        if ("-1".equals(statusCodeAmplitude)) {
            String errorMessage = extractAmplitudeErrorMessage(responseStatus);
            log.error("Erreur Amplitude createFundsRelease : {}", errorMessage);
            throw new RuntimeException(errorMessage);
        }

        return CreateFundsReleaseResultDTO.builder()
                .statusCode(statusCodeAmplitude)
                //.message("Déblocage des fonds créé avec succès")
                .rawResponse(rawResponse)
                .build();
    }


    //avec la bonne reponse

    public CreateFundReservationResultDTO createFundReservation(CreateFundReservationRequestDTO dto) throws Exception {
        log.info("createFundReservation : branch={}, account={}, amount={}, maturityDate={}",
                dto.getBranch(), dto.getAccountNumber(), dto.getAmount(), dto.getMaturityDate());

        String accessToken = tokenService.getAccessToken();
        log.info("createFundReservation token : {}", accessToken);

        JSONObject requestHeader = new JSONObject();
        requestHeader.put("requestId", UUID.randomUUID().toString());
        requestHeader.put("serviceName", "createFundReservation");
        requestHeader.put("timestamp", OffsetDateTime.now().toString());
        requestHeader.put("userCode", "STT");

        JSONObject account = new JSONObject();
        account.put("branch", dto.getAccountBranch());
        account.put("currency", dto.getAccountCurrency());
        account.put("account", dto.getAccountNumber());

        JSONObject createFundReservationRequest = new JSONObject();
        createFundReservationRequest.put("account", account);
        createFundReservationRequest.put("branch", dto.getBranch());
        createFundReservationRequest.put("amount", dto.getAmount());
        createFundReservationRequest.put("maturityDate", dto.getMaturityDate());

        JSONObject requestFlow = new JSONObject();
        requestFlow.put("requestHeader", requestHeader);
        requestFlow.put("createFundReservationRequest", createFundReservationRequest);

        JSONObject root = new JSONObject();
        root.put("createFundReservationRequestFlow", requestFlow);

        log.info("createFundReservation request body : {}", root.toString());


        ResponseEntity<String> response = amplitudeFeignClient.createFundReservation(
                "Bearer " + accessToken,
                root.toString()
        );

        String rawResponse = response.getBody();
        log.info("createFundReservation réponse brute : {}", rawResponse);

        JSONObject json = new JSONObject(rawResponse);

        JSONObject responseFlow = json
                .getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("createFundReservationResponseFlow");

        JSONObject responseStatus = responseFlow.getJSONObject("responseStatus");
        String statusCodeAmplitude = responseStatus.getString("statusCode");
        log.info("Amplitude statusCode : {}", statusCodeAmplitude);

        if (!"0".equals(statusCodeAmplitude)) {
            String errorMessage = extractAmplitudeErrorMessage(responseStatus);
            log.error("Erreur Amplitude createFundReservation : {}", errorMessage);
            throw new RuntimeException(errorMessage);
        }

        JSONObject fundReservationResponse = responseFlow.getJSONObject("createFundReservationResponse");
        JSONObject fundReservationIdentifier = fundReservationResponse.getJSONObject("fundReservationIdentifier");

        String fundReservationBranch = fundReservationIdentifier.getJSONObject("branch").getString("code");
        String fundReservationBranchDesignation = fundReservationIdentifier.getJSONObject("branch").getString("designation");
        String operationCode = fundReservationIdentifier.getJSONObject("operation").getString("code");
        String operationDesignation = fundReservationIdentifier.getJSONObject("operation").getString("designation");
        String event = fundReservationIdentifier.getString("event");
        String nature = fundReservationIdentifier.getString("nature");
        String state = fundReservationResponse.getString("state");

        JSONObject availableBalance = fundReservationResponse.getJSONObject("availableBalance");
        String availableBalanceAmount = availableBalance.getString("amount");
        String availableBalanceCurrency = availableBalance
                .getJSONObject("currency")
                .getJSONObject("currency")
                .getString("alphaCode");

        log.info("Réservation créée : event={}, nature={}, state={}, balance={}",
                event, nature, state, availableBalanceAmount);

        return CreateFundReservationResultDTO.builder()
                .statusCode(statusCodeAmplitude)
                .fundReservationBranch(fundReservationBranch)
                .fundReservationBranchDesignation(fundReservationBranchDesignation)
                .operationCode(operationCode)
                .operationDesignation(operationDesignation)
                .event(event)
                .nature(nature)
                .state(state)
                .availableBalanceAmount(availableBalanceAmount)
                .availableBalanceCurrency(availableBalanceCurrency)
                //  .message("Réservation de fonds créée avec succès")
               // .rawResponse(rawResponse)
                .build();
    }


    public InstallmentPlanSimulationResultDTO simulate(
            InstallmentPlanSimulationRequestDTO dto) throws Exception {

        log.info("simulate : customerCode={}, capital={}, installments={}, rate={}",
                dto.getCustomerCode(), dto.getCapitalAmount(),
                dto.getInstallmentsNumber(), dto.getInterestRate());

        String accessToken = tokenService.getAccessToken();
        log.info("simulate token : {}", accessToken);

        JSONObject requestHeader = new JSONObject();
        requestHeader.put("requestId", UUID.randomUUID().toString());
        requestHeader.put("serviceName", "getAmortizableLoanInstallmentPlanSimulationDetail");
        requestHeader.put("timestamp", OffsetDateTime.now().toString());
        requestHeader.put("originalName", "BulkLoanService");
        requestHeader.put("originalId", UUID.randomUUID().toString());
        requestHeader.put("originalTimestamp", OffsetDateTime.now().toString());
        requestHeader.put("languageCode", "fr");
        requestHeader.put("userCode", "MMMB");
        requestHeader.put("channelCode", "WEB");

        JSONObject loanFileGeneralInformation = new JSONObject();
        loanFileGeneralInformation.put("branchCode", dto.getBranchCode());
        loanFileGeneralInformation.put("loanTypeCode", dto.getLoanTypeCode());
        loanFileGeneralInformation.put("currencyCode", dto.getCurrencyCode());
        loanFileGeneralInformation.put("customerCode", dto.getCustomerCode());

        JSONObject indexedRate = new JSONObject();
        indexedRate.put("baseRateCode", dto.getBaseRateCode());
        indexedRate.put("marginValue", dto.getMarginValue());

        JSONObject interestInformation = new JSONObject();
        interestInformation.put("indexedRate", indexedRate);

        JSONObject loanFileDescription = new JSONObject();
        loanFileDescription.put("establishmentDate", dto.getEstablishmentDate());
        loanFileDescription.put("firstInstallmentDate", dto.getFirstInstallmentDate());
        loanFileDescription.put("lastInstallmentDate", dto.getLastInstallmentDate());
        loanFileDescription.put("installmentsNumber", dto.getInstallmentsNumber());
        loanFileDescription.put("calculationBasedOnRealNumber", dto.getCalculationBasedOnRealNumber());
        loanFileDescription.put("deferralPeriodManagement", dto.getDeferralPeriodManagement());
        loanFileDescription.put("interestType", dto.getInterestType());
        loanFileDescription.put("interestInformation", interestInformation);
        loanFileDescription.put("scheduleType", dto.getScheduleType());
        loanFileDescription.put("realAnnualNumberOfDays", dto.getRealAnnualNumberOfDays());

        JSONObject capital = new JSONObject();
        capital.put("capitalAmount", dto.getCapitalAmount());
        capital.put("capitalMaturity", dto.getCapitalMaturity());
        capital.put("capitalPeriodicity", dto.getCapitalPeriodicity());

        JSONObject interest = new JSONObject();
        interest.put("interestRate", dto.getInterestRate());
        interest.put("interestMaturity", dto.getInterestMaturity());
        interest.put("interestPeriodicity", dto.getInterestPeriodicity());

        JSONObject feesAmountOrRate = new JSONObject();
        if (dto.getFeesRate() != null) {
            feesAmountOrRate.put("rate", dto.getFeesRate());
        } else if (dto.getFeesAmount() != null) {
            feesAmountOrRate.put("amount", dto.getFeesAmount());
        }

        JSONObject fees = new JSONObject();
        fees.put("feesCollectionMethod", dto.getFeesCollectionMethod());
        fees.put("feesPeriodicity", dto.getFeesPeriodicity());
        fees.put("feesMaturity", dto.getFeesMaturity());
        fees.put("feesAmountOrRate", feesAmountOrRate);

        JSONObject loanFileAccessories = new JSONObject();
        loanFileAccessories.put("capital", capital);
        loanFileAccessories.put("interest", interest);
        loanFileAccessories.put("fees", fees);

        JSONObject simulationDetailRequest = new JSONObject();
        simulationDetailRequest.put("loanFileGeneralInformation", loanFileGeneralInformation);
        simulationDetailRequest.put("loanFileDescription", loanFileDescription);
        simulationDetailRequest.put("loanFileAccessories", loanFileAccessories);

        JSONObject requestFlow = new JSONObject();
        requestFlow.put("requestHeader", requestHeader);
        requestFlow.put("getAmortizableLoanInstallmentPlanSimulationDetailRequest", simulationDetailRequest);

        JSONObject root = new JSONObject();
        root.put("getAmortizableLoanInstallmentPlanSimulationDetailRequestFlow", requestFlow);

        log.info("simulate request body : {}", root.toString());

        ResponseEntity<String> response = amplitudeFeignClient
                .getAmortizableLoanInstallmentPlanSimulationDetail(
                        "Bearer " + accessToken,
                        root.toString()
                );

        String rawResponse = response.getBody();
        log.info("simulate réponse brute : {}", rawResponse);

        JSONObject json = new JSONObject(rawResponse);

        JSONObject responseFlow = json
                .getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getAmortizableLoanInstallmentPlanSimulationDetailResponseFlow");

        JSONObject responseStatus = responseFlow.getJSONObject("responseStatus");
        String statusCode = responseStatus.getString("statusCode");
        log.info("Amplitude statusCode : {}", statusCode);

        if ("-1".equals(statusCode)) {
            String errorMessage = extractAmplitudeErrorMessage(responseStatus);
            log.error("Erreur Amplitude simulate : {}", errorMessage);
            throw new RuntimeException(errorMessage);
        }

        JSONObject detailResponse = responseFlow
                .getJSONObject("getAmortizableLoanInstallmentPlanSimulationDetailResponse");

        JSONObject loanFileCalculation = detailResponse.getJSONObject("loanFileCalculation");

        String establishmentDate = loanFileCalculation.getString("establishmentDate");
        String firstInstallmentDate = loanFileCalculation.getString("firstInstallmentDate");
        String lastInstallmentDate = loanFileCalculation.getString("lastInstallmentDate");
        String installmentsNumber = loanFileCalculation.getString("installmentsNumber");
        String interestRateResult = loanFileCalculation.getString("interestRate");
        String feesAmountResult = loanFileCalculation.getString("feesAmount");
        String constantInstallmentAmount = loanFileCalculation.getString("constantInstallmentAmount");

        JSONObject apr = loanFileCalculation.getJSONObject("annualPercentageRate");
        String annualPercentageRate = apr.getString("annualPercentageRate");
        String proRataAPR = apr.getString("proRataAPR");

        log.info("Simulation créée : installments={}, rate={}, monthlyAmount={}",
                installmentsNumber, interestRateResult, constantInstallmentAmount);

        JSONObject loanFileInstallments = detailResponse.getJSONObject("loanFileInstallments");
        List<InstallmentPlanSimulationResultDTO.InstallmentDTO> installments = parseInstallments(loanFileInstallments);

        return InstallmentPlanSimulationResultDTO.builder()
                .statusCode(statusCode)
                .establishmentDate(establishmentDate)
                .firstInstallmentDate(firstInstallmentDate)
                .lastInstallmentDate(lastInstallmentDate)
                .installmentsNumber(installmentsNumber)
                .interestRate(interestRateResult)
                .feesAmount(feesAmountResult)
                .constantInstallmentAmount(constantInstallmentAmount)
                .annualPercentageRate(annualPercentageRate)
                .proRataAPR(proRataAPR)
                .installments(installments)
                .message("Simulation de plan d'amortissement réalisée avec succès")
                .build();
    }


    private List<InstallmentPlanSimulationResultDTO.InstallmentDTO> parseInstallments(JSONObject loanFileInstallments) throws JSONException {
        List<InstallmentPlanSimulationResultDTO.InstallmentDTO> result = new ArrayList<>();
        Object installmentRaw = loanFileInstallments.get("installment");

        if (installmentRaw instanceof JSONArray) {
            JSONArray array = (JSONArray) installmentRaw;
            for (int i = 0; i < array.length(); i++) {
                result.add(mapInstallment(array.getJSONObject(i)));
            }
        } else if (installmentRaw instanceof JSONObject) {
            result.add(mapInstallment((JSONObject) installmentRaw));
        }

        return result;
    }

    private InstallmentPlanSimulationResultDTO.InstallmentDTO mapInstallment(JSONObject inst) throws JSONException {
        String calculationDate = inst.optString("calculationDate", "");
        String totalInstallmentAmount = inst.optString("totalInstallmentAmount", "");
        String remainingCapital = inst.optString("remainingCapital", "");

        String amortisationAmount = inst
                .optJSONObject("amortisation") != null
                ? inst.getJSONObject("amortisation")
                .optJSONObject("calculatedAmortisation") != null
                ? inst.getJSONObject("amortisation")
                .getJSONObject("calculatedAmortisation")
                .optString("amount", "")
                : ""
                : "";

        String interestAmount = inst
                .optJSONObject("interest") != null
                ? inst.getJSONObject("interest")
                .optJSONObject("interest") != null
                ? inst.getJSONObject("interest")
                .getJSONObject("interest")
                .optString("amount", "")
                : ""
                : "";

        String interestTaxAmount = inst
                .optJSONObject("interest") != null
                ? inst.getJSONObject("interest")
                .optJSONObject("interestTax") != null
                ? inst.getJSONObject("interest")
                .getJSONObject("interestTax")
                .optString("amount", "")
                : ""
                : "";

        String currency = "";
        try {
            currency = inst.getJSONObject("amortisation")
                    .getJSONObject("calculatedAmortisation")
                    .getJSONObject("currency")
                    .getJSONObject("currency")
                    .getString("alphaCode");
        } catch (Exception ignored) {
        }

        return InstallmentPlanSimulationResultDTO.InstallmentDTO.builder()
                .calculationDate(calculationDate)
                .amortisationAmount(amortisationAmount)
                .interestAmount(interestAmount)
                .interestTaxAmount(interestTaxAmount)
                .totalInstallmentAmount(totalInstallmentAmount)
                .remainingCapital(remainingCapital)
                .currency(currency)
                .build();
    }


    public List<AccountListItemDTO> getAccountList(String customerNumber) throws Exception {
        log.info("getAccountList : customerNumber={}", customerNumber);

        String accessToken = tokenService.getAccessToken();
        log.info("getAccountList token : {}", accessToken);

        JSONObject requestHeader = new JSONObject();
        requestHeader.put("requestId", UUID.randomUUID().toString());
        requestHeader.put("serviceName", "AccountList");
        requestHeader.put("timestamp", OffsetDateTime.now().toString());
        requestHeader.put("userCode", "STT");

        JSONObject customerObj = new JSONObject();
        customerObj.put("customerNumber", customerNumber);

        JSONObject customerWrapper = new JSONObject();
        customerWrapper.put("customer", customerObj);

        JSONObject customerWrapperOuter = new JSONObject();
        customerWrapperOuter.put("customer", customerWrapper);

        JSONObject account = new JSONObject();
        account.put("customer", customerWrapperOuter);

        JSONObject getAccountListRequest = new JSONObject();
        getAccountListRequest.put("account", account);

        JSONObject requestFlow = new JSONObject();
        requestFlow.put("requestHeader", requestHeader);
        requestFlow.put("getAccountListRequest", getAccountListRequest);

        JSONObject root = new JSONObject();
        root.put("getAccountListRequestFlow", requestFlow);

        log.info("getAccountList request body : {}", root.toString());

        ResponseEntity<String> response = amplitudeFeignClient.getAccountList(
                "Bearer " + accessToken,
                root.toString()
        );

        String rawResponse = response.getBody();
        log.info("getAccountList réponse brute : {}", rawResponse);

        JSONObject json = new JSONObject(rawResponse);

        JSONObject responseFlow = json
                .getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getAccountListResponseFlow");

        JSONObject responseStatus = responseFlow.getJSONObject("responseStatus");
        String statusCodeAmplitude = responseStatus.getString("statusCode");
        log.info("Amplitude statusCode : {}", statusCodeAmplitude);

        if ("-1".equals(statusCodeAmplitude)) {
            String errorMessage = extractAmplitudeErrorMessage(responseStatus);
            log.error("Erreur Amplitude getAccountList : {}", errorMessage);
            throw new RuntimeException(errorMessage);
        }

        JSONArray accountArray = responseFlow
                .getJSONObject("getAccountListResponse")
                .getJSONArray("account");

        List<AccountListItemDTO> result = new ArrayList<>();
        for (int i = 0; i < accountArray.length(); i++) {
            JSONObject item = accountArray.getJSONObject(i);

            String custNumber = item
                    .getJSONObject("account")
                    .getJSONObject("customer")
                    .getJSONObject("customer")
                    .getString("customerNumber");

            String accountNumber = item
                    .getJSONObject("account")
                    .getJSONObject("accountNumber")
                    .getJSONObject("internalFormatAccountOurBranch")
                    .getString("account");

            String designation = item
                    .getJSONObject("accountType")
                    .getString("designation");

            String branchCode = item
                    .getJSONObject("branch")
                    .getString("code");

            result.add(AccountListItemDTO.builder()
                    .customerNumber(custNumber)
                    .accountNumber(accountNumber)
                    .designation(designation)
                    .branchCode(branchCode)
                    .build());
        }

        log.info("getAccountList : {} comptes trouvés", result.size());
        return result;
    }


    public CreateLoanResultDTO createAmortizableLoan(CreateLoanRequestDTO dto) throws Exception {
        log.info("createAmortizableLoan : branchCode={}, customerCode={}, loanTypeCode={}",
                dto.getBranchCode(), dto.getCustomerCode(), dto.getLoanTypeCode());

        String accessToken = tokenService.getAccessToken();
        log.info("createAmortizableLoan token : {}", accessToken);

        JSONObject requestHeader = new JSONObject();
        requestHeader.put("requestId", UUID.randomUUID().toString());
        requestHeader.put("serviceName", "createAmortizableLoan");
        requestHeader.put("timestamp", OffsetDateTime.now().toString());
        requestHeader.put("userCode", "STT");

        JSONObject generalInfos = new JSONObject();
        generalInfos.put("branchCode", dto.getBranchCode());
        generalInfos.put("currencyCode", dto.getCurrencyCode());
        generalInfos.put("loanTypeCode", dto.getLoanTypeCode());
        generalInfos.put("customerCode", dto.getCustomerCode());

        JSONObject indexedRate = new JSONObject();
        indexedRate.put("baseRateCode", dto.getBaseRateCode());
        indexedRate.put("marginValue", dto.getMarginValue());

        JSONObject interestInformation = new JSONObject();
        interestInformation.put("indexedRate", indexedRate);

        JSONObject loanFileDescription = new JSONObject();
        loanFileDescription.put("establishmentDate", dto.getEstablishmentDate());
        loanFileDescription.put("firstInstallmentDate", dto.getFirstInstallmentDate());
        loanFileDescription.put("installmentsNumber", dto.getInstallmentsNumber());
        loanFileDescription.put("calculationBasedOnRealNumber", dto.getCalculationBasedOnRealNumber());
        loanFileDescription.put("deferralPeriodManagement", dto.getDeferralPeriodManagement());
        loanFileDescription.put("interestType", dto.getInterestType());
        loanFileDescription.put("interestInformation", interestInformation);
        loanFileDescription.put("scheduleType", dto.getScheduleType());
        loanFileDescription.put("periodicityUnit", dto.getPeriodicityUnit());
        loanFileDescription.put("realAnnualNumberOfDays", dto.getRealAnnualNumberOfDays());
        loanFileDescription.put("periodUsedForCalculationInterestUnpaidAmount",
                dto.getPeriodUsedForCalculationInterestUnpaidAmount());

        JSONObject capital = new JSONObject();
        capital.put("capitalAmount", dto.getCapitalAmount());
        capital.put("capitalMaturity", dto.getCapitalMaturity());
        capital.put("capitalPeriodicity", dto.getCapitalPeriodicity());

        JSONObject interest = new JSONObject();
        interest.put("interestRate", dto.getInterestRate());
        interest.put("interestMaturity", dto.getInterestMaturity());
        interest.put("interestPeriodicity", dto.getInterestPeriodicity());

        JSONObject feesAmountOrRate = new JSONObject();
        feesAmountOrRate.put("rate", dto.getFeesRate());

        JSONObject fees = new JSONObject();
        fees.put("feesAmountOrRate", feesAmountOrRate);
        fees.put("feesMaturity", dto.getFeesMaturity());
        fees.put("feesPeriodicity", dto.getFeesPeriodicity());
        fees.put("feesCollectionMethod", dto.getFeesCollectionMethod());

        JSONObject loanFileAccessories = new JSONObject();
        loanFileAccessories.put("capital", capital);
        loanFileAccessories.put("interest", interest);
        loanFileAccessories.put("fees", fees);

        JSONObject customerOrThirdPartyCode = new JSONObject();
        customerOrThirdPartyCode.put("customerCode", dto.getCustomerCode());

        JSONObject actor = new JSONObject();
        actor.put("actorType", dto.getActorType());
        actor.put("customerOrThirdPartyCode", customerOrThirdPartyCode);
        actor.put("paymentMethod", dto.getPaymentMethod());
        actor.put("distributedRate", dto.getDistributedRate());

        JSONObject loanFileInstallmentDistribution = new JSONObject();
        loanFileInstallmentDistribution.put("actor", actor);

        JSONObject repaymentAccount = new JSONObject();
        repaymentAccount.put("branch", dto.getRepaymentBranch());
        repaymentAccount.put("currency", dto.getRepaymentCurrency());
        repaymentAccount.put("account", dto.getRepaymentAccount());

        JSONObject bankAccount = new JSONObject();
        bankAccount.put("repaymentAccount", repaymentAccount);

        JSONObject loanFileRepaymentInformation = new JSONObject();
        loanFileRepaymentInformation.put("bankAccount", bankAccount);

        JSONObject createAmortizableLoanRequest = new JSONObject();
        createAmortizableLoanRequest.put("loanFileGeneralInformations", generalInfos);
        createAmortizableLoanRequest.put("loanFileDescription", loanFileDescription);
        createAmortizableLoanRequest.put("loanFileAccessories", loanFileAccessories);
        createAmortizableLoanRequest.put("loanFileInstallmentDistribution", loanFileInstallmentDistribution);
        createAmortizableLoanRequest.put("loanFileRepaymentInformation", loanFileRepaymentInformation);

        JSONObject requestFlow = new JSONObject();
        requestFlow.put("requestHeader", requestHeader);
        requestFlow.put("createAmortizableLoanRequest", createAmortizableLoanRequest);

        JSONObject root = new JSONObject();
        root.put("createAmortizableLoanRequestFlow", requestFlow);

        log.info("createAmortizableLoan request body : {}", root.toString());

        ResponseEntity<String> response = amplitudeFeignClient.createAmortizableLoan(
                "Bearer " + accessToken,
                root.toString()
        );

        String rawResponse = response.getBody();
        log.info("createAmortizableLoan réponse brute : {}", rawResponse);

        JSONObject json = new JSONObject(rawResponse);

        JSONObject responseFlow = json
                .getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("createAmortizableLoanResponseFlow");

        JSONObject responseStatus = responseFlow.getJSONObject("responseStatus");
        String statusCodeAmplitude = responseStatus.getString("statusCode");
        log.info("Amplitude statusCode : {}", statusCodeAmplitude);

        if ("-1".equals(statusCodeAmplitude)) {
            String errorMessage = extractAmplitudeErrorMessage(responseStatus);
            log.error("Erreur Amplitude createAmortizableLoan : {}", errorMessage);
            throw new RuntimeException(errorMessage);
        }

        JSONObject loanResponse = responseFlow.getJSONObject("createAmortizableLoanResponse");
        JSONObject loanIdentifier = loanResponse.getJSONObject("amortizableLoanIdentifier");
        String fileNumber = loanIdentifier.optString("fileNumber");
        String orderNumber = loanIdentifier.optString("orderNumber");
        String branchCode = loanIdentifier.getJSONObject("branch").optString("code");

        log.info("Prêt créé : fileNumber={}, branchCode={}", fileNumber, branchCode);

        return CreateLoanResultDTO.builder()
                .loanNumber(fileNumber)
                .orderNumber(orderNumber)
                .branchCode(branchCode)
                .statusCode(statusCodeAmplitude)
                .build();
    }



    public AccountListResultDTO getAccountListByCustomerNumber(String customerNumber) throws Exception {

        log.info("getAccountListByCustomerNumber : customerNumber={}", customerNumber);

        String accessToken = tokenService.getAccessToken();
        log.info("getAccountListByCustomerNumber token : {}", accessToken);

        JSONObject requestHeader = new JSONObject();
        requestHeader.put("requestId", UUID.randomUUID().toString());
        requestHeader.put("serviceName", "AccountList");
        requestHeader.put("timestamp", OffsetDateTime.now().toString());
        requestHeader.put("userCode", "STT");

        JSONObject customer = new JSONObject();
        customer.put("customerNumber", customerNumber);

        JSONObject customerWrapper = new JSONObject();
        customerWrapper.put("customer", customer);

        JSONObject account = new JSONObject();
        account.put("customer", customerWrapper);

        JSONObject getAccountListRequest = new JSONObject();
        getAccountListRequest.put("account", account);

        JSONObject requestFlow = new JSONObject();
        requestFlow.put("requestHeader", requestHeader);
        requestFlow.put("getAccountListRequest", getAccountListRequest);

        JSONObject root = new JSONObject();
        root.put("getAccountListRequestFlow", requestFlow);

        log.info("getAccountListByCustomerNumber request body : {}", root.toString());

        ResponseEntity<String> response = amplitudeFeignClient.getAccountList(
                "Bearer " + accessToken,
                root.toString()
        );

        String rawResponse = response.getBody();
        log.info("getAccountListByCustomerNumber réponse brute : {}", rawResponse);

        JSONObject json = new JSONObject(rawResponse);

        JSONObject responseFlow = json
                .getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getAccountListResponseFlow");

        JSONObject responseStatus = responseFlow.getJSONObject("responseStatus");
        String statusCode = responseStatus.getString("statusCode");
        log.info("Amplitude statusCode : {}", statusCode);

        if ("-1".equals(statusCode)) {
            String errorMessage = extractAmplitudeErrorMessage(responseStatus);
            log.error("Erreur Amplitude getAccountList : {}", errorMessage);
            throw new RuntimeException(errorMessage);
        }

        JSONObject getAccountListResponse = responseFlow.getJSONObject("getAccountListResponse");

        List<AccountListResultDTO.AccountDTO> accounts = parseAccounts(getAccountListResponse);

        log.info("Comptes récupérés : count={}", accounts.size());

        return AccountListResultDTO.builder()
                .statusCode(statusCode)
                .accounts(accounts)
                .message("Liste des comptes récupérée avec succès")
                .build();
    }

    private List<AccountListResultDTO.AccountDTO> parseAccounts(JSONObject getAccountListResponse) throws JSONException {
        List<AccountListResultDTO.AccountDTO> result = new ArrayList<>();
        Object accountRaw = getAccountListResponse.get("account");

        if (accountRaw instanceof JSONArray) {
            JSONArray array = (JSONArray) accountRaw;
            for (int i = 0; i < array.length(); i++) {
                result.add(mapAccount(array.getJSONObject(i)));
            }
        } else if (accountRaw instanceof JSONObject) {
            result.add(mapAccount((JSONObject) accountRaw));
        }

        return result;
    }

    private AccountListResultDTO.AccountDTO mapAccount(JSONObject acc) throws JSONException {

        String branchCode        = acc.optJSONObject("branch") != null ? acc.getJSONObject("branch").optString("code", "") : "";
        String branchDesignation = acc.optJSONObject("branch") != null ? acc.getJSONObject("branch").optString("designation", "") : "";
        String accountCategory   = acc.optString("accountCategory", "");
        String accountStatus     = acc.optString("accountStatus", "");
        String openingDate       = acc.optString("openingDate", "");
        String checkKey          = acc.optString("checkKey", "");

        String accountNumber = "";
        String ibanAccount   = "";
        String currencyAlphaCode    = "";
        String currencyDesignation  = "";
        String accountClass  = "";

        JSONObject accountObj = acc.optJSONObject("account");
        if (accountObj != null) {
            JSONObject accountNumber_ = accountObj.optJSONObject("accountNumber");
            if (accountNumber_ != null) {
                JSONObject internal = accountNumber_.optJSONObject("internalFormatAccountOurBranch");
                if (internal != null) {
                    accountNumber = internal.optString("account", "");
                    JSONObject currency = internal.optJSONObject("currency");
                    if (currency != null) {
                        currencyAlphaCode   = currency.optString("alphaCode", "");
                        currencyDesignation = currency.optString("designation", "");
                    }
                }
                JSONObject iban = accountNumber_.optJSONObject("ibanFormatAccount");
                if (iban != null) {
                    ibanAccount = iban.optString("value", "");
                }
            }
            JSONObject accountClassObj = accountObj.optJSONObject("accountClass");
            if (accountClassObj != null) {
                accountClass = accountClassObj.optString("value", "");
            }

            String customerNumber          = "";
            String customerDisplayedName   = "";
            String customerType            = "";
            String activeProfileCode       = "";
            String activeProfileDesignation = "";
            String nationalIdentifier      = "";
            String customerOfficerCode     = "";
            String customerOfficerName     = "";

            JSONObject customerWrapper = accountObj.optJSONObject("customer");
            if (customerWrapper != null) {
                JSONObject customerInner = customerWrapper.optJSONObject("customer");
                if (customerInner != null) {
                    customerNumber        = customerInner.optString("customerNumber", "");
                    customerDisplayedName = customerInner.optString("displayedName", "");
                }
                customerType = customerWrapper.optString("customerType", "");

                JSONObject activeProfile = customerWrapper.optJSONObject("activeProfile");
                if (activeProfile != null) {
                    activeProfileCode        = activeProfile.optString("code", "");
                    activeProfileDesignation = activeProfile.optString("designation", "");
                }
                nationalIdentifier = customerWrapper.optString("nationalIdentifier", "");

                JSONObject officer = customerWrapper.optJSONObject("customerOfficer");
                if (officer != null) {
                    customerOfficerCode = officer.optString("code", "");
                    customerOfficerName = officer.optString("name", "");
                }
            }

            String accountTypeCode        = "";
            String accountTypeDesignation = "";
            JSONObject accountType = acc.optJSONObject("accountType");
            if (accountType != null) {
                accountTypeCode        = accountType.optString("code", "");
                accountTypeDesignation = accountType.optString("designation", "");
            }

            String productCode        = "";
            String productDesignation = "";
            JSONObject product = acc.optJSONObject("product");
            if (product != null) {
                productCode        = product.optString("code", "");
                productDesignation = product.optString("designation", "");
            }

            String accountTitle = "";
            JSONObject accountTitleObj = acc.optJSONObject("accountTitle");
            if (accountTitleObj != null) {
                accountTitle = accountTitleObj.optString("value", "");
            }

            String balanceAmount   = "";
            String balanceCurrency = "";
            String indicativeBalance = acc.optString("indicativeBalance", "");
            JSONObject balance = acc.optJSONObject("balance");
            if (balance != null) {
                balanceAmount = balance.optString("amount1", "");
                JSONObject balanceCurrencyWrapper = balance.optJSONObject("currency");
                if (balanceCurrencyWrapper != null) {
                    JSONObject balanceCurrencyInner = balanceCurrencyWrapper.optJSONObject("currency");
                    if (balanceCurrencyInner != null) {
                        balanceCurrency = balanceCurrencyInner.optString("alphaCode", "");
                    }
                }
            }

            return AccountListResultDTO.AccountDTO.builder()
                    .accountNumber(accountNumber)
                    .ibanAccount(ibanAccount)
                    .accountClass(accountClass)
                    .accountStatus(accountStatus)
                    .accountCategory(accountCategory)
                    .openingDate(openingDate)
                    .checkKey(checkKey)
                    .branchCode(branchCode)
                    .branchDesignation(branchDesignation)
                    .currencyAlphaCode(currencyAlphaCode)
                    .currencyDesignation(currencyDesignation)
                    .accountTypeCode(accountTypeCode)
                    .accountTypeDesignation(accountTypeDesignation)
                    .productCode(productCode)
                    .productDesignation(productDesignation)
                    .accountTitle(accountTitle)
                    .balanceAmount(balanceAmount)
                    .balanceCurrency(balanceCurrency)
                    .indicativeBalance(indicativeBalance)
                    .customerNumber(customerNumber)
                    .customerDisplayedName(customerDisplayedName)
                    .customerType(customerType)
                    .activeProfileCode(activeProfileCode)
                    .activeProfileDesignation(activeProfileDesignation)
                    .nationalIdentifier(nationalIdentifier)
                    .customerOfficerCode(customerOfficerCode)
                    .customerOfficerName(customerOfficerName)
                    .build();
        }

        return AccountListResultDTO.AccountDTO.builder()
                .branchCode(branchCode)
                .branchDesignation(branchDesignation)
                .accountCategory(accountCategory)
                .accountStatus(accountStatus)
                .openingDate(openingDate)
                .build();
    }



    public CustomerLeadersResultDTO getCustomerLeadersList(String customerCode) throws Exception {

        log.info("getCustomerLeadersList : customerCode={}", customerCode);

        String accessToken = tokenService.getAccessToken();

        log.info("getCustomerLeadersList token : {}", accessToken);

        JSONObject requestHeader = new JSONObject();
        requestHeader.put("requestId", UUID.randomUUID().toString());
        requestHeader.put("serviceName", "getCustomerLeadersDetail");
        requestHeader.put("timestamp", OffsetDateTime.now().toString());
        requestHeader.put("userCode", "STT");

        JSONObject customer = new JSONObject();
        customer.put("customerCode", customerCode);

        JSONObject customerIdentifier = new JSONObject();
        customerIdentifier.put("customerIdentifier", customer);

        JSONObject requestFlow = new JSONObject();
        requestFlow.put("requestHeader", requestHeader);
        requestFlow.put("getCustomerLeadersDetailRequest", customerIdentifier);

        JSONObject root = new JSONObject();
        root.put("getCustomerLeadersDetailRequestFlow", requestFlow);

        log.info("getCustomerLeadersList request body : {}", root.toString());

        ResponseEntity<String> response = amplitudeFeignClient.getCustomerLeadersList(
                "Bearer " + accessToken,
                root.toString()
        );

        String rawResponse = response.getBody();
        log.info("getCustomerLeadersList réponse brute : {}", rawResponse);

        JSONObject json = new JSONObject(rawResponse);

        JSONObject responseFlow = json
                .getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getCustomerLeadersDetailResponseFlow");

        JSONObject responseStatus = responseFlow.getJSONObject("responseStatus");
        String statusCode = responseStatus.getString("statusCode");
        log.info("Amplitude statusCode : {}", statusCode);

        if ("-1".equals(statusCode)) {
            String errorMessage = extractAmplitudeErrorMessage(responseStatus);
            log.error("Erreur Amplitude getCustomerLeadersList : {}", errorMessage);
            throw new RuntimeException(errorMessage);
        }

        JSONObject detailResponse = responseFlow.getJSONObject("getCustomerLeadersDetailResponse");
        List<CustomerLeadersResultDTO.LeaderDetailDTO> leaders = parseLeaders(detailResponse);

        log.info("Dirigeants récupérés : count={}", leaders.size());

        return CustomerLeadersResultDTO.builder()
                .statusCode(statusCode)
                .leaders(leaders)
                .message("Liste des dirigeants récupérée avec succès")
                .build();
    }

    private List<CustomerLeadersResultDTO.LeaderDetailDTO> parseLeaders(JSONObject detailResponse) throws JSONException {
        List<CustomerLeadersResultDTO.LeaderDetailDTO> result = new ArrayList<>();
        Object leaderRaw = detailResponse.get("leaderDetail");

        if (leaderRaw instanceof JSONArray) {
            JSONArray array = (JSONArray) leaderRaw;
            for (int i = 0; i < array.length(); i++) {
                result.add(mapLeader(array.getJSONObject(i)));
            }
        } else if (leaderRaw instanceof JSONObject) {
            result.add(mapLeader((JSONObject) leaderRaw));
        }

        return result;
    }

    private CustomerLeadersResultDTO.LeaderDetailDTO mapLeader(JSONObject leader) {

        String orderNumber = leader.optString("orderNumber", "");
        String lastName    = leader.optString("lastName", "");
        String firstName   = leader.optString("firstName", "");

        // Nationalité
        String nationalityCode        = "";
        String nationalityDesignation = "";
        JSONObject nationality = leader.optJSONObject("nationality");
        if (nationality != null) {
            nationalityCode        = nationality.optString("code", "");
            nationalityDesignation = nationality.optString("designation", "");
        }

        // Identifier
        String leaderCode        = "";
        String leaderName        = "";
        String leaderType        = "";
        String leaderPosition    = "";
        String customerNumber    = "";
        String customerDisplayedName = "";

        JSONObject identifier = leader.optJSONObject("identifier");
        if (identifier != null) {
            leaderType     = identifier.optString("leaderType", "");
            leaderPosition = identifier.optString("leaderPosition", "");

            JSONObject leaderObj = identifier.optJSONObject("leader");
            if (leaderObj != null) {
                leaderCode = leaderObj.optString("leaderCode", "");
                leaderName = leaderObj.optString("name", "");
            }

            JSONObject customerObj = identifier.optJSONObject("customer");
            if (customerObj != null) {
                customerNumber        = customerObj.optString("customerNumber", "");
                customerDisplayedName = customerObj.optString("displayedName", "");
            }
        }

        return CustomerLeadersResultDTO.LeaderDetailDTO.builder()
                .leaderCode(leaderCode)
                .leaderName(leaderName)
                .leaderType(leaderType)
                .leaderPosition(leaderPosition)
                .orderNumber(orderNumber)
                .lastName(lastName)
                .firstName(firstName)
                .nationalityCode(nationalityCode)
                .nationalityDesignation(nationalityDesignation)
                .customerNumber(customerNumber)
                .customerDisplayedName(customerDisplayedName)
                .build();
    }

    public CustomerDetailResultDTO getCustomerDetail(String customerCode) throws Exception {

        log.info("getCustomerDetail : customerCode={}", customerCode);

        String accessToken = tokenService.getAccessToken();
        log.info("getCustomerDetail token : {}", accessToken);

        JSONObject requestHeader = new JSONObject();
        requestHeader.put("requestId", UUID.randomUUID().toString());
        requestHeader.put("serviceName", "getCustomerDetail");
        requestHeader.put("timestamp", OffsetDateTime.now().toString());
        requestHeader.put("originalName", "BulkLoanService");
        requestHeader.put("originalId", UUID.randomUUID().toString());
        requestHeader.put("originalTimestamp", OffsetDateTime.now().toString());
        requestHeader.put("languageCode", "fr");
        requestHeader.put("userCode", "MMMB");
        requestHeader.put("channelCode", "WEB");

        JSONObject customerIdentifier = new JSONObject();
        customerIdentifier.put("customerCode", customerCode);

        JSONObject getCustomerDetailRequest = new JSONObject();
        getCustomerDetailRequest.put("customerIdentifier", customerIdentifier);

        JSONObject requestFlow = new JSONObject();
        requestFlow.put("requestHeader", requestHeader);
        requestFlow.put("getCustomerDetailRequest", getCustomerDetailRequest);

        JSONObject root = new JSONObject();
        root.put("getCustomerDetailRequestFlow", requestFlow);

        log.info("getCustomerDetail request body : {}", root.toString());

        ResponseEntity<String> response = amplitudeFeignClient.getCustomerDetail(
                "Bearer " + accessToken,
                root.toString()
        );

        String rawResponse = response.getBody();
        log.info("getCustomerDetail réponse brute : {}", rawResponse);

        JSONObject rootJson = new JSONObject(rawResponse);

        if (rootJson.has("Envelope")) {
            return parseFromSoap(rootJson);
        } else {
            return parseFromFlat(rootJson);
        }
    }


    private CustomerDetailResultDTO parseFromSoap(JSONObject root) throws JSONException {

        JSONObject responseFlow = root
                .getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getCustomerDetailResponseFlow");

        String statusCode = responseFlow
                .getJSONObject("responseStatus")
                .optString("statusCode", "0");

        if ("-1".equals(statusCode)) {
            String msg = responseFlow.getJSONObject("responseStatus").optString("statusMessage", "Erreur Amplitude");
            log.error("Erreur Amplitude getCustomerDetail : {}", msg);
            throw new RuntimeException(msg);
        }

        JSONObject detail = responseFlow.getJSONObject("getCustomerDetailResponse");

        String customerCode2 = detail.optString("customerCode", "");
        String customerType  = detail.optString("customerType", "");
        String nameToReturn  = detail.optString("nameToReturn", "");
        String lastname      = detail.optString("lastname", "");

        String titleCode = "", titleDesignation = "";
        JSONObject titleObj = detail.optJSONObject("titleCode");
        if (titleObj != null) {
            titleCode        = titleObj.optString("code", "");
            titleDesignation = titleObj.optString("designation", "");
        }

        String nationalityCode = "", nationalityDesignation = "";
        String countryOfResidenceCode = "", countryOfResidenceDesignation = "";
        String legalSituationCode = "", legalSituationDesignation = "";
        JSONObject situation = detail.optJSONObject("situation");
        if (situation != null) {
            JSONObject nat = situation.optJSONObject("nationalityCode");
            if (nat != null) {
                nationalityCode        = nat.optString("code", "");
                nationalityDesignation = nat.optString("designation", "");
            }
            JSONObject cor = situation.optJSONObject("countryOfResidence");
            if (cor != null) {
                countryOfResidenceCode        = cor.optString("code", "");
                countryOfResidenceDesignation = cor.optString("designation", "");
            }
            JSONObject leg = situation.optJSONObject("legalSituation");
            if (leg != null) {
                legalSituationCode        = leg.optString("code", "");
                legalSituationDesignation = leg.optString("designation", "");
            }
        }

        String firstname = "", familyStatusCode = "", familyStatusDesignation = "";
        String holderSex = "", birthDate = "", birthCity = "", birthCountry = "", birthCountryCode = "";
        String idPaperTypeCode = "", idPaperTypeDesignation = "", idPaperNumber = "";
        String idPaperDeliveryDate = "", idPaperDeliveryPlace = "", idPaperValidityDate = "";
        String nationalIdentifier = "",  tradeNameToDeclare = "", companyCreationDate = "", legalFormCode = "", legalFormDesignation = "", socialIdentityNumber = "";

        JSONObject specificInfo = detail.optJSONObject("specificInformation");
        if (specificInfo != null) {
            JSONObject individualSpec = specificInfo.optJSONObject("individualSpecInfo");
            if (individualSpec != null) {
                JSONObject genInfo = individualSpec.optJSONObject("individualGeneralInfo");
                if (genInfo != null) {
                    firstname = genInfo.optString("firstname", "");
                    JSONObject fs = genInfo.optJSONObject("familyStatusCode");
                    if (fs != null) {
                        familyStatusCode        = fs.optString("code", "");
                        familyStatusDesignation = fs.optString("designation", "");
                    }
                }
                JSONObject birth = individualSpec.optJSONObject("birth");
                if (birth != null) {
                    holderSex   = birth.optString("holderSex", "");
                    birthDate   = birth.optString("birthDate", "");
                    birthCity   = birth.optString("birthCity", "");
                    JSONObject bc = birth.optJSONObject("birthCountry");
                    if (bc != null) birthCountry = bc.optString("designation", "");
                    if (bc != null) birthCountryCode = bc.optString("code", "");
                }
                JSONObject idPaper = individualSpec.optJSONObject("idPaper");
                if (idPaper != null) {
                    JSONObject idType = idPaper.optJSONObject("type");
                    if (idType != null) {
                        idPaperTypeCode        = idType.optString("code", "");
                        idPaperTypeDesignation = idType.optString("designation", "");
                    }
                    idPaperNumber        = idPaper.optString("idPaperNumber", "");
                    idPaperDeliveryDate  = idPaper.optString("idPaperDeliveryDate", "");
                    idPaperDeliveryPlace = idPaper.optString("idPaperDeliveryPlace", "");
                    idPaperValidityDate  = idPaper.optString("idPaperValidityDate", "");
                    nationalIdentifier   = idPaper.optString("nationalIdentifier", "");
                }
            }

            if(specificInfo.has("corporateSpecInfo")){
                JSONObject corporateSpecInfo = specificInfo.optJSONObject("corporateSpecInfo");
                if(corporateSpecInfo.has("corporateGeneralInfo")){
                    tradeNameToDeclare = corporateSpecInfo.getJSONObject("corporateGeneralInfo").getString("tradeNameToDeclare");
                    companyCreationDate = corporateSpecInfo.getJSONObject("corporateGeneralInfo").getString("companyCreationDate");
                    if(corporateSpecInfo.getJSONObject("corporateGeneralInfo").has("legalFormCode")){
                        legalFormCode = corporateSpecInfo.getJSONObject("corporateGeneralInfo").getJSONObject("legalFormCode").getString("code");
                        legalFormDesignation = corporateSpecInfo.getJSONObject("corporateGeneralInfo").getJSONObject("legalFormCode").getString("designation");
                    }
                }

                if(corporateSpecInfo.has("corporateId")){
                    nationalIdentifier = corporateSpecInfo.getJSONObject("corporateId").getString("nationalIdentifier");
                    socialIdentityNumber = corporateSpecInfo.getJSONObject("corporateId").getString("socialIdentityNumber");
                }
            }
        }

        String branchCode = "", branchDesignation = "";
        String customerOfficerCode = "", customerOfficerName = "";
        String qualityCode = "", qualityDesignation = "";
        String internalCategoryCode = "", internalCategoryDesignation = "";
        String segmentCode = "", segmentDesignation = "";

        JSONObject genAttr = detail.optJSONObject("generalAttributes");
        if (genAttr != null) {
            JSONObject br = genAttr.optJSONObject("branchCode");
            if (br != null) {
                branchCode        = br.optString("code", "");
                branchDesignation = br.optString("designation", "");
            }
            JSONObject off = genAttr.optJSONObject("customerOfficer");
            if (off != null) {
                customerOfficerCode = off.optString("code", "");
                customerOfficerName = off.optString("name", "");
            }
            JSONObject qual = genAttr.optJSONObject("qualityCode");
            if (qual != null) {
                qualityCode        = qual.optString("code", "");
                qualityDesignation = qual.optString("designation", "");
            }
            JSONObject cat = genAttr.optJSONObject("internalCategoryCode");
            if (cat != null) {
                internalCategoryCode        = cat.optString("code", "");
                internalCategoryDesignation = cat.optString("designation", "");
            }
            JSONObject seg = genAttr.optJSONObject("segment");
            if (seg != null) {
                segmentCode        = seg.optString("code", "");
                segmentDesignation = seg.optString("designation", "");
            }
        }

        String creationDate = "", lastModificationDate = "", userWhoCreated = "";
        JSONObject addInfo = detail.optJSONObject("additionnalInformation");
        if (addInfo != null) {
            creationDate         = addInfo.optString("creationDate", "");
            lastModificationDate = addInfo.optString("lastModificationDate", "");
            userWhoCreated       = addInfo.optString("userWhoCreated", "");
        }

        String activeProfileCode = "", activeProfileDesignation = "";
        JSONObject apWrapper = detail.optJSONObject("activeProfile");
        if (apWrapper != null) {
            JSONObject ap = apWrapper.optJSONObject("activeProfile");
            if (ap != null) {
                activeProfileCode        = ap.optString("code", "");
                activeProfileDesignation = ap.optString("designation", "");
            }
        }

        List<CustomerDetailResultDTO.AddressDTO> addressDTOList = new ArrayList<>();
        JSONObject addressesDetail = detail.optJSONObject("addressesDetail");
        if (addressesDetail != null) {
            if(addressesDetail.has("customerAddressDetail")){
                JSONArray customerAddressDetail = addressesDetail.optJSONArray("customerAddressDetail");
                for (int i = 0; i < customerAddressDetail.length(); i++) {
                    JSONObject customerAddress = customerAddressDetail.optJSONObject(i);

                    CustomerDetailResultDTO.AddressDTO addressDTO = new CustomerDetailResultDTO.AddressDTO();
                    addressDTO.setAddressTypeCode(customerAddress.getJSONObject("identifier").getJSONObject("addressType").getString("code"));
                    addressDTO.setAddressTypeDesignation(customerAddress.getJSONObject("identifier").getJSONObject("addressType").getString("designation"));
                    addressDTO.setAddressFormat(customerAddress.getJSONObject("addressFormat").getString("code"));
                    addressDTO.setAddressLine1(customerAddress.getString("addressLine1"));
                    addressDTO.setCity(customerAddress.getString("city"));
                    addressDTO.setCountryCode(customerAddress.getJSONObject("countryCode").getString("code"));
                    addressDTO.setCountryDesignation(customerAddress.getJSONObject("countryCode").getString("designation"));

                    addressDTOList.add(addressDTO);
                }
            }
        }

        List<CustomerDetailResultDTO.PhoneDTO> phones = parsePhonesFromSoap(detail);

        String activityFieldCode = "", activityFieldDesignation = "";
        if(detail.has("reportingAttributes")){
            JSONObject reportingAttributes = detail.optJSONObject("reportingAttributes");
            if(reportingAttributes.has("activityFieldCode")){
                JSONObject activityField = reportingAttributes.optJSONObject("activityFieldCode");
                activityFieldCode = activityField.optString("code", "");
                activityFieldDesignation = activityField.optString("designation", "");
            }
        }

        log.info("Client récupéré (SOAP) : customerCode={}, name={}", customerCode2, nameToReturn);

        return CustomerDetailResultDTO.builder()
                .statusCode(statusCode)
                .message("Détail client récupéré avec succès")
                .customerCode(customerCode2)
                .customerType(customerType)
                .titleCode(titleCode)
                .titleDesignation(titleDesignation)
                .lastname(lastname)
                .nameToReturn(nameToReturn)
                .nationalityCode(nationalityCode)
                .nationalityDesignation(nationalityDesignation)
                .countryOfResidenceCode(countryOfResidenceCode)
                .countryOfResidenceDesignation(countryOfResidenceDesignation)
                .legalSituationCode(legalSituationCode)
                .legalSituationDesignation(legalSituationDesignation)
                .firstname(firstname)
                .familyStatusCode(familyStatusCode)
                .familyStatusDesignation(familyStatusDesignation)
                .holderSex(holderSex)
                .birthDate(birthDate)
                .birthCity(birthCity)
                .birthCountryCode(birthCountryCode)
                .birthCountry(birthCountry)
                .idPaperTypeCode(idPaperTypeCode)
                .idPaperTypeDesignation(idPaperTypeDesignation)
                .idPaperNumber(idPaperNumber)
                .idPaperDeliveryDate(idPaperDeliveryDate)
                .idPaperDeliveryPlace(idPaperDeliveryPlace)
                .idPaperValidityDate(idPaperValidityDate)
                .nationalIdentifier(nationalIdentifier)
                .tradeNameToDeclare(tradeNameToDeclare)
                .companyCreationDate(companyCreationDate)
                .legalFormCode(legalFormCode)
                .legalFormDesignation(legalFormDesignation)
                .socialIdentityNumber(socialIdentityNumber)
                .branchCode(branchCode)
                .branchDesignation(branchDesignation)
                .customerOfficerCode(customerOfficerCode)
                .customerOfficerName(customerOfficerName)
                .qualityCode(qualityCode)
                .qualityDesignation(qualityDesignation)
                .internalCategoryCode(internalCategoryCode)
                .internalCategoryDesignation(internalCategoryDesignation)
                .segmentCode(segmentCode)
                .segmentDesignation(segmentDesignation)
                .creationDate(creationDate)
                .lastModificationDate(lastModificationDate)
                .userWhoCreated(userWhoCreated)
                .activeProfileCode(activeProfileCode)
                .activeProfileDesignation(activeProfileDesignation)
                .activityFieldCode(activityFieldCode)
                .activityFieldDesignation(activityFieldDesignation)
                .addresses(addressDTOList)
                .phones(phones)
                .build();
    }

    private CustomerDetailResultDTO parseFromFlat(JSONObject detail) throws JSONException {

        String statusCode = detail.optString("statusCode", "0");
        if ("-1".equals(statusCode)) {
            throw new RuntimeException(detail.optString("message", "Erreur Amplitude"));
        }

        List<CustomerDetailResultDTO.PhoneDTO> phones = new ArrayList<>();
        if (!detail.isNull("phones")) {
            JSONArray phonesArray = detail.getJSONArray("phones");
            for (int i = 0; i < phonesArray.length(); i++) {
                JSONObject p = phonesArray.getJSONObject(i);
                phones.add(CustomerDetailResultDTO.PhoneDTO.builder()
                        .phoneTypeCode(p.optString("phoneTypeCode", ""))
                        .phoneTypeDesignation(p.optString("phoneTypeDesignation", ""))
                        .phoneNumber(p.optString("phoneNumber", ""))
                        .build());
            }
        }

        List<CustomerDetailResultDTO.AddressDTO> addressDTOList = new ArrayList<>();
        JSONObject addressesDetail = detail.optJSONObject("addressesDetail");
        if (addressesDetail != null) {
            if(addressesDetail.has("customerAddressDetail")){
                JSONArray customerAddressDetail = addressesDetail.optJSONArray("customerAddressDetail");
                for (int i = 0; i < customerAddressDetail.length(); i++) {
                    JSONObject customerAddress = customerAddressDetail.optJSONObject(i);

                    CustomerDetailResultDTO.AddressDTO addressDTO = new CustomerDetailResultDTO.AddressDTO();
                    addressDTO.setAddressTypeCode(customerAddress.getJSONObject("identifier").getJSONObject("addressType").getString("code"));
                    addressDTO.setAddressTypeDesignation(customerAddress.getJSONObject("identifier").getJSONObject("addressType").getString("designation"));
                    addressDTO.setAddressFormat(customerAddress.getJSONObject("addressFormat").getString("code"));
                    addressDTO.setAddressLine1(customerAddress.getString("addressLine1"));
                    addressDTO.setCity(customerAddress.getString("city"));
                    addressDTO.setCountryCode(customerAddress.getJSONObject("countryCode").getString("code"));
                    addressDTO.setCountryDesignation(customerAddress.getJSONObject("countryCode").getString("designation"));

                    addressDTOList.add(addressDTO);
                }
            }
        }

        log.info("Client récupéré (JSON plat) : customerCode={}, name={}",
                detail.optString("customerCode"), detail.optString("nameToReturn"));

        return CustomerDetailResultDTO.builder()
                .statusCode(statusCode)
                .message(detail.optString("message", "Détail client récupéré avec succès"))
                .customerCode(detail.optString("customerCode", ""))
                .customerType(detail.optString("customerType", ""))
                .titleCode(detail.optString("titleCode", ""))
                .titleDesignation(detail.optString("titleDesignation", ""))
                .lastname(detail.optString("lastname", ""))
                .nameToReturn(detail.optString("nameToReturn", ""))
                .nationalityCode(detail.optString("nationalityCode", ""))
                .nationalityDesignation(detail.optString("nationalityDesignation", ""))
                .countryOfResidenceCode(detail.optString("countryOfResidenceCode", ""))
                .countryOfResidenceDesignation(detail.optString("countryOfResidenceDesignation", ""))
                .legalSituationCode(detail.optString("legalSituationCode", ""))
                .legalSituationDesignation(detail.optString("legalSituationDesignation", ""))
                .firstname(detail.optString("firstname", ""))
                .familyStatusCode(detail.optString("familyStatusCode", ""))
                .familyStatusDesignation(detail.optString("familyStatusDesignation", ""))
                .holderSex(detail.optString("holderSex", ""))
                .birthDate(detail.optString("birthDate", ""))
                .birthCity(detail.optString("birthCity", ""))
                .birthCountry(detail.optString("birthCountry", ""))
                .idPaperTypeCode(detail.optString("idPaperTypeCode", ""))
                .idPaperTypeDesignation(detail.optString("idPaperTypeDesignation", ""))
                .idPaperNumber(detail.optString("idPaperNumber", ""))
                .idPaperDeliveryDate(detail.optString("idPaperDeliveryDate", ""))
                .idPaperDeliveryPlace(detail.optString("idPaperDeliveryPlace", ""))
                .idPaperValidityDate(detail.optString("idPaperValidityDate", ""))
                .nationalIdentifier(detail.optString("nationalIdentifier", ""))
                .branchCode(detail.optString("branchCode", ""))
                .branchDesignation(detail.optString("branchDesignation", ""))
                .customerOfficerCode(detail.optString("customerOfficerCode", ""))
                .customerOfficerName(detail.optString("customerOfficerName", ""))
                .qualityCode(detail.optString("qualityCode", ""))
                .qualityDesignation(detail.optString("qualityDesignation", ""))
                .internalCategoryCode(detail.optString("internalCategoryCode", ""))
                .internalCategoryDesignation(detail.optString("internalCategoryDesignation", ""))
                .segmentCode(detail.optString("segmentCode", ""))
                .segmentDesignation(detail.optString("segmentDesignation", ""))
                .creationDate(detail.optString("creationDate", ""))
                .lastModificationDate(detail.optString("lastModificationDate", ""))
                .userWhoCreated(detail.optString("userWhoCreated", ""))
                .activeProfileCode(detail.optString("activeProfileCode", ""))
                .activeProfileDesignation(detail.optString("activeProfileDesignation", ""))
                .addresses(addressDTOList)
                .phones(phones)
                .build();
    }

    // ─────────────────────────────────────────────────────────────────────
// Parsing téléphones depuis structure SOAP
// ─────────────────────────────────────────────────────────────────────
    private List<CustomerDetailResultDTO.PhoneDTO> parsePhonesFromSoap(JSONObject detail) {
        List<CustomerDetailResultDTO.PhoneDTO> result = new ArrayList<>();
        try {
            JSONObject phoneNumbers = detail.optJSONObject("phoneNumbers");
            if (phoneNumbers == null) return result;

            Object phoneRaw = phoneNumbers.opt("customerPhoneNumber");
            if (phoneRaw instanceof JSONArray) {
                JSONArray array = (JSONArray) phoneRaw;
                for (int i = 0; i < array.length(); i++) {
                    result.add(mapPhoneFromSoap(array.getJSONObject(i)));
                }
            } else if (phoneRaw instanceof JSONObject) {
                result.add(mapPhoneFromSoap((JSONObject) phoneRaw));
            }
        } catch (Exception e) {
            log.warn("Impossible de parser les téléphones (SOAP): {}", e.getMessage());
        }
        return result;
    }

    private CustomerDetailResultDTO.PhoneDTO mapPhoneFromSoap(JSONObject phone) {
        String phoneTypeCode = "", phoneTypeDesignation = "";
        JSONObject phoneType = phone.optJSONObject("phoneType");
        if (phoneType != null) {
            phoneTypeCode        = phoneType.optString("code", "");
            phoneTypeDesignation = phoneType.optString("designation", "");
        }
        return CustomerDetailResultDTO.PhoneDTO.builder()
                .phoneTypeCode(phoneTypeCode)
                .phoneTypeDesignation(phoneTypeDesignation)
                .phoneNumber(phone.optString("phoneNumber", ""))
                .build();
    }



    private String extractAmplitudeErrorMessage(JSONObject responseStatus) {
        try {
            Object messages = responseStatus.get("messages");
            if (messages instanceof JSONObject) {
                Object message = ((JSONObject) messages).get("message");
                if (message instanceof JSONArray) {
                    return ((JSONArray) message).getJSONObject(0).optString("line", "Erreur inconnue");
                } else if (message instanceof JSONObject) {
                    return ((JSONObject) message).optString("line", "Erreur inconnue");
                }
            }
        } catch (Exception e) {
            log.warn("Impossible d'extraire le message d'erreur Amplitude : {}", e.getMessage());
        }
        return "Erreur Amplitude inconnue";
    }

    public List<AgenceDTO> getListeAgences() throws IOException, NoSuchAlgorithmException, KeyStoreException, KeyManagementException, JSONException {
          ResponseEntity<String> response = amplitudeFeignClient.getListeAgence();

        String rawResponse = response.getBody();
        log.info("SIB response : {}", rawResponse);
        if(response.getStatusCode().value() != HttpStatus.OK.value()) {
            log.error("SIB response : {}", rawResponse);
            throw new RuntimeException("Une erreur c'est produit lors de la récupération de liste des agence depuis le SIB");
        }

        JSONObject agences = new JSONObject(rawResponse);

        if(!agences.has("Agences")) {
            log.error("SIB response : {}", rawResponse);
            throw new RuntimeException("Une erreur c'est produit lors de la récupération de liste des agence depuis le SIB");
        }

        List<AgenceDTO> agenceDTOS = new ArrayList<>();
        JSONArray jsonArray = agences.getJSONObject("Agences").getJSONArray("Agence");
        for (int i = 0; i < jsonArray.length(); i++) {
            AgenceDTO agenceDTO = new AgenceDTO();
            agenceDTO.setCode(jsonArray.getJSONObject(i).getString("CODE_AGENCE"));
            agenceDTO.setLibelle(jsonArray.getJSONObject(i).getString("LIBELLE_AGENCE"));
            agenceDTOS.add(agenceDTO);
        }

        return agenceDTOS;
    }




    public CustomerLeadersListResultDTO getCustomerLeaderList(String customerCode) throws Exception {

        log.info("getCustomerLeaderList : customerCode={}", customerCode);

        String accessToken = tokenService.getAccessToken();
        log.info("getCustomerLeaderList token : {}", accessToken);

        JSONObject requestHeader = new JSONObject();
        requestHeader.put("requestId", UUID.randomUUID().toString());
        requestHeader.put("serviceName", "getCustomerLeadersDetail");
        requestHeader.put("timestamp", OffsetDateTime.now().toString());
        requestHeader.put("originalName", "BulkLoanService");
        requestHeader.put("originalId", UUID.randomUUID().toString());
        requestHeader.put("originalTimestamp", OffsetDateTime.now().toString());
        requestHeader.put("languageCode", "fr");
        requestHeader.put("userCode", "MMMB");
        requestHeader.put("channelCode", "WEB");

        JSONObject customerIdentifier = new JSONObject();
        customerIdentifier.put("customerCode", customerCode);

        JSONObject getCustomerLeadersDetailRequest = new JSONObject();
        getCustomerLeadersDetailRequest.put("customerIdentifier", customerIdentifier);

        JSONObject requestFlow = new JSONObject();
        requestFlow.put("requestHeader", requestHeader);
        requestFlow.put("getCustomerLeadersDetailRequest", getCustomerLeadersDetailRequest);

        JSONObject root = new JSONObject();
        root.put("getCustomerLeadersDetailRequestFlow", requestFlow);

        log.info("getCustomerLeaderList request body : {}", root.toString());

        ResponseEntity<String> response = amplitudeFeignClient.getCustomerLeaders(
                "Bearer " + accessToken,
                root.toString()
        );

        String rawResponse = response.getBody();
        log.info("getCustomerLeaderList réponse brute : {}", rawResponse);

        return parseCustomerLeaderList(rawResponse);
    }


    private CustomerLeadersListResultDTO parseCustomerLeaderList(String rawResponse) throws JSONException {

        JSONObject rootJson = new JSONObject(rawResponse);
        List<CustomerLeadersDTO> leaders = new ArrayList<>();

        JSONArray customerLeadersArray = rootJson.optJSONArray("customerLeaders");

        if (customerLeadersArray != null) {
            for (int i = 0; i < customerLeadersArray.length(); i++) {
                JSONObject item = customerLeadersArray.getJSONObject(i);

                JSONObject customerObj = item.optJSONObject("customer");
                String customerNumber = customerObj != null ? customerObj.optString("customerNumber", "") : "";
                String displayedName  = customerObj != null ? customerObj.optString("displayedName", "")  : "";

                JSONObject leaderObj = item.optJSONObject("leader");
                String leaderCode = leaderObj != null ? leaderObj.optString("leaderCode", "") : "";
                String leaderName = leaderObj != null ? leaderObj.optString("name", "")       : "";

                JSONObject nationalityObj = item.optJSONObject("nationality");
                String nationalityCode        = nationalityObj != null ? nationalityObj.optString("code", "")        : "";
                String nationalityDesignation = nationalityObj != null ? nationalityObj.optString("designation", "") : "";

                CustomerLeadersDTO dto = CustomerLeadersDTO.builder()
                        .customerNumber(customerNumber)
                        .customerDisplayedName(displayedName)
                        .leaderCode(leaderCode)
                        .name(leaderName)
                        .leaderType(item.optString("leaderType", ""))
                        .leaderPosition(item.optString("leaderPosition", ""))
                        .orderNumber(item.optString("orderNumber", ""))
                        .lastName(item.optString("lastName", ""))
                        .firstName(item.optString("firstName", ""))
                        .nationalityCode(nationalityCode)
                        .nationalityDesignation(nationalityDesignation)
                        .build();

                leaders.add(dto);
            }
        }

        return CustomerLeadersListResultDTO.builder()
                .customerLeaders(leaders)
                .build();
    }



    public ThirdPartyDetailResultDTO getThirdPartyDetail(String thirdPartyCode) throws Exception {

        log.info("getThirdPartyDetail : thirdPartyCode={}", thirdPartyCode);

        String accessToken = tokenService.getAccessToken();
        log.info("getThirdPartyDetail token : {}", accessToken);

        JSONObject requestHeader = new JSONObject();
        requestHeader.put("requestId", UUID.randomUUID().toString());
        requestHeader.put("serviceName", "ThirdPartyDetail");
        requestHeader.put("timestamp", OffsetDateTime.now().toString());
        requestHeader.put("originalName", "BulkLoanService");
        requestHeader.put("originalId", UUID.randomUUID().toString());
        requestHeader.put("originalTimestamp", OffsetDateTime.now().toString());
        requestHeader.put("languageCode", "fr");
        requestHeader.put("userCode", "MMMB");
        requestHeader.put("channelCode", "WEB");

        JSONObject thirdPartyIdentifier = new JSONObject();
        thirdPartyIdentifier.put("thirdPartyCode", thirdPartyCode);

        JSONObject getThirdPartyDetailRequest = new JSONObject();
        getThirdPartyDetailRequest.put("thirdPartyIdentifier", thirdPartyIdentifier);

        JSONObject requestFlow = new JSONObject();
        requestFlow.put("requestHeader", requestHeader);
        requestFlow.put("getThirdPartyDetailRequest", getThirdPartyDetailRequest);

        JSONObject root = new JSONObject();
        root.put("getThirdPartyDetailRequestFlow", requestFlow);

        log.info("getThirdPartyDetail request body : {}", root.toString());

        ResponseEntity<String> response = amplitudeFeignClient.getThirdPartyDetail(
                "Bearer " + accessToken,
                root.toString()
        );

        String rawResponse = response.getBody();
        log.info("getThirdPartyDetail réponse brute : {}", rawResponse);

        return parseThirdPartyDetail(rawResponse);
    }


    private ThirdPartyDetailResultDTO parseThirdPartyDetail(String rawResponse) throws Exception {

        JSONObject rootJson   = new JSONObject(rawResponse);
        JSONObject detail     = rootJson.optJSONObject("Envelope")
                .optJSONObject("Body")
                .optJSONObject("getThirdPartyDetailResponseFlow")
                .optJSONObject("getThirdPartyDetailResponse");

        if (detail == null) {
            log.error("Problème lors de la récupération du détail du représentant du client: {}", rawResponse);
            throw new RuntimeException("Problème lors de la récupération du détail du représentant du client.");
        }

        String statusCode     = rootJson.optJSONObject("Envelope")
                .optJSONObject("Body")
                .optJSONObject("getThirdPartyDetailResponseFlow")
                .optJSONObject("responseStatus")
                .optString("statusCode");

        if (!statusCode.equals("0") && !statusCode.equals("1")) {
            log.error("Problème lors de la récupération du détail du représentant du client: {}", rawResponse);
            throw new RuntimeException("Problème lors de la récupération du détail du représentant du client.");
        }

        JSONObject thirdParty = detail.optJSONObject("thirdParty");
        String thirdPartyNumber = thirdParty != null ? thirdParty.optString("thirdPartyNumber", "") : "";
        String displayedName    = thirdParty != null ? thirdParty.optString("displayedName", "")    : "";

        JSONObject titleCodeObj  = detail.optJSONObject("titleCode");
        String titleCode         = titleCodeObj != null ? titleCodeObj.optString("code", "")        : "";
        String titleDesignation  = titleCodeObj != null ? titleCodeObj.optString("designation", "") : "";

        JSONObject situation              = detail.optJSONObject("thirdPartySituation");
        JSONObject nationality            = situation != null ? situation.optJSONObject("nationality")          : null;
        JSONObject countryOfResidence     = situation != null ? situation.optJSONObject("countryOfResidence")   : null;
        String nationalityCode            = nationality        != null ? nationality.optString("code", "")            : "";
        String nationalityDesignation     = nationality        != null ? nationality.optString("designation", "")     : "";
        String countryCode                = countryOfResidence != null ? countryOfResidence.optString("code", "")     : "";
        String countryDesignation         = countryOfResidence != null ? countryOfResidence.optString("designation", "") : "";

        JSONObject monitoring             = detail.optJSONObject("monitoring");
        JSONObject contactUser            = monitoring != null ? monitoring.optJSONObject("contactUser")            : null;
        JSONObject lastModifUser          = monitoring != null ? monitoring.optJSONObject("lastModificationUser")   : null;
        String contactUserCode            = contactUser   != null ? contactUser.optString("code", "")   : "";
        String contactUserName            = contactUser   != null ? contactUser.optString("name", "")   : "";
        String lastModificationDate       = monitoring    != null ? monitoring.optString("lastModificationDate", "") : "";
        String lastModifUserCode          = lastModifUser != null ? lastModifUser.optString("code", "") : "";
        String lastModifUserName          = lastModifUser != null ? lastModifUser.optString("name", "") : "";

        JSONObject thirdPartyInfo         = detail.optJSONObject("thirdPartyInformation");
        JSONObject individualInfo         = thirdPartyInfo != null ? thirdPartyInfo.optJSONObject("individualThirdPartyInformation") : null;
        String firstName                  = individualInfo != null ? individualInfo.optString("firstName", "")   : "";
        String middleName                 = individualInfo != null ? individualInfo.optString("middleName", "")  : "";

        JSONObject birthInfo              = individualInfo != null ? individualInfo.optJSONObject("birthInformation") : null;
        String holderSex                  = birthInfo != null ? birthInfo.optString("holderSex", "")      : "";
        String maidenName                 = birthInfo != null ? birthInfo.optString("maidenName", "")     : "";
        String birthDate                  = birthInfo != null ? birthInfo.optString("birthDate", "")      : "";
        String birthCity                  = birthInfo != null ? birthInfo.optString("birthCity", "")      : "";
        String birthCounty                = birthInfo != null ? birthInfo.optString("birthCounty", "")    : "";
        String holderMotherName           = birthInfo != null ? birthInfo.optString("holderMotherName", "") : "";

        JSONObject idPaperInfo            = individualInfo != null ? individualInfo.optJSONObject("idPaperInformation") : null;
        JSONObject idPaperType            = idPaperInfo != null ? idPaperInfo.optJSONObject("type") : null;
        String idPaperTypeCode            = idPaperType != null ? idPaperType.optString("code", "")        : "";
        String idPaperTypeDesignation     = idPaperType != null ? idPaperType.optString("designation", "") : "";
        Long idPaperNumber                = idPaperInfo != null ? idPaperInfo.optLong("idPaperNumber", 0L) : 0L;
        String idPaperDeliveryPlace       = idPaperInfo != null ? idPaperInfo.optString("idPaperDeliveryPlace", "")     : "";
        String organisationWhichDeliver   = idPaperInfo != null ? idPaperInfo.optString("organisationWhichDeliver", "") : "";
        String nationalIdentifier         = idPaperInfo != null ? idPaperInfo.optString("nationalIdentifier", "")      : "";

        JSONObject situationInfo          = individualInfo != null ? individualInfo.optJSONObject("situationInformation") : null;
        JSONObject familyStatus           = situationInfo  != null ? situationInfo.optJSONObject("familyStatus")          : null;
        String familyStatusCode           = familyStatus != null ? familyStatus.optString("code", "")        : "";
        String familyStatusDesignation    = familyStatus != null ? familyStatus.optString("designation", "") : "";

        JSONObject phoneNumbersList       = detail.optJSONObject("phoneNumbersList");
        JSONObject thirdPartyPhoneNumber  = phoneNumbersList != null ? phoneNumbersList.optJSONObject("thirdPartyPhoneNumber") : null;
        JSONObject phoneTypeObj           = thirdPartyPhoneNumber != null ? thirdPartyPhoneNumber.optJSONObject("phoneType")            : null;
        JSONObject phoneFormatObj         = thirdPartyPhoneNumber != null ? thirdPartyPhoneNumber.optJSONObject("formatOfTelephoneNumber") : null;
        String phoneTypeCode              = phoneTypeObj   != null ? phoneTypeObj.optString("code", "")          : "";
        String phoneTypeDesignation       = phoneTypeObj   != null ? phoneTypeObj.optString("designation", "")   : "";
        String phoneNumber                = thirdPartyPhoneNumber != null ? thirdPartyPhoneNumber.optString("phoneNumber", "") : "";
        String phoneFormatCode            = phoneFormatObj != null ? phoneFormatObj.optString("code", "")        : "";
        String phoneFormatDesignation     = phoneFormatObj != null ? phoneFormatObj.optString("designation", "") : "";

        return ThirdPartyDetailResultDTO.builder()
                .thirdPartyNumber(thirdPartyNumber)
                .displayedName(displayedName)
                .thirdPartyType(detail.optString("thirdPartyType", ""))
                .lastName(detail.optString("lastName", ""))
                .titleCode(titleCode)
                .titleDesignation(titleDesignation)
                .guarantor(detail.optBoolean("guarantor", false))
                .nationalityCode(nationalityCode)
                .nationalityDesignation(nationalityDesignation)
                .countryOfResidenceCode(countryCode)
                .countryOfResidenceDesignation(countryDesignation)
                .contactUserCode(contactUserCode)
                .contactUserName(contactUserName)
                .lastModificationDate(lastModificationDate)
                .lastModificationUserCode(lastModifUserCode)
                .lastModificationUserName(lastModifUserName)
                .firstName(firstName)
                .middleName(middleName)
                .holderSex(holderSex)
                .maidenName(maidenName)
                .birthDate(birthDate)
                .birthCity(birthCity)
                .birthCounty(birthCounty)
                .holderMotherName(holderMotherName)
                .idPaperTypeCode(idPaperTypeCode)
                .idPaperTypeDesignation(idPaperTypeDesignation)
                .idPaperNumber(idPaperNumber)
                .idPaperDeliveryPlace(idPaperDeliveryPlace)
                .organisationWhichDeliver(organisationWhichDeliver)
                .nationalIdentifier(nationalIdentifier)
                .familyStatusCode(familyStatusCode)
                .familyStatusDesignation(familyStatusDesignation)
                .phoneType(phoneTypeCode)
                .phoneTypeDesignation(phoneTypeDesignation)
                .phoneNumber(phoneNumber)
                .phoneFormatCode(phoneFormatCode)
                .phoneFormatDesignation(phoneFormatDesignation)
                .build();
    }
}