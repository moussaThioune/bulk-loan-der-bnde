package org.stt.sib_service.controlller;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.stt.sib_service.client.AmplitudeFeignClient;
import org.stt.sib_service.dto.AccountDetailRequestDTO;
import org.stt.sib_service.dto.AccountDetailResponseDTO;
import org.stt.sib_service.dto.CreateTransferResponseDto;
import org.stt.sib_service.dto.amplitude.*;
import org.stt.sib_service.dto.amplitude.dco.ApiErrorResponse;
import org.stt.sib_service.dto.amplitude.dco.DcoRequestDTO;
import org.stt.sib_service.dto.amplitude.dco.DcoResponseDTO;
import org.stt.sib_service.dto.amplitude.ged.GedDetailRequestDTO;
import org.stt.sib_service.dto.amplitude.ged.GedDetailResponseDTO;
import org.stt.sib_service.dto.amplitude.ged.GedRequestDTO;
import org.stt.sib_service.dto.amplitude.ged.GedResponseDTO;
import org.stt.sib_service.dto.amplitude.gedSearch.GedSearchRequestDTO;
import org.stt.sib_service.dto.amplitude.gedSearch.GedSearchResponseDTO;
import org.stt.sib_service.service.amplitude.AmplitudeService;
import org.stt.sib_service.service.amplitude.SttServicvice;
import org.stt.sib_service.service.amplitude.TokenService;

import java.io.IOException;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.stt.sib_service.constantes.Constantes.*;


@RestController
@RequestMapping("/sib")
@RequiredArgsConstructor
@CrossOrigin
@Slf4j
public class AmplitudeController {

    private final AmplitudeService amplitudeService;
    private final SttServicvice sttServicvice;
    private final TokenService tokenService;
    private final AmplitudeFeignClient amplitudeFeignClient;

    @GetMapping(
            value = "/{customerCode}/detail",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> getCustomerDetail(@PathVariable String customerCode) {

        log.info("Requête détail client reçue - customerCode={}", customerCode);

        try {
            CustomerDetailResultDTO result =
                    amplitudeService.getCustomerDetail(customerCode);
            return ResponseEntity.ok(result);

        } catch (FeignException.BadRequest ex) {
            log.error(LOG_FEIGN_ERROR, 400, ex.contentUTF8());
            return buildError(HttpStatus.BAD_REQUEST,
                    ERR_400_MESSAGE, ERR_400_DESCRIPTION);

        } catch (FeignException.NotFound ex) {
            return buildError(HttpStatus.NOT_FOUND,
                    ERR_404_MESSAGE, ERR_404_DESCRIPTION);

        } catch (FeignException.MethodNotAllowed ex) {
            return buildError(HttpStatus.METHOD_NOT_ALLOWED,
                    ERR_405_MESSAGE, ERR_405_DESCRIPTION);

        } catch (FeignException.NotAcceptable ex) {
            return buildError(HttpStatus.NOT_ACCEPTABLE,
                    ERR_406_MESSAGE, ERR_406_DESCRIPTION);

        } catch (FeignException.UnsupportedMediaType ex) {
            return buildError(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    ERR_415_MESSAGE, ERR_415_DESCRIPTION);

        } catch (FeignException.InternalServerError ex) {
            log.error(LOG_FEIGN_ERROR, 500, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);

        } catch (FeignException ex) {
            int status = ex.status();
            if (status == 501)
                return buildError(HttpStatus.NOT_IMPLEMENTED,
                        ERR_501_MESSAGE, ERR_501_DESCRIPTION);
            if (status == 503)
                return buildError(HttpStatus.SERVICE_UNAVAILABLE,
                        ERR_503_MESSAGE, ERR_503_DESCRIPTION);
            log.error(LOG_FEIGN_ERROR, status, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);

        } catch (Exception ex) {
            log.error(LOG_UNEXPECTED, ex.getMessage());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);
        }
    }


