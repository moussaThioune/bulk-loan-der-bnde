package org.stt.sib_service.client;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.stt.sib_service.dto.amplitude.dco.DcoRequestDTO;
import org.stt.sib_service.dto.amplitude.dco.DcoResponseDTO;
import org.stt.sib_service.dto.amplitude.ged.GedDetailRequestDTO;
import org.stt.sib_service.dto.amplitude.ged.GedDetailResponseDTO;
import org.stt.sib_service.dto.amplitude.ged.GedRequestDTO;
import org.stt.sib_service.dto.amplitude.ged.GedResponseDTO;
import org.stt.sib_service.dto.amplitude.gedSearch.GedSearchRequestDTO;
import org.stt.sib_service.dto.amplitude.gedSearch.GedSearchResponseDTO;
import java.util.List;
import java.util.Map;


@FeignClient(name = "amplitude-client", url = "${amp.base-url}")
public interface AmplitudeFeignClient {

    @PostMapping(
            value = "/partners/stt-bulkloan/amplitude/customer/detail",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    ResponseEntity<String> getCustomerDetail(
            @RequestHeader("Authorization") String authorization,
            @RequestBody String body
    );

    @PostMapping("/partners/stt-bulkloan/amplitude/account/detail")
    String getAccountDetail(
            @RequestHeader("Authorization") String bearerToken,
            @RequestBody Map<String, Object> requestBody
    );

    @PostMapping(value = "/partners/stt-bulkloan/amplitude/transfer/fund-reservation/cancellation",
            consumes = "application/json")
    ResponseEntity<String> cancelFundReservation(
            @RequestHeader("Authorization") String authorization,
            @RequestBody String body
    );


    @PostMapping(value = "/partners/stt-bulkloan/amplitude/loan/amortizable-loan/detail",
            consumes = "application/json")
    ResponseEntity<String> getAmortizableLoanDetail(
            @RequestHeader("Authorization") String authorization,
            @RequestBody String body
    );


    @PostMapping(value = "/partners/stt-bulkloan/amplitude/loan/amortizable-loan/final-validation-step/creation",
            consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<String> createAmortizableLoanFinalValidationStep(
            @RequestHeader("Authorization") String authorization,
            @RequestBody String body
    );


    @PostMapping(value = "/partners/stt-bulkloan/amplitude/loan/amortizable-loan/intermediate-validation-step/creation",
            consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<String> createAmortizableLoanIntermediateValidationStep(
            @RequestHeader("Authorization") String authorization,
            @RequestBody String body
    );


    @PostMapping(value = "/partners/stt-bulkloan/amplitude/loan/amortizable-loan/funds-release/creation",
            consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<String> createAmortizableLoanFundsRelease(
            @RequestHeader("Authorization") String authorization,
            @RequestBody String body
    );

    @PostMapping(value = "/partners/stt-bulkloan/amplitude/transfer/fund-reservation/creation",
            consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<String> createFundReservation(
            @RequestHeader("Authorization") String authorization,
            @RequestBody String body
    );


    @PostMapping(value = "/partners/stt-bulkloan/amplitude/loan/amortizable-loan/installment-plan-simulation/detail",
            consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<String> getAmortizableLoanInstallmentPlanSimulationDetail(
            @RequestHeader("Authorization") String authorization,
            @RequestBody String body
    );

    @PostMapping(value = "/partners/stt-bulkloan/amplitude/loan/amortizable-loan/creation",
            consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<String> createAmortizableLoan(
            @RequestHeader("Authorization") String authorization,
            @RequestBody String body
    );

    @PostMapping(
            value = "/partners/stt-bulkloan/amplitude/account/list",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )

    ResponseEntity<String> getAccountList(
            @RequestHeader("Authorization") String authorization,
            @RequestBody String body
    );

    @PostMapping(
            value = "/partners/stt-bulkloan/amplitude/customer/leaders/list",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )

    ResponseEntity<String> getCustomerLeadersList(
            @RequestHeader("Authorization") String authorization,
            @RequestBody String body
    );

    @GetMapping(value = "/amplitude/bankparam/liste-agence", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<String> getListeAgence();

    @GetMapping(

            value    = "/amplitude/bankparam/dco",

            produces = MediaType.APPLICATION_JSON_VALUE

    )

    List<DcoResponseDTO> getDco(
            @RequestHeader("Authorization") String authorization,
            @SpringQueryMap DcoRequestDTO request
    );


    @PostMapping(
            value    = "/partners/stt-bulkloan/amplitude/bankparam/ged/documents",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )

    GedResponseDTO createDocument(
            @RequestHeader("Authorization") String authorization,
            @RequestBody GedRequestDTO request
    );

    @PostMapping(
            value    = "/partners/stt-bulkloan/amplitude/bankparam/ged/documents/search",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )

    GedSearchResponseDTO searchDocuments(
            @RequestHeader("Authorization") String authorization,
            @RequestBody GedSearchRequestDTO request
    );

    @PostMapping(
            value    = "/partners/stt-bulkloan/amplitude/bankparam/ged/documents/{documentCode}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )

    GedDetailResponseDTO getDocumentDetail(
            @RequestHeader("Authorization") String authorization,
            @PathVariable("documentCode")   String documentCode,
            @RequestBody GedDetailRequestDTO request
    );


    @PostMapping(value = "/partners/stt-bulkloan/amplitude/customer/leaders/list",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<String> getCustomerLeaders(
            @RequestHeader("Authorization") String authorization,
            @RequestBody String requestBody
    );


    @PostMapping(value = "/partners/stt-bulkloan/amplitude/customer/getThirdPartyDetail",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<String> getThirdPartyDetail(
            @RequestHeader("Authorization") String authorization,
            @RequestBody String requestBody
    );

}