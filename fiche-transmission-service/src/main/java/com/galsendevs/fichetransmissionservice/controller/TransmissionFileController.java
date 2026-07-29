package com.galsendevs.fichetransmissionservice.controller;
import com.galsendevs.fichetransmissionservice.client.SibClient;
import com.galsendevs.fichetransmissionservice.dto.*;
import com.galsendevs.fichetransmissionservice.dto.der.DerDTO;
import com.galsendevs.fichetransmissionservice.dto.parametrage.CreateFundReservationResultDTO;
import com.galsendevs.fichetransmissionservice.dto.partner.AjournementDTO;
import com.galsendevs.fichetransmissionservice.dto.partner.AnnulationDTO;
import com.galsendevs.fichetransmissionservice.dto.partner.RepportMADDTO;
import com.galsendevs.fichetransmissionservice.dto.partner.RestructurationDTO;
import com.galsendevs.fichetransmissionservice.dto.transmissionFile.*;
import com.galsendevs.fichetransmissionservice.entite.loan.PaymentOrder;
import com.galsendevs.fichetransmissionservice.entite.loan.PoBeneficiarie;
import com.galsendevs.fichetransmissionservice.entite.loan.TransmissionFile;
import com.galsendevs.fichetransmissionservice.enums.FileStatus;
import com.galsendevs.fichetransmissionservice.enums.ParamGen;
import com.galsendevs.fichetransmissionservice.exception.ApiException;
import com.galsendevs.fichetransmissionservice.repository.TransmissionFileRepository;
import com.galsendevs.fichetransmissionservice.services.PaymentOrderService;
import com.galsendevs.fichetransmissionservice.services.TransmissionFileService;
import com.galsendevs.fichetransmissionservice.services.parametrage.ParametreGeneralService;
import jakarta.validation.Valid;
import org.codehaus.jettison.json.JSONException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;



@RestController
@RequestMapping("/transmission-file")
@RequiredArgsConstructor
public class TransmissionFileController {

    private static final Logger log = LoggerFactory.getLogger(TransmissionFileController.class);
    private final TransmissionFileService transmissionService;
    private final TransmissionFileService transmissionFileService;
    private final ParametreGeneralService parametreGeneralService;
    private final SibClient sibClient;
    private final PaymentOrderService paymentOrderService;
    private final TransmissionFileRepository transmissionFileRepository;