    @PostMapping("/account/detail")
    public ResponseEntity<?> getAccountDetail(@RequestBody AccountDetailRequestDTO request) {

        log.info("GET account detail: branch={}, currency={}, account={}",
                request.getBranch(), request.getCurrency(), request.getAccount());

        try {
            AccountDetailResponseDTO result = sttServicvice.getAccountDetail(request);
            return ResponseEntity.ok(result);

        } catch (FeignException.BadRequest ex) {
            log.error(LOG_FEIGN_ERROR, 400, ex.contentUTF8());
            return buildError(HttpStatus.BAD_REQUEST,
                    ERR_400_MESSAGE, ERR_400_DESCRIPTION);

        } catch (FeignException.NotFound ex) {
            return buildError(HttpStatus.NOT_FOUND,
                    ERR_404_MESSAGE, ERR_404_DESCRIPTION);

        } catch (FeignException.MethodNotAllowed ex) {
            return buildError(HttpStatus.METHOD_NOT_ALLOWED,
                    ERR_405_MESSAGE, ERR_405_DESCRIPTION);

        } catch (FeignException.NotAcceptable ex) {
            return buildError(HttpStatus.NOT_ACCEPTABLE,
                    ERR_406_MESSAGE, ERR_406_DESCRIPTION);

        } catch (FeignException.UnsupportedMediaType ex) {
            return buildError(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    ERR_415_MESSAGE, ERR_415_DESCRIPTION);

        } catch (FeignException.InternalServerError ex) {
            log.error(LOG_FEIGN_ERROR, 500, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);

        } catch (FeignException ex) {
            int status = ex.status();
            if (status == 501)
                return buildError(HttpStatus.NOT_IMPLEMENTED,
                        ERR_501_MESSAGE, ERR_501_DESCRIPTION);
            if (status == 503)
                return buildError(HttpStatus.SERVICE_UNAVAILABLE,
                        ERR_503_MESSAGE, ERR_503_DESCRIPTION);
            log.error(LOG_FEIGN_ERROR, status, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);

        } catch (Exception ex) {
            log.error(LOG_UNEXPECTED, ex.getMessage());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);
        }
    }

    @GetMapping(
            value = "/accounts/{customerNumber}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> getAccountListByCustomerNumber(
            @PathVariable String customerNumber) {

        log.info("Requête liste comptes reçue - customerNumber={}", customerNumber);

        try {
            AccountListResultDTO result = amplitudeService.getAccountListByCustomerNumber(customerNumber);
            return ResponseEntity.ok(result);

        } catch (FeignException.BadRequest ex) {
            log.error(LOG_FEIGN_ERROR, 400, ex.contentUTF8());
            return buildError(HttpStatus.BAD_REQUEST,
                    ERR_400_MESSAGE, ERR_400_DESCRIPTION);

        } catch (FeignException.NotFound ex) {
            return buildError(HttpStatus.NOT_FOUND,
                    ERR_404_MESSAGE, ERR_404_DESCRIPTION);

        } catch (FeignException.MethodNotAllowed ex) {
            return buildError(HttpStatus.METHOD_NOT_ALLOWED,
                    ERR_405_MESSAGE, ERR_405_DESCRIPTION);

        } catch (FeignException.NotAcceptable ex) {
            return buildError(HttpStatus.NOT_ACCEPTABLE,
                    ERR_406_MESSAGE, ERR_406_DESCRIPTION);

        } catch (FeignException.UnsupportedMediaType ex) {
            return buildError(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    ERR_415_MESSAGE, ERR_415_DESCRIPTION);

        } catch (FeignException.InternalServerError ex) {
            log.error(LOG_FEIGN_ERROR, 500, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);

        } catch (FeignException ex) {
            int status = ex.status();
            if (status == 501)
                return buildError(HttpStatus.NOT_IMPLEMENTED,
                        ERR_501_MESSAGE, ERR_501_DESCRIPTION);
            if (status == 503)
                return buildError(HttpStatus.SERVICE_UNAVAILABLE,
                        ERR_503_MESSAGE, ERR_503_DESCRIPTION);
            log.error(LOG_FEIGN_ERROR, status, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);

        } catch (Exception ex) {
            log.error(LOG_UNEXPECTED, ex.getMessage());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);
        }
    }



    @PostMapping("/amortizable-loan")
    public ResponseEntity<?> createAmortizableLoan(@RequestBody CreateLoanRequestDTO dto) {

        log.info("Création prêt amortissable : branchCode={}, customerCode={}, loanTypeCode={}",
                dto.getBranchCode(), dto.getCustomerCode(), dto.getLoanTypeCode());

        try {
            CreateLoanResultDTO result = amplitudeService.createAmortizableLoan(dto);
            return ResponseEntity.ok(result);

        } catch (FeignException.BadRequest ex) {
            log.error(LOG_FEIGN_ERROR, 400, ex.contentUTF8());
            return buildError(HttpStatus.BAD_REQUEST,
                    ERR_400_MESSAGE, ERR_400_DESCRIPTION);

        } catch (FeignException.NotFound ex) {
            return buildError(HttpStatus.NOT_FOUND,
                    ERR_404_MESSAGE, ERR_404_DESCRIPTION);

        } catch (FeignException.MethodNotAllowed ex) {
            return buildError(HttpStatus.METHOD_NOT_ALLOWED,
                    ERR_405_MESSAGE, ERR_405_DESCRIPTION);

        } catch (FeignException.NotAcceptable ex) {
            return buildError(HttpStatus.NOT_ACCEPTABLE,
                    ERR_406_MESSAGE, ERR_406_DESCRIPTION);

        } catch (FeignException.UnsupportedMediaType ex) {
            return buildError(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    ERR_415_MESSAGE, ERR_415_DESCRIPTION);

        } catch (FeignException.InternalServerError ex) {
            log.error(LOG_FEIGN_ERROR, 500, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);

        } catch (FeignException ex) {
            int status = ex.status();
            if (status == 501)
                return buildError(HttpStatus.NOT_IMPLEMENTED,
                        ERR_501_MESSAGE, ERR_501_DESCRIPTION);
            if (status == 503)
                return buildError(HttpStatus.SERVICE_UNAVAILABLE,
                        ERR_503_MESSAGE, ERR_503_DESCRIPTION);
            log.error(LOG_FEIGN_ERROR, status, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);

        } catch (Exception ex) {
            log.error(LOG_UNEXPECTED, ex.getMessage());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);
        }
    }

    @PostMapping("/loan-detail")
    public ResponseEntity<?> getAmortizableLoanDetail(@RequestBody GetAmortizableLoanDetailRequestDTO dto) {

        log.info("Détail prêt : branchCode={}, fileNumber={}", dto.getBranchCode(), dto.getFileNumber());

        try {
            GetAmortizableLoanDetailResultDTO result = amplitudeService.getAmortizableLoanDetail(dto);
            return ResponseEntity.ok(result);

        } catch (FeignException.BadRequest ex) {
            log.error(LOG_FEIGN_ERROR, 400, ex.contentUTF8());
            return buildError(HttpStatus.BAD_REQUEST,
                    ERR_400_MESSAGE, ERR_400_DESCRIPTION);

        } catch (FeignException.NotFound ex) {
            return buildError(HttpStatus.NOT_FOUND,
                    ERR_404_MESSAGE, ERR_404_DESCRIPTION);

        } catch (FeignException.MethodNotAllowed ex) {
            return buildError(HttpStatus.METHOD_NOT_ALLOWED,
                    ERR_405_MESSAGE, ERR_405_DESCRIPTION);

        } catch (FeignException.NotAcceptable ex) {
            return buildError(HttpStatus.NOT_ACCEPTABLE,
                    ERR_406_MESSAGE, ERR_406_DESCRIPTION);

        } catch (FeignException.UnsupportedMediaType ex) {
            return buildError(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    ERR_415_MESSAGE, ERR_415_DESCRIPTION);

        } catch (FeignException.InternalServerError ex) {
            log.error(LOG_FEIGN_ERROR, 500, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);

        } catch (FeignException ex) {
            int status = ex.status();
            if (status == 501)
                return buildError(HttpStatus.NOT_IMPLEMENTED,
                        ERR_501_MESSAGE, ERR_501_DESCRIPTION);
            if (status == 503)
                return buildError(HttpStatus.SERVICE_UNAVAILABLE,
                        ERR_503_MESSAGE, ERR_503_DESCRIPTION);
            log.error(LOG_FEIGN_ERROR, status, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);

        } catch (Exception ex) {
            log.error(LOG_UNEXPECTED, ex.getMessage());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);
        }
    }


    @PostMapping("/cancel-reservation")
    public ResponseEntity<?> cancelReservation(@RequestBody CancelFundReservationRequestDTO dto) {

        log.info("Annulation réservation : branch={}, operation={}, event={}, nature={}",
                dto.getBranch(), dto.getOperation(), dto.getEvent(), dto.getNature());

        try {
            CancelFundReservationResultDTO result = amplitudeService.cancelReservation(dto);
            return ResponseEntity.ok(result);

        } catch (FeignException.BadRequest ex) {
            log.error(LOG_FEIGN_ERROR, 400, ex.contentUTF8());
            return buildError(HttpStatus.BAD_REQUEST,
                    ERR_400_MESSAGE, ERR_400_DESCRIPTION);

        } catch (FeignException.NotFound ex) {
            return buildError(HttpStatus.NOT_FOUND,
                    ERR_404_MESSAGE, ERR_404_DESCRIPTION);

        } catch (FeignException.MethodNotAllowed ex) {
            return buildError(HttpStatus.METHOD_NOT_ALLOWED,
                    ERR_405_MESSAGE, ERR_405_DESCRIPTION);

        } catch (FeignException.NotAcceptable ex) {
            return buildError(HttpStatus.NOT_ACCEPTABLE,
                    ERR_406_MESSAGE, ERR_406_DESCRIPTION);

        } catch (FeignException.UnsupportedMediaType ex) {
            return buildError(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    ERR_415_MESSAGE, ERR_415_DESCRIPTION);

        } catch (FeignException.InternalServerError ex) {
            log.error(LOG_FEIGN_ERROR, 500, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);

        } catch (FeignException ex) {
            int status = ex.status();
            if (status == 501)
                return buildError(HttpStatus.NOT_IMPLEMENTED,
                        ERR_501_MESSAGE, ERR_501_DESCRIPTION);
            if (status == 503)
                return buildError(HttpStatus.SERVICE_UNAVAILABLE,
                        ERR_503_MESSAGE, ERR_503_DESCRIPTION);
            log.error(LOG_FEIGN_ERROR, status, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);

        } catch (Exception ex) {
            log.error(LOG_UNEXPECTED, ex.getMessage());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);
        }
    }


    @PostMapping("/create/account")
    public ResponseEntity<CreateCompteResultDTO> createAccount(@RequestBody CreateCompteRequestDTO dto) {

        log.info("Création compte pour customerCode={}, branchCode={}",
                dto.getCustomerCode(), dto.getBranchCode());

        try {
            CreateCompteResultDTO result = amplitudeService.createCompteAmplitude(dto);
            return ResponseEntity.ok(result);

        }
        catch (RuntimeException ex) {
            log.error(ex.getMessage(), ex);
            CreateCompteResultDTO result = new CreateCompteResultDTO();
            result.setAccountIsCreated(false);
            result.setMessage(ex.getMessage());
            return ResponseEntity.badRequest().body(result);

        }
        catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            CreateCompteResultDTO result = new CreateCompteResultDTO();
            result.setAccountIsCreated(false);
            result.setMessage(ex.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }


    @PostMapping("/create/transfer")
    public ResponseEntity<CreateTransferResponseDto> createTransfer(@RequestBody CreateTransferRequestDto dto) {

        log.info("Création transefert request: {}", dto);

        try {
            CreateTransferResponseDto result = amplitudeService.createTransferAmplitude(dto);
            return ResponseEntity.ok(result);
        }
        catch (RuntimeException ex) {
            log.error(ex.getMessage(), ex);
            CreateTransferResponseDto result = new CreateTransferResponseDto();
            result.setTransferSuccess(false);
            result.setMessage(ex.getMessage());
            return ResponseEntity.badRequest().body(result);

        }
        catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            CreateTransferResponseDto result = new CreateTransferResponseDto();
            result.setTransferSuccess(false);
            result.setMessage(ex.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    @PostMapping("/create-loan")
    public ResponseEntity<CreateLoanResultDTO> createLoan(@RequestBody CreateLoanRequestDTO dto) {

        log.info("Création prêt pour customerCode={}, branchCode={}, loanTypeCode={}",
                dto.getCustomerCode(), dto.getBranchCode(), dto.getLoanTypeCode());

        try {
            CreateLoanResultDTO result = amplitudeService.createLoan(dto);
            return ResponseEntity.ok(result);
        }
        catch (RuntimeException ex) {
            log.error(ex.getMessage(), ex);
            CreateLoanResultDTO result = new CreateLoanResultDTO();
            result.setStatusCode("-1");
            result.setMessage(ex.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
        catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            CreateLoanResultDTO result = new CreateLoanResultDTO();
            result.setStatusCode("-1");
            result.setMessage(ex.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    @PostMapping("/loan-final-validation")
    public ResponseEntity<CreateFinalValidationStepResultDTO> createFinalValidationStep(@RequestBody CreateFinalValidationStepRequestDTO dto) {

        log.info("Validation finale prêt : branchCode={}, fileNumber={}",
                dto.getBranchCode(), dto.getFileNumber());
        CreateFinalValidationStepResultDTO result = null;
        try {
            result = amplitudeService.createFinalValidationStep(dto);
            return ResponseEntity.ok(result);

        }
        catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(result);
        }
        catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            result = new CreateFinalValidationStepResultDTO();
            result.setStatusCode("-1");
            result.setMessage(ex.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    @PostMapping("/loan-intermediate-validation")
    public ResponseEntity<?> createIntermediateValidationStep(
            @RequestBody CreateIntermediateValidationStepRequestDTO dto) {

        log.info("Validation intermédiaire prêt : branchCode={}, fileNumber={}, validationType={}",
                dto.getBranchCode(), dto.getFileNumber(), dto.getValidationType());
        CreateIntermediateValidationStepResultDTO result = null;
        try {
            result = amplitudeService.createIntermediateValidationStep(dto);
            return ResponseEntity.ok(result);

        }
        catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(result);
        }
        catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            result = new CreateIntermediateValidationStepResultDTO();
            result.setStatusCode("-1");
            result.setMessage(ex.getMessage());
            return ResponseEntity.internalServerError().body(result);
        }
    }

    @PostMapping("/loan-funds-release")
    public ResponseEntity<?> createFundsRelease(@RequestBody CreateFundsReleaseRequestDTO dto) {

        log.info("Déblocage fonds : branchCode={}, fileNumber={}",
                dto.getBranchCode(), dto.getFileNumber());

        try {
            CreateFundsReleaseResultDTO result = amplitudeService.createFundsRelease(dto);
            return ResponseEntity.ok(result);

        } catch (FeignException.BadRequest ex) {
            log.error(LOG_FEIGN_ERROR, 400, ex.contentUTF8());
            return buildError(HttpStatus.BAD_REQUEST,
                    ERR_400_MESSAGE, ERR_400_DESCRIPTION);

        } catch (FeignException.NotFound ex) {
            return buildError(HttpStatus.NOT_FOUND,
                    ERR_404_MESSAGE, ERR_404_DESCRIPTION);

        } catch (FeignException.MethodNotAllowed ex) {
            return buildError(HttpStatus.METHOD_NOT_ALLOWED,
                    ERR_405_MESSAGE, ERR_405_DESCRIPTION);

        } catch (FeignException.NotAcceptable ex) {
            return buildError(HttpStatus.NOT_ACCEPTABLE,
                    ERR_406_MESSAGE, ERR_406_DESCRIPTION);

        } catch (FeignException.UnsupportedMediaType ex) {
            return buildError(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    ERR_415_MESSAGE, ERR_415_DESCRIPTION);

        } catch (FeignException.InternalServerError ex) {
            log.error(LOG_FEIGN_ERROR, 500, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);

        } catch (FeignException ex) {
            int status = ex.status();
            if (status == 501)
                return buildError(HttpStatus.NOT_IMPLEMENTED,
                        ERR_501_MESSAGE, ERR_501_DESCRIPTION);
            if (status == 503)
                return buildError(HttpStatus.SERVICE_UNAVAILABLE,
                        ERR_503_MESSAGE, ERR_503_DESCRIPTION);
            log.error(LOG_FEIGN_ERROR, status, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);

        } catch (Exception ex) {
            log.error(LOG_UNEXPECTED, ex.getMessage());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);
        }
    }

    // Avec la bonne reponse
    @PostMapping("/fund-reservation")
    public ResponseEntity<?> createFundReservation(@RequestBody CreateFundReservationRequestDTO dto) {

        log.info("Création réservation fonds : branch={}, account={}, amount={}",
                dto.getBranch(), dto.getAccountNumber(), dto.getAmount());

        try {
            CreateFundReservationResultDTO result = amplitudeService.createFundReservation(dto);
            return ResponseEntity.ok(result);

        } catch (FeignException.BadRequest ex) {
            log.error(LOG_FEIGN_ERROR, 400, ex.contentUTF8());
            return buildError(HttpStatus.BAD_REQUEST,
                    ERR_400_MESSAGE, ERR_400_DESCRIPTION);

        } catch (FeignException.NotFound ex) {
            return buildError(HttpStatus.NOT_FOUND,
                    ERR_404_MESSAGE, ERR_404_DESCRIPTION);

        } catch (FeignException.MethodNotAllowed ex) {
            return buildError(HttpStatus.METHOD_NOT_ALLOWED,
                    ERR_405_MESSAGE, ERR_405_DESCRIPTION);

        } catch (FeignException.NotAcceptable ex) {
            return buildError(HttpStatus.NOT_ACCEPTABLE,
                    ERR_406_MESSAGE, ERR_406_DESCRIPTION);

        } catch (FeignException.UnsupportedMediaType ex) {
            return buildError(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    ERR_415_MESSAGE, ERR_415_DESCRIPTION);

        } catch (FeignException.InternalServerError ex) {
            log.error(LOG_FEIGN_ERROR, 500, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);

        } catch (FeignException ex) {
            int status = ex.status();
            if (status == 501)
                return buildError(HttpStatus.NOT_IMPLEMENTED,
                        ERR_501_MESSAGE, ERR_501_DESCRIPTION);
            if (status == 503)
                return buildError(HttpStatus.SERVICE_UNAVAILABLE,
                        ERR_503_MESSAGE, ERR_503_DESCRIPTION);
            log.error(LOG_FEIGN_ERROR, status, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);

        } catch (Exception ex) {
            log.error(LOG_UNEXPECTED, ex.getMessage());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);
        }
    }

    @PostMapping("/amortizable-loan/simulation")
    public ResponseEntity<?> getAmortizableLoanInstallmentPlanSimulationDetail(
            @RequestBody InstallmentPlanSimulationRequestDTO request) {

        log.info("Requête simulation plan amortissement reçue - customerCode={}",
                request.getCustomerCode());

        try {
            InstallmentPlanSimulationResultDTO result = amplitudeService.simulate(request);
            return ResponseEntity.ok(result);

        } catch (FeignException.BadRequest ex) {
            log.error(LOG_FEIGN_ERROR, 400, ex.contentUTF8());
            return buildError(HttpStatus.BAD_REQUEST,
                    ERR_400_MESSAGE, ERR_400_DESCRIPTION);

        } catch (FeignException.NotFound ex) {
            return buildError(HttpStatus.NOT_FOUND,
                    ERR_404_MESSAGE, ERR_404_DESCRIPTION);

        } catch (FeignException.MethodNotAllowed ex) {
            return buildError(HttpStatus.METHOD_NOT_ALLOWED,
                    ERR_405_MESSAGE, ERR_405_DESCRIPTION);

        } catch (FeignException.NotAcceptable ex) {
            return buildError(HttpStatus.NOT_ACCEPTABLE,
                    ERR_406_MESSAGE, ERR_406_DESCRIPTION);

        } catch (FeignException.UnsupportedMediaType ex) {
            return buildError(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    ERR_415_MESSAGE, ERR_415_DESCRIPTION);

        } catch (FeignException.InternalServerError ex) {
            log.error(LOG_FEIGN_ERROR, 500, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);

        } catch (FeignException ex) {
            int status = ex.status();
            if (status == 501)
                return buildError(HttpStatus.NOT_IMPLEMENTED,
                        ERR_501_MESSAGE, ERR_501_DESCRIPTION);
            if (status == 503)
                return buildError(HttpStatus.SERVICE_UNAVAILABLE,
                        ERR_503_MESSAGE, ERR_503_DESCRIPTION);
            log.error(LOG_FEIGN_ERROR, status, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);

        } catch (Exception ex) {
            log.error(LOG_UNEXPECTED, ex.getMessage());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);
        }
    }


    @GetMapping(
            value = "/customers/{customerCode}/leaders",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> getCustomerLeadersList(
            @PathVariable String customerCode) {

        log.info("Requête liste dirigeants reçue - customerCode={}", customerCode);

        try {
            CustomerLeadersResultDTO result =
                    amplitudeService.getCustomerLeadersList(customerCode);
            return ResponseEntity.ok(result);

        } catch (FeignException.BadRequest ex) {
            log.error(LOG_FEIGN_ERROR, 400, ex.contentUTF8());
            return buildError(HttpStatus.BAD_REQUEST,
                    ERR_400_MESSAGE, ERR_400_DESCRIPTION);

        } catch (FeignException.NotFound ex) {
            return buildError(HttpStatus.NOT_FOUND,
                    ERR_404_MESSAGE, ERR_404_DESCRIPTION);

        } catch (FeignException.MethodNotAllowed ex) {
            return buildError(HttpStatus.METHOD_NOT_ALLOWED,
                    ERR_405_MESSAGE, ERR_405_DESCRIPTION);

        } catch (FeignException.NotAcceptable ex) {
            return buildError(HttpStatus.NOT_ACCEPTABLE,
                    ERR_406_MESSAGE, ERR_406_DESCRIPTION);

        } catch (FeignException.UnsupportedMediaType ex) {
            return buildError(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    ERR_415_MESSAGE, ERR_415_DESCRIPTION);

        } catch (FeignException.InternalServerError ex) {
            log.error(LOG_FEIGN_ERROR, 500, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);

        } catch (FeignException ex) {
            int status = ex.status();
            if (status == 501)
                return buildError(HttpStatus.NOT_IMPLEMENTED,
                        ERR_501_MESSAGE, ERR_501_DESCRIPTION);
            if (status == 503)
                return buildError(HttpStatus.SERVICE_UNAVAILABLE,
                        ERR_503_MESSAGE, ERR_503_DESCRIPTION);
            log.error(LOG_FEIGN_ERROR, status, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);

        } catch (Exception ex) {
            log.error(LOG_UNEXPECTED, ex.getMessage());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);
        }
    }


    @GetMapping(value = "/liste-agence", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getListeAgences() {
        try {
            List<AgenceDTO> result = amplitudeService.getListeAgences();
            return ResponseEntity.ok(result);

        } catch (FeignException.BadRequest ex) {
            log.error(LOG_FEIGN_ERROR, 400, ex.contentUTF8());
            return buildError(HttpStatus.BAD_REQUEST,
                    ERR_400_MESSAGE, ERR_400_DESCRIPTION);

        } catch (FeignException.NotFound ex) {
            return buildError(HttpStatus.NOT_FOUND,
                    ERR_404_MESSAGE, ERR_404_DESCRIPTION);

        } catch (FeignException.MethodNotAllowed ex) {
            return buildError(HttpStatus.METHOD_NOT_ALLOWED,
                    ERR_405_MESSAGE, ERR_405_DESCRIPTION);

        } catch (FeignException.NotAcceptable ex) {
            return buildError(HttpStatus.NOT_ACCEPTABLE,
                    ERR_406_MESSAGE, ERR_406_DESCRIPTION);

        } catch (FeignException.UnsupportedMediaType ex) {
            return buildError(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    ERR_415_MESSAGE, ERR_415_DESCRIPTION);

        } catch (FeignException.InternalServerError ex) {
            log.error(LOG_FEIGN_ERROR, 500, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);

        } catch (FeignException ex) {
            int status = ex.status();
            if (status == 501)
                return buildError(HttpStatus.NOT_IMPLEMENTED,
                        ERR_501_MESSAGE, ERR_501_DESCRIPTION);
            if (status == 503)
                return buildError(HttpStatus.SERVICE_UNAVAILABLE,
                        ERR_503_MESSAGE, ERR_503_DESCRIPTION);
            log.error(LOG_FEIGN_ERROR, status, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);

        } catch (Exception ex) {
            log.error(LOG_UNEXPECTED, ex.getMessage());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);
        }
    }


    @PostMapping(
            value    = "/documents",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Object> createDocument(
            @RequestBody GedRequestDTO request)
            throws IOException, NoSuchAlgorithmException,
            KeyStoreException, KeyManagementException {

        if (request == null
                || request.getRequestHeader() == null
                || request.getCreateDocumentRequest() == null) {
            return buildError(HttpStatus.BAD_REQUEST,
                    ERR_400_MESSAGE,
                    ERR_BODY_NULL);
        }

        if (request.getCreateDocumentRequest().getFile() == null
                || request.getCreateDocumentRequest().getFile().getFileContent() == null
                || request.getCreateDocumentRequest().getFile().getFileContent().isBlank()) {
            return buildError(HttpStatus.BAD_REQUEST,
                    ERR_400_MESSAGE,
                    ERR_FILE_CONTENT_REQUIRED);
        }

        String accessToken = tokenService.getAccessToken();
        log.info(LOG_TOKEN_GED, accessToken);

        try {
            GedResponseDTO response = amplitudeFeignClient.createDocument(
                    "Bearer " + accessToken,
                    request
            );

            if (response == null) {
                return buildError(HttpStatus.NOT_FOUND,
                        ERR_404_MESSAGE,
                        ERR_NO_RESPONSE);
            }

            return ResponseEntity.ok(response);

        } catch (FeignException.BadRequest ex) {
            log.error(LOG_FEIGN_ERROR, 400, ex.contentUTF8());
            return buildError(HttpStatus.BAD_REQUEST,
                    ERR_400_MESSAGE, ERR_400_DESCRIPTION);
        } catch (FeignException.NotFound ex) {
            return buildError(HttpStatus.NOT_FOUND,
                    ERR_404_MESSAGE, ERR_404_DESCRIPTION);
        } catch (FeignException.MethodNotAllowed ex) {
            return buildError(HttpStatus.METHOD_NOT_ALLOWED,
                    ERR_405_MESSAGE, ERR_405_DESCRIPTION);
        } catch (FeignException.NotAcceptable ex) {
            return buildError(HttpStatus.NOT_ACCEPTABLE,
                    ERR_406_MESSAGE, ERR_406_DESCRIPTION);
        } catch (FeignException.UnsupportedMediaType ex) {
            return buildError(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    ERR_415_MESSAGE, ERR_415_DESCRIPTION);
        } catch (FeignException.InternalServerError ex) {
            log.error(LOG_FEIGN_ERROR, 500, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);
        } catch (FeignException ex) {
            int status = ex.status();
            if (status == 501)
                return buildError(HttpStatus.NOT_IMPLEMENTED,
                        ERR_501_MESSAGE, ERR_501_DESCRIPTION);
            if (status == 503)
                return buildError(HttpStatus.SERVICE_UNAVAILABLE,
                        ERR_503_MESSAGE, ERR_503_DESCRIPTION);
            log.error(LOG_FEIGN_ERROR, status, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);
        } catch (Exception ex) {
            log.error(LOG_UNEXPECTED, ex.getMessage());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);
        }
    }

    @PostMapping(
            value    = "/documents/search",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Object> searchDocuments(
            @RequestBody GedSearchRequestDTO request)
            throws IOException, NoSuchAlgorithmException,
            KeyStoreException, KeyManagementException {

        if (request == null
                || request.getRequestHeader() == null
                || request.getGetDocumentListRequest() == null) {
            return buildError(HttpStatus.BAD_REQUEST,
                    ERR_400_MESSAGE,
                    ERR_BODY_NULL);
        }

        if (request.getGetDocumentListRequest().getCustomer() == null
                || request.getGetDocumentListRequest().getCustomer().getCustomer() == null
                || request.getGetDocumentListRequest().getCustomer().getCustomer().getCustomerNumber() == null
                || request.getGetDocumentListRequest().getCustomer().getCustomer().getCustomerNumber().isBlank()) {
            return buildError(HttpStatus.BAD_REQUEST,
                    ERR_400_MESSAGE,
                    ERR_CUSTOMER_NUMBER_REQUIRED);
        }

        String accessToken = tokenService.getAccessToken();
        log.info(LOG_TOKEN_GED_SEARCH, accessToken);

        try {
            GedSearchResponseDTO response = amplitudeFeignClient.searchDocuments(
                    "Bearer " + accessToken,
                    request
            );

            if (response == null) {
                return buildError(HttpStatus.NOT_FOUND,
                        ERR_404_MESSAGE,
                        ERR_NO_RESPONSE);
            }

            if (response.getDocuments() == null || response.getDocuments().isEmpty()) {
                return buildError(HttpStatus.NOT_FOUND,
                        ERR_404_MESSAGE,
                        ERR_NO_DOCUMENT);
            }

            return ResponseEntity.ok(response);

        } catch (FeignException.BadRequest ex) {
            log.error(LOG_FEIGN_ERROR, 400, ex.contentUTF8());
            return buildError(HttpStatus.BAD_REQUEST,
                    ERR_400_MESSAGE, ERR_400_DESCRIPTION);
        } catch (FeignException.NotFound ex) {
            return buildError(HttpStatus.NOT_FOUND,
                    ERR_404_MESSAGE, ERR_404_DESCRIPTION);
        } catch (FeignException.MethodNotAllowed ex) {
            return buildError(HttpStatus.METHOD_NOT_ALLOWED,
                    ERR_405_MESSAGE, ERR_405_DESCRIPTION);
        } catch (FeignException.NotAcceptable ex) {
            return buildError(HttpStatus.NOT_ACCEPTABLE,
                    ERR_406_MESSAGE, ERR_406_DESCRIPTION);
        } catch (FeignException.UnsupportedMediaType ex) {
            return buildError(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    ERR_415_MESSAGE, ERR_415_DESCRIPTION);
        } catch (FeignException.InternalServerError ex) {
            log.error(LOG_FEIGN_ERROR, 500, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);
        } catch (FeignException ex) {
            int status = ex.status();
            if (status == 501)
                return buildError(HttpStatus.NOT_IMPLEMENTED,
                        ERR_501_MESSAGE, ERR_501_DESCRIPTION);
            if (status == 503)
                return buildError(HttpStatus.SERVICE_UNAVAILABLE,
                        ERR_503_MESSAGE, ERR_503_DESCRIPTION);
            log.error(LOG_FEIGN_ERROR, status, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);
        } catch (Exception ex) {
            log.error(LOG_UNEXPECTED, ex.getMessage());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);
        }
    }



    @GetMapping(
            value    = "/dco",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Object> getDco(
            @RequestParam(required = false, defaultValue = "") String dateComptable,
            @RequestParam(required = false, defaultValue = "") String datePresentation)
            throws IOException, NoSuchAlgorithmException,
            KeyStoreException, KeyManagementException {

        String accessToken = tokenService.getAccessToken();
        log.info(LOG_TOKEN_DCO, accessToken);

        try {

            DcoRequestDTO request = DcoRequestDTO.builder()
                    .dateComptable(dateComptable)
                    .datePresentation(datePresentation)
                    .build();

            List<DcoResponseDTO> response = amplitudeFeignClient.getDco(
                    "Bearer " + accessToken,
                    request
            );

            if (response == null || response.isEmpty()) {
                return buildError(HttpStatus.NOT_FOUND,
                        ERR_404_MESSAGE,
                        ERR_NO_DCO);
            }

            return ResponseEntity.ok(response.get(0));

        } catch (FeignException.BadRequest ex) {
            log.error(LOG_FEIGN_ERROR, 400, ex.contentUTF8());
            return buildError(HttpStatus.BAD_REQUEST,
                    ERR_400_MESSAGE, ERR_400_DESCRIPTION);
        } catch (FeignException.NotFound ex) {
            return buildError(HttpStatus.NOT_FOUND,
                    ERR_404_MESSAGE, ERR_404_DESCRIPTION);
        } catch (FeignException.MethodNotAllowed ex) {
            return buildError(HttpStatus.METHOD_NOT_ALLOWED,
                    ERR_405_MESSAGE, ERR_405_DESCRIPTION);
        } catch (FeignException.NotAcceptable ex) {
            return buildError(HttpStatus.NOT_ACCEPTABLE,
                    ERR_406_MESSAGE, ERR_406_DESCRIPTION);
        } catch (FeignException.UnsupportedMediaType ex) {
            return buildError(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    ERR_415_MESSAGE, ERR_415_DESCRIPTION);
        } catch (FeignException.InternalServerError ex) {
            log.error(LOG_FEIGN_ERROR, 500, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);
        } catch (FeignException ex) {
            int status = ex.status();
            if (status == 501)
                return buildError(HttpStatus.NOT_IMPLEMENTED,
                        ERR_501_MESSAGE, ERR_501_DESCRIPTION);
            if (status == 503)
                return buildError(HttpStatus.SERVICE_UNAVAILABLE,
                        ERR_503_MESSAGE, ERR_503_DESCRIPTION);
            log.error(LOG_FEIGN_ERROR, status, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);
        } catch (Exception ex) {
            log.error(LOG_UNEXPECTED, ex.getMessage());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);
        }
    }



    @PostMapping(
            value    = "/documents/{documentCode}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Object> getDocumentDetail(
            @PathVariable("documentCode") String documentCode,
            @RequestBody GedDetailRequestDTO request)
            throws IOException, NoSuchAlgorithmException,
            KeyStoreException, KeyManagementException {

        if (documentCode == null || documentCode.isBlank()) {
            return buildError(HttpStatus.BAD_REQUEST,
                    ERR_400_MESSAGE,
                    "Le code document (documentCode) est obligatoire.");
        }

        if (request == null || request.getRequestHeader() == null) {
            return buildError(HttpStatus.BAD_REQUEST,
                    ERR_400_MESSAGE,
                    ERR_BODY_NULL);
        }

        String accessToken = tokenService.getAccessToken();
        log.info(LOG_TOKEN_GED, accessToken);

        try {
            GedDetailResponseDTO response = amplitudeFeignClient.getDocumentDetail(
                    "Bearer " + accessToken,
                    documentCode,
                    request
            );

            if (response == null) {
                return buildError(HttpStatus.NOT_FOUND,
                        ERR_404_MESSAGE,
                        ERR_NO_RESPONSE);
            }

            if (response.getFileContent() == null || response.getFileContent().isBlank()) {
                return buildError(HttpStatus.NOT_FOUND,
                        ERR_404_MESSAGE,
                        "Aucun contenu de fichier disponible pour ce document.");
            }

            return ResponseEntity.ok(response);

        } catch (FeignException.BadRequest ex) {
            log.error(LOG_FEIGN_ERROR, 400, ex.contentUTF8());
            return buildError(HttpStatus.BAD_REQUEST,
                    ERR_400_MESSAGE, ERR_400_DESCRIPTION);
        } catch (FeignException.NotFound ex) {
            return buildError(HttpStatus.NOT_FOUND,
                    ERR_404_MESSAGE, ERR_404_DESCRIPTION);
        } catch (FeignException.MethodNotAllowed ex) {
            return buildError(HttpStatus.METHOD_NOT_ALLOWED,
                    ERR_405_MESSAGE, ERR_405_DESCRIPTION);
        } catch (FeignException.NotAcceptable ex) {
            return buildError(HttpStatus.NOT_ACCEPTABLE,
                    ERR_406_MESSAGE, ERR_406_DESCRIPTION);
        } catch (FeignException.UnsupportedMediaType ex) {
            return buildError(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    ERR_415_MESSAGE, ERR_415_DESCRIPTION);
        } catch (FeignException.InternalServerError ex) {
            log.error(LOG_FEIGN_ERROR, 500, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);
        } catch (FeignException ex) {
            int status = ex.status();
            if (status == 501)
                return buildError(HttpStatus.NOT_IMPLEMENTED,
                        ERR_501_MESSAGE, ERR_501_DESCRIPTION);
            if (status == 503)
                return buildError(HttpStatus.SERVICE_UNAVAILABLE,
                        ERR_503_MESSAGE, ERR_503_DESCRIPTION);
            log.error(LOG_FEIGN_ERROR, status, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);
        } catch (Exception ex) {
            log.error(LOG_UNEXPECTED, ex.getMessage());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);
        }
    }

    @GetMapping("/customer-leaders/{customerCode}")
    public ResponseEntity<?> getCustomerLeaderList(
            @PathVariable String customerCode) {

        log.info("REST getCustomerLeaderList : customerCode={}", customerCode);

        try {
            CustomerLeadersListResultDTO result = amplitudeService.getCustomerLeaderList(customerCode);
            return ResponseEntity.ok(result);

        } catch (FeignException.BadRequest ex) {
            log.error(LOG_FEIGN_ERROR, 400, ex.contentUTF8());
            return buildError(HttpStatus.BAD_REQUEST,
                    ERR_400_MESSAGE, ERR_400_DESCRIPTION);

        } catch (FeignException.NotFound ex) {
            return buildError(HttpStatus.NOT_FOUND,
                    ERR_404_MESSAGE, ERR_404_DESCRIPTION);

        } catch (FeignException.MethodNotAllowed ex) {
            return buildError(HttpStatus.METHOD_NOT_ALLOWED,
                    ERR_405_MESSAGE, ERR_405_DESCRIPTION);

        } catch (FeignException.NotAcceptable ex) {
            return buildError(HttpStatus.NOT_ACCEPTABLE,
                    ERR_406_MESSAGE, ERR_406_DESCRIPTION);

        } catch (FeignException.UnsupportedMediaType ex) {
            return buildError(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    ERR_415_MESSAGE, ERR_415_DESCRIPTION);

        } catch (FeignException.InternalServerError ex) {
            log.error(LOG_FEIGN_ERROR, 500, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);

        } catch (FeignException ex) {
            int status = ex.status();
            if (status == 501)
                return buildError(HttpStatus.NOT_IMPLEMENTED,
                        ERR_501_MESSAGE, ERR_501_DESCRIPTION);
            if (status == 503)
                return buildError(HttpStatus.SERVICE_UNAVAILABLE,
                        ERR_503_MESSAGE, ERR_503_DESCRIPTION);
            log.error(LOG_FEIGN_ERROR, status, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);

        } catch (Exception ex) {
            log.error(LOG_UNEXPECTED, ex.getMessage());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);
        }
    }



    @GetMapping("/third-party-detail/{thirdPartyCode}")
    public ResponseEntity<?> getThirdPartyDetail(
            @PathVariable String thirdPartyCode) {

        log.info("REST getThirdPartyDetail : thirdPartyCode={}", thirdPartyCode);

        try {
            ThirdPartyDetailResultDTO result = amplitudeService.getThirdPartyDetail(thirdPartyCode);
            return ResponseEntity.ok(result);

        } catch (FeignException.BadRequest ex) {
            log.error(LOG_FEIGN_ERROR, 400, ex.contentUTF8());
            return buildError(HttpStatus.BAD_REQUEST,
                    ERR_400_MESSAGE, ERR_400_DESCRIPTION);

        } catch (FeignException.NotFound ex) {
            return buildError(HttpStatus.NOT_FOUND,
                    ERR_404_MESSAGE, ERR_404_DESCRIPTION);

        } catch (FeignException.MethodNotAllowed ex) {
            return buildError(HttpStatus.METHOD_NOT_ALLOWED,
                    ERR_405_MESSAGE, ERR_405_DESCRIPTION);

        } catch (FeignException.NotAcceptable ex) {
            return buildError(HttpStatus.NOT_ACCEPTABLE,
                    ERR_406_MESSAGE, ERR_406_DESCRIPTION);

        } catch (FeignException.UnsupportedMediaType ex) {
            return buildError(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    ERR_415_MESSAGE, ERR_415_DESCRIPTION);

        } catch (FeignException.InternalServerError ex) {
            log.error(LOG_FEIGN_ERROR, 500, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);

        } catch (FeignException ex) {
            int status = ex.status();
            if (status == 501)
                return buildError(HttpStatus.NOT_IMPLEMENTED,
                        ERR_501_MESSAGE, ERR_501_DESCRIPTION);
            if (status == 503)
                return buildError(HttpStatus.SERVICE_UNAVAILABLE,
                        ERR_503_MESSAGE, ERR_503_DESCRIPTION);
            log.error(LOG_FEIGN_ERROR, status, ex.contentUTF8());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);

        } catch (Exception ex) {
            log.error(LOG_UNEXPECTED, ex.getMessage());
            return buildError(HttpStatus.INTERNAL_SERVER_ERROR,
                    ERR_500_MESSAGE, ERR_500_DESCRIPTION);
        }
    }


    private ResponseEntity<Object> buildError(
            HttpStatus s, String msg, String desc) {
        return ResponseEntity.status(s)
                .body(new ApiErrorResponse(msg, desc));
    }

    @GetMapping("/amplitude-access-token")
    public ResponseEntity<?> getAmplitudeAccessToken() throws IOException, NoSuchAlgorithmException, KeyStoreException, KeyManagementException, JSONException {
        return ResponseEntity.ok(Map.of("accessToken", tokenService.getAccessToken()));
    }
}