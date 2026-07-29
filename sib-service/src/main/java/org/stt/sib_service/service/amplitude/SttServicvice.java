package org.stt.sib_service.service.amplitude;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.codehaus.jettison.json.JSONObject;
import org.springframework.stereotype.Service;
import org.stt.sib_service.client.AmplitudeFeignClient;
import org.stt.sib_service.client.AmplitudePartnerClient;
import org.stt.sib_service.dto.AccountDetailRequestDTO;
import org.stt.sib_service.dto.AccountDetailResponseDTO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class SttServicvice {

    private final AmplitudePartnerClient amplitudePartnerClient;
    private final TokenService tokenService;
    private final AmplitudeFeignClient amplitudeFeignClient;

    public AccountDetailResponseDTO getAccountDetail(AccountDetailRequestDTO request) {
        try {
            String token = tokenService.getAccessToken();
            String bearerToken = "Bearer " + token;

            Map<String, Object> requestBody = buildRequestBody(
                    request.getBranch(),
                    request.getCurrency(),
                    request.getAccount()
            );

            log.info("=== ACCOUNT DETAIL REQUEST ===");
            log.info("Branch={}, Currency={}, Account={}",
                    request.getBranch(), request.getCurrency(), request.getAccount());

            String rawResponse = amplitudeFeignClient.getAccountDetail(bearerToken, requestBody);
            log.info("=== ACCOUNT DETAIL RAW RESPONSE ===\n{}", rawResponse);

            JSONObject jsonResponse = new JSONObject(rawResponse);

            String statusCode = jsonResponse
                    .getJSONObject("Envelope")
                    .getJSONObject("Body")
                    .getJSONObject("getAccountDetailResponseFlow")
                    .getJSONObject("responseStatus")
                    .getString("statusCode");

            if (!"0".equals(statusCode)) {
                throw new RuntimeException("Amplitude error: statusCode=" + statusCode);
            }

            return mapToDTO(jsonResponse);

        } catch (Exception e) {
            log.error("Erreur getAccountDetail: {}", e.getMessage(), e);
            throw new RuntimeException("Erreur récupération détail compte: " + e.getMessage(), e);
        }
    }


    private Map<String, Object> buildRequestBody(String branch, String currency, String account) {
        Map<String, Object> accountIdentifier = new LinkedHashMap<>();
        accountIdentifier.put("branch",   branch);
        accountIdentifier.put("currency", currency);
        accountIdentifier.put("account",  account);

        Map<String, Object> getAccountDetailRequest = new LinkedHashMap<>();
        getAccountDetailRequest.put("accountIdentifier", accountIdentifier);

        Map<String, Object> requestHeader = new LinkedHashMap<>();
        requestHeader.put("requestId",   UUID.randomUUID().toString());
        requestHeader.put("serviceName", "AccountDetail");
        requestHeader.put("timestamp",   OffsetDateTime.now().toString());
        requestHeader.put("userCode",    "STT");

        Map<String, Object> flow = new LinkedHashMap<>();
        flow.put("requestHeader",           requestHeader);
        flow.put("getAccountDetailRequest", getAccountDetailRequest);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("getAccountDetailRequestFlow", flow);

        return body;
    }

    private AccountDetailResponseDTO mapToDTO(JSONObject json) throws Exception {
        JSONObject detail = json
                .getJSONObject("Envelope")
                .getJSONObject("Body")
                .getJSONObject("getAccountDetailResponseFlow")
                .getJSONObject("getAccountDetailResponse");

        AccountDetailResponseDTO dto = new AccountDetailResponseDTO();

        dto.setAccountNumber(detail.optString("accountNumber", null));
        dto.setAccountDesignation(detail.optString("accountDesignation", null));
        dto.setAccountingBalance(detail.optDouble("accountingBalance", 0));
        dto.setIndicativeBalance(detail.optDouble("indicativeBalance", 0));
        dto.setAvailableBalance(detail.optDouble("availableBalance", 0));
        dto.setOpeningDate(detail.optString("openingDate", null));
        dto.setClosedAccount(detail.optBoolean("closedAccount", false));

        if (!detail.isNull("customer")) {
            JSONObject customer = detail.getJSONObject("customer");
            dto.setCustomerNumber(customer.optString("customerNumber", null));
            dto.setCustomerName(customer.optString("displayedName", null));
        }

        if (!detail.isNull("branch")) {
            JSONObject branch = detail.getJSONObject("branch");
            dto.setBranchCode(branch.optString("code", null));
            dto.setBranchDesignation(branch.optString("designation", null));
        }

        if (!detail.isNull("currency")) {
            JSONObject currency = detail.getJSONObject("currency");
            dto.setCurrencyCode(currency.optString("alphaCode", null));
            dto.setCurrencyDesignation(currency.optString("designation", null));
        }

        if (!detail.isNull("product")) {
            JSONObject product = detail.getJSONObject("product");
            dto.setProductCode(product.optString("code", null));
            dto.setProductDesignation(product.optString("designation", null));
        }


        try {
            String iban = detail
                    .getJSONObject("stoppages")
                    .getJSONObject("stoppage")
                    .getJSONObject("account")
                    .getJSONObject("accountNumber")
                    .getJSONObject("ibanFormatAccount")
                    .getString("value");
            dto.setIbanAccount(iban);
        } catch (Exception e) {
            log.warn("IBAN non disponible: {}", e.getMessage());
        }

        return dto;
    }


    String generateMsgId() {
        return ("MSNB014" + LocalDate.now().toString().replaceAll("-", "") + UUID.randomUUID().toString().replaceAll("-", "").substring(0, 20));
    }

    String getDateFormat(LocalDateTime dateTime, String format) {
        return  dateTime.format(DateTimeFormatter.ofPattern(format));
    }
}
