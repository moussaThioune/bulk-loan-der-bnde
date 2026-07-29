package com.galsendevs.fichetransmissionservice.client;
import com.galsendevs.fichetransmissionservice.dto.*;
import com.galsendevs.fichetransmissionservice.dto.der.CreateCompteRequestDTO;
import com.galsendevs.fichetransmissionservice.dto.parametrage.CreateFundReservationResultDTO;
import com.galsendevs.fichetransmissionservice.dto.transmissionFile.AmplitudeTokenDTO;
import com.galsendevs.fichetransmissionservice.dto.transmissionFile.CustomerLeadersResultDTO;
import com.galsendevs.fichetransmissionservice.dto.transmissionFile.ThirdPartyDetailResultDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;


@FeignClient(
        name = "sib-service",
        configuration = FeignConfig.class
)
public interface SibClient {
    @GetMapping("/sib/{customerCode}/detail")
    CustomerDetailDTO getCustomerDetail(@PathVariable("customerCode") String customerCode);

    @GetMapping("/sib/customers/{customerCode}/leaders")
    CustomerLeadersResultDTO getCustomerLeaders(@PathVariable("customerCode") String customerCode);

    @GetMapping("/sib/third-party-detail/{thirdPartyCode}")
    ThirdPartyDetailResultDTO getCustomerLeaderThirdPartyDetail(@PathVariable("thirdPartyCode") String thirdPartyCode);

    @PostMapping("/sib/create-loan")
    ResponseEntity<CreateLoanResultDTO> createLoan(@RequestBody CreateLoanRequestDTO dto);

    @PostMapping("/sib/loan-detail")
    ResponseEntity<?> getAmortizableLoanDetail(@RequestBody GetAmortizableLoanDetailRequestDTO dto);

    @PostMapping("/sib/loan-funds-release")
    CreateFundReservationResultDTO createFundsRelease(@RequestBody CreateFundReservationResultDTO dto);

    @PostMapping("/sib/loan-final-validation")
    ResponseEntity<CreateFinalValidationStepResultDTO> createFinalValidationStep(
            @RequestBody CreateFinalValidationStepRequestDTO dto
    );

    @PostMapping("/sib/loan-intermediate-validation")
    ResponseEntity<CreateIntermediateValidationStepResultDTO> createIntermediateValidationStep(
            @RequestBody CreateIntermediateValidationStepRequestDTO dto
    );

    @GetMapping("/sib/accounts/{customerNumber}")
    ResponseEntity<AccountListResultDTO> getAccountsListByCustomerNumber(@PathVariable String customerNumber);

    @PostMapping("/sib/account/detail")
    ResponseEntity<AccountDto> getAccountDetail(@RequestBody AccountDetailRequestDTO request);

    @GetMapping("/sib/agencies/list")
    ResponseEntity<List<AgenceDTO>> getAgenciesList();

    @PostMapping("/sib/fund-reservation")
    ResponseEntity<FundReservationResponseDto> createFundReservation(@RequestBody CreateFundReservationRequestDTO dto);

    @PostMapping("/create/account")
    ResponseEntity<CreateCompteResultDTO> createAccount(@RequestBody CreateCompteRequestDTO dto);

    @PostMapping("/create/transfer")
    ResponseEntity<CreateTransferResponseDto> createTransfer(@RequestBody CreateTransferRequestDto dto);

    @GetMapping("/sib/amplitude-access-token")
    ResponseEntity<AmplitudeTokenDTO> getAmplitudeAccessToken();
}