    /**
     * Création d'une fichie de transmission
     * @param loanRequestDTO
     * @return
     */
    @PostMapping("/create")
    public GenericResponseDTO createTransmissionFiles(@Valid @RequestBody LoanRequestDTO loanRequestDTO) {
        log.info("POST: {}", loanRequestDTO);
        try {
            TransmissionFile transmissionFile = transmissionService.createTransmissionFiles(loanRequestDTO);

            log.info("Transmission file créée avec succès - id : {}", transmissionFile.getId());

            GenericResponseDTO genericResponseDTO = new GenericResponseDTO();
            genericResponseDTO.setEntityId(transmissionFile.getId());
            genericResponseDTO.setMessage("Transmission file created successfully");

            return genericResponseDTO;
        }
        catch (Exception e) {
            log.error("Erreur lors de la création de la transmission file - payload : {}", loanRequestDTO, e);
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @GetMapping("/validate/{id}")
    public GenericResponseDTO validateTransmissionFiles(@PathVariable String id){

        TransmissionFile transmissionFile = transmissionFileService.validateTransmissionFile(id);

        GenericResponseDTO genericResponseDTO = new GenericResponseDTO();
        genericResponseDTO.setEntityId(transmissionFile.getId());
        genericResponseDTO.setMessage("Transmission file validate successfully");

        return genericResponseDTO;
    }

    @PutMapping("/committee-validate/{id}")
    public GenericResponseDTO validateTransmissionFiles(@PathVariable String id, @RequestBody @Valid ValidationCommitteeDTO validationCommitteeDTO){

        TransmissionFile transmissionFile = transmissionFileService.validationCommittee(id, validationCommitteeDTO);

        GenericResponseDTO genericResponseDTO = new GenericResponseDTO();
        genericResponseDTO.setEntityId(transmissionFile.getId());
        genericResponseDTO.setMessage("Transmission file committe validate successfully");

        return genericResponseDTO;
    }

    /**
     * API appeler par le partenaire
     * @param ovRequestDto
     * @return
     */
    @PostMapping("/payment-order")
    public GenericResponseDTO rapportOrdreDeVirement(@Valid @RequestBody OvRequestDto ovRequestDto){

        String id = paymentOrderService.saveOrdreVirement(ovRequestDto);

        GenericResponseDTO genericResponseDTO = new GenericResponseDTO();
        genericResponseDTO.setEntityId(id);
        genericResponseDTO.setMessage("Ov saved successfully");

        return genericResponseDTO;
    }


    @GetMapping("/files")
    public ResponseEntity<PageResponseDto<TransmissionFile>> searchTransmissionFiles(

            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,

            // 🔍 Recherche globale
            @RequestParam(required = false) String query,

            // 🎯 Multi-critères
            @RequestParam(required = false) String customerCode,
            @RequestParam(required = false) String customerName,
            @RequestParam(required = false) String partnerCode,
            @RequestParam(required = false) FileStatus status,
            @RequestParam(required = false) String loanTypeCode,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount,
            @RequestParam(required = false) LocalDate startCommitteeDate,
            @RequestParam(required = false) LocalDate endCommitteeDate
    ) {

        return ResponseEntity.ok(
                transmissionService.search(
                        page, size, query,
                        customerCode, customerName, partnerCode,
                        status, loanTypeCode,
                        minAmount, maxAmount,
                        startCommitteeDate, endCommitteeDate
                )
        );
    }


    @GetMapping("/payment-orders")
    public Page<PaymentOrderSearchDto> searchPaymentOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,

            // 🔍 recherche globale
            @RequestParam(required = false) String query,

            // 🎯 recherche multicritère
            @RequestParam(required = false) String numero,
            @RequestParam(required = false) String accountNumber,
            @RequestParam(required = false) String partnerCode,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate
    ) {
        return paymentOrderService.search(page, size, query, numero, accountNumber,
                partnerCode, minAmount, maxAmount, startDate, endDate);
    }

    @GetMapping("/payment-order/{id}")
    public ResponseEntity<PaymentOrderDetailDto> getById(@PathVariable String id) {
        return ResponseEntity.ok(paymentOrderService.getById(id));
    }

    @GetMapping("/by-transmission/{transmissionFileId}")
    public ResponseEntity<List<PoBeneficiarie>> getByTransmissionFile(
            @PathVariable String transmissionFileId
    ) {
        List<PoBeneficiarie> beneficiaries = paymentOrderService.getPoBeneficiarieByTransmissionFile(transmissionFileId);
        return ResponseEntity.ok(beneficiaries);
    }

    /**
     * API appeler par le partenaire
     * @param reference
     * @return
     */
    @PostMapping("/amortization-schedule")
    public AmortizationRequestDTO rapportTableauAmortissement(@RequestParam String reference){
        AmortizationRequestDTO amortizationRequestDTO = new AmortizationRequestDTO();
        return amortizationRequestDTO;
    }

    @PostMapping("/restructuration")
    public AmortizationRequestDTO restructuration(@RequestBody RestructurationDTO restructurationDTO){
        AmortizationRequestDTO amortizationRequestDTO = new AmortizationRequestDTO();
        return amortizationRequestDTO;
    }


    @PostMapping("/annulation")
    public GenericResponseDTO annulation(@RequestBody AnnulationDTO annulationDTO) {

        GenericResponseDTO genericResponseDTO = new GenericResponseDTO();
        genericResponseDTO.setEntityId(annulationDTO.getReference_der());
        genericResponseDTO.setMessage("Annulation effectué avec succès");

        return genericResponseDTO;
    }

    @PostMapping("/ajournnement")
    public GenericResponseDTO ajournement(@RequestBody AjournementDTO ajournementDTO){

        GenericResponseDTO genericResponseDTO = new GenericResponseDTO();
        genericResponseDTO.setEntityId(ajournementDTO.getReference_der());
        genericResponseDTO.setMessage("Ajournement effectué avec succès");

        return genericResponseDTO;
    }


    @GetMapping("/treatement/{fileTransmissionId}")
    public GenericResponseDTO fileTreatement(@PathVariable String fileTransmissionId) throws ApiException, JSONException {

        TransmissionFile transmissionFile = transmissionService.treatementStep(fileTransmissionId);

        GenericResponseDTO genericResponseDTO = new GenericResponseDTO();
        genericResponseDTO.setEntityId(transmissionFile.getId());
        genericResponseDTO.setMessage("File treatement is sucessful");

        return genericResponseDTO;
    }

    /**
     * Validation banque ou validation client ou validation finale
     * @param fundsValidationDTO
     * @return
     */
    @PostMapping("/funds-validation")
    public GenericResponseDTO validation(@RequestBody FundsValidationDTO fundsValidationDTO){

        TransmissionFile transmissionFile = transmissionService.validateStep(fundsValidationDTO);

        GenericResponseDTO genericResponseDTO = new GenericResponseDTO();
        genericResponseDTO.setEntityId(transmissionFile.getId());
        genericResponseDTO.setMessage("File "+fundsValidationDTO.getFundsValidationType().name()+" is sucessful");

        return genericResponseDTO;
    }

    @PostMapping("/loan-funds-release")
    public ResponseEntity<CreateFundReservationResultDTO> createFundsRelease(
            @Valid @RequestBody RepportMADDTO dto) {

        CreateFundReservationResultDTO result = sibClient.createFundsRelease(mapToCreateFundReservation(dto));
        return ResponseEntity.ok(result);
    }

    private CreateFundReservationResultDTO mapToCreateFundReservation(RepportMADDTO dto) {
        CreateFundReservationResultDTO result = new CreateFundReservationResultDTO();

        result.setOperationCode(dto.getReferenceDer());

        result.setEvent(dto.getStartDate());

        result.setAvailableBalanceAmount(
                dto.getAmountDisbursed() != null ? dto.getAmountDisbursed().toString() : null
        );

        if (dto.getAmortizations() != null && !dto.getAmortizations().isEmpty()) {
            RepportMADDTO.AmortizationDTO firstEcheance = dto.getAmortizations().get(0);

            result.setState(firstEcheance.getStatutEcheance());

            result.setMessage(
                    firstEcheance.getMontantEcheance() != null
                            ? firstEcheance.getMontantEcheance().toString()
                            : null
            );
        }

        return result;
    }

    @GetMapping("/{customerCode}/detail")
    public ResponseEntity<CustomerDetailDTO> getCustomerDetail(
            @PathVariable String customerCode) {

        log.info("GET /customers/{}/detail", customerCode);
        CustomerDetailDTO detail = sibClient.getCustomerDetail(customerCode);
        return ResponseEntity.ok(detail);
    }

    @GetMapping("/{customerCode}/customerLeaders")
    public ResponseEntity<CustomerLeadersResultDTO> getCustomerLeaders(
            @PathVariable String customerCode) {

        log.info("GET /customer/{}/customerLeaders", customerCode);
        CustomerLeadersResultDTO detail = sibClient.getCustomerLeaders(customerCode);
        return ResponseEntity.ok(detail);
    }

    @GetMapping("/customer/leader-thirdParty/{leaderCode}")
    public ResponseEntity<ThirdPartyDetailResultDTO> getCustomerLeaderThirdPartyDetail(
            @PathVariable String leaderCode) {

        log.info("GET /customer/leader-thirdParty/{}", leaderCode);
        ThirdPartyDetailResultDTO detail = sibClient.getCustomerLeaderThirdPartyDetail(leaderCode);
        return ResponseEntity.ok(detail);
    }

    @GetMapping("/customer/account-list/{customerCode}")
    public ResponseEntity<AccountListResultDTO> getCustomerAccountList(@PathVariable String customerCode) {
        log.info("GET /customers/account-list/{}", customerCode);
        return sibClient.getAccountsListByCustomerNumber(customerCode);
    }

    @GetMapping("/account/detail")
    public ResponseEntity<AccountDto> getCustomerAccountList(@RequestBody AccountDetailRequestDTO request) {
        log.info("GET /account/detail");
        return sibClient.getAccountDetail(request);
    }

    @GetMapping("/agencies/list")
    public ResponseEntity<List<AgenceDTO>> getAgenciesList() {
        return sibClient.getAgenciesList();
    }

    @GetMapping("/send/partener")
    public ResponseEntity<GenericResponseDTO> transmissionFile(@RequestParam String reference) {

        TransmissionFile transmissionFile = transmissionFileService.sendTransmissionfile(reference);

        GenericResponseDTO genericResponseDTO = new GenericResponseDTO();
        genericResponseDTO.setEntityId(transmissionFile.getId());
        transmissionFile.setSentToPartner(true);
        if(transmissionFile.isSentToPartner()) {
            genericResponseDTO.setMessage("Fiche transmission envoyée au partenaire avec succès");
        }
        else {
            genericResponseDTO.setMessage("La fiche de transmission est en fil d'attente pour envoi au partenaire");
        }

        return ResponseEntity.ok(genericResponseDTO);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getTransmissionFileById(@PathVariable String id) {
        TransmissionFile transmissionFile = transmissionFileService.getTransmissionFileById(id);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "SUCCESS");
        response.put("data", transmissionFile);

        return ResponseEntity.ok(response);
    }


}

