package com.galsendevs.fichetransmissionservice.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.galsendevs.fichetransmissionservice.client.CustomerDetailMapper;
import com.galsendevs.fichetransmissionservice.client.PartnerClient;
import com.galsendevs.fichetransmissionservice.client.SibClient;
import com.galsendevs.fichetransmissionservice.config.SecurityUtils;
import com.galsendevs.fichetransmissionservice.dto.*;
import com.galsendevs.fichetransmissionservice.dto.parametrage.workflow.WorkflowInstance;
import com.galsendevs.fichetransmissionservice.dto.parametrage.workflow.mapping.WorkflowDefinitionDto;
import com.galsendevs.fichetransmissionservice.dto.partner.*;
import com.galsendevs.fichetransmissionservice.dto.transmissionFile.*;
import com.galsendevs.fichetransmissionservice.entite.Document;
import com.galsendevs.fichetransmissionservice.entite.loan.Disbursement;
import com.galsendevs.fichetransmissionservice.entite.loan.TransmissionFile;
import com.galsendevs.fichetransmissionservice.entite.parametrage.*;
import com.galsendevs.fichetransmissionservice.entite.parametrage.general.Codification;
import com.galsendevs.fichetransmissionservice.entite.parametrage.workflow.WorkflowInstanceEntity;
import com.galsendevs.fichetransmissionservice.enums.*;
import com.galsendevs.fichetransmissionservice.exception.ApiException;
import com.galsendevs.fichetransmissionservice.repository.DisbursementRepository;
import com.galsendevs.fichetransmissionservice.repository.DocumentRepository;
import com.galsendevs.fichetransmissionservice.repository.TransmissionFileRepository;
import com.galsendevs.fichetransmissionservice.repository.TransmissionFileSpecification;
import com.galsendevs.fichetransmissionservice.repository.parametrage.*;
import com.galsendevs.fichetransmissionservice.repository.parametrage.workflow.WorkflowDefinitionRepository;
import com.galsendevs.fichetransmissionservice.repository.parametrage.workflow.WorkflowInstanceRepository;
import com.galsendevs.fichetransmissionservice.services.parametrage.ParametreGeneralService;
import com.galsendevs.fichetransmissionservice.services.parametrage.Workflow.WorkflowDefinitionService;
import com.galsendevs.fichetransmissionservice.services.parametrage.Workflow.WorkflowEngine;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.codehaus.jettison.json.JSONException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;


@Slf4j
@Service
@RequiredArgsConstructor
public class TransversesService {
    private final TransmissionFileRepository transmissionFileRepository;
    private final PartnerClient partnerClient;
    private final SibClient sibClient;
    private final CreditTypeDocumentRepository creditTypeDocumentRepository;
    private final DocumentRepository documentRepository;
    private final ObjectMapper objectMapper;
    private final CodificationRepository codificationRepository;
    private final ParametreGeneralService parametreGeneralService;
    private final LoanProcessService loanProcessService;

    @Value("${openkm.base-url}")
    private String openkmBaseUrl;

    @Value("${openkm.download-uri}")
    private String downloadUri;

    @Value("${loan.app-id}")
    private String appId;

    public  TransmissionFile validateTransmissionFile(String transmissionFileId) throws ApiException {
        TransmissionFile transmissionFile = transmissionFileRepository.findById(transmissionFileId).orElse(null);
        if(transmissionFile == null){
            throw new ApiException(HttpStatus.NOT_FOUND, "Transmission file not found");
        }

        if(transmissionFile.getStatus() != FileStatus.CREATE){
            throw new ApiException(HttpStatus.BAD_REQUEST, "The transmission file status '"+transmissionFile.getStatus()+"' does not allow it to be validated.");
        }

        //Vérifier si les fichiers obligatoires sont fournis
        List<CreditTypeDocument> creditTypeDocumentList = creditTypeDocumentRepository.findAllByCreditTypeAndRequired(transmissionFile.getLoanType(), true);
        creditTypeDocumentList.forEach(creditTypeDocument -> {
            List<Document> document = documentRepository.findAllByDocumentTypeAndEntityId(creditTypeDocument.getDocumentType(), transmissionFileId);
            if(document.isEmpty()){
                throw new ApiException(HttpStatus.NOT_FOUND, "Document "+creditTypeDocument.getDocumentType().getLibelle()+"is required");
            }
        });

        transmissionFile.setStatus(FileStatus.VALIDATE);
        transmissionFile.setDateValidation(LocalDateTime.now());
        //transmissionFile.setValidatedByUser(SecurityUtils.getCurrentUsername());
        transmissionFileRepository.save(transmissionFile);

        return transmissionFile;
    }

    public TransmissionFile validationCommittee(String id, ValidationCommitteeDTO validationCommitteeDTO) throws ApiException {
        TransmissionFile transmissionFile = transmissionFileRepository.findById(id).orElse(null);
        if(transmissionFile == null){
            throw new ApiException(HttpStatus.NOT_FOUND, "Transmission file not found");
        }

        if(transmissionFile.getStatus() != FileStatus.VALIDATE){
            throw new ApiException(HttpStatus.BAD_REQUEST, "The transmission file status '"+transmissionFile.getStatus()+"' does not allow it to be validated.");
        }

        transmissionFile.setCommitteeReference(validationCommitteeDTO.getCommitteeReference());
        transmissionFile.setCommitteeDate(validationCommitteeDTO.getCommitteeDate());
        transmissionFile.setAmountAwarded(validationCommitteeDTO.getAmountAwarded());
        transmissionFile.setInterestRateYear(validationCommitteeDTO.getInterestRateYear());
        transmissionFile.setDeadlineMode(validationCommitteeDTO.getDeadlineMode());
        transmissionFile.setDeferredInMonths(validationCommitteeDTO.getDeferredInMonths());
        transmissionFile.setDurationInMonths(validationCommitteeDTO.getDurationInMonths());
        transmissionFile.setQuotePart(validationCommitteeDTO.getQuotePart());
        transmissionFile.setTermType(validationCommitteeDTO.getTermType());
        transmissionFile.setGraceTotal(validationCommitteeDTO.getGraceTotal());

        transmissionFile.setStatus(FileStatus.COMMITTEE_VALIDATE);
        transmissionFile.setDateValidationCommittee(LocalDateTime.now());
        transmissionFile.setCommetteValidatedByUser(SecurityUtils.getCurrentUsername());
        transmissionFileRepository.save(transmissionFile);

        // ✅ Appel API sib-service pour complément d'info et l'envoie de la fiche transmission au partenaire
        transmissionFile = sendTransmissionFile(transmissionFile, false);

        return transmissionFile;
    }

    @Transactional(
            noRollbackFor = {
                    FeignException.Conflict.class,
                    Exception.class
            }
    )
    public TransmissionFile sendTransmissionFile(TransmissionFile transmissionFile, boolean isBatch) {
        //Vérifier si l'envoi des fiche de transmission est activé
        Boolean isActif = parametreGeneralService.getValue(ParamGen.ENVOI_DES_FICHES_TRANSMISSION.getCode(), true, Boolean.class);
        if(isBatch && !isActif) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "L'envoi des fiche transmission au partenaire n'est pas activé");
        }

        try {
            log.info("HHHHH ------------> 1");
            TransmissionFeignClientFileDto dto = new TransmissionFeignClientFileDto();
            dto.setIdempotencyKey(transmissionFile.getIdempotencyKey());
            dto.setPartnerCode(transmissionFile.getPartner().getCode());
            log.info("HHHHH ------------> 2");
            TransmissionFileItemDto itemDto = buildItemDtoFromTransmissionFile(transmissionFile);
            log.info("HHHHH ------------> 3");
            CustomerDetailDTO amplitudeResponse = sibClient.getCustomerDetail(transmissionFile.getCustomerCode());
            if(amplitudeResponse == null){
                throw new ApiException(HttpStatus.BAD_REQUEST, "Erreur lors la récupération des détails du client "+transmissionFile.getCustomerCode()+" depuis le SIB");
            }
            if(amplitudeResponse.getStatusCode().equals("-1")){
                throw new ApiException(HttpStatus.BAD_REQUEST, "Erreur lors la récupération des détails du client depuis le SIB");
            }

            //Si le client est une personne morale récupérer les détail du représentant
            ThirdPartyDetailResultDTO thirdPartyDetailResultDTO = null;
            if(amplitudeResponse.getCustomerCode().equals("2") || amplitudeResponse.getCustomerCode().equals("3")){
                thirdPartyDetailResultDTO = sibClient.getCustomerLeaderThirdPartyDetail(transmissionFile.getLeaderCode());
                log.info("HHHHH ------------> 4.0: " + thirdPartyDetailResultDTO.toString());
            }

            log.info("HHHHH ------------> 4");
            CustomerDetailMapper.mapAmplitudeToItemDto(amplitudeResponse, thirdPartyDetailResultDTO, itemDto);
            List<TransmissionFileItemDto> transmissionFileItemDtoList = new ArrayList<>();
            transmissionFileItemDtoList.add(itemDto);
            dto.setTransmissionFiles(transmissionFileItemDtoList);

            log.info("HHHHHH ------------> Transmission file sended to Patener: {}", objectMapper.writeValueAsString(dto));
            //ResponseEntity<Void> response = partnerClient.createTransmissionFile(dto);
            //log.error("Reponse send transmission file, statusCode: "+response.getStatusCode()+", reponseBody: "+response.getBody().toString());

            transmissionFile.setSentToPartner(true);
            transmissionFile.setSentDate(LocalDateTime.now());
            transmissionFileRepository.saveAndFlush(transmissionFile);
        }
        catch (FeignException.Conflict ex){
            log.warn("Fiche déjà transmise, status: {}, content: {}", ex.status(), ex.contentUTF8());
            transmissionFile.setSentToPartner(true);
            transmissionFile.setSentDate(LocalDateTime.now());
            transmissionFileRepository.saveAndFlush(transmissionFile);
        }
        catch (Exception e) {
            transmissionFile.setSentToPartner(false);
            transmissionFile.setSentAuto(true);
            transmissionFileRepository.saveAndFlush(transmissionFile);
            log.error("Échec envoi vers partenaire", e);
        }

        return transmissionFile;
    }

    private TransmissionFileItemDto buildItemDtoFromTransmissionFile(TransmissionFile tf) {
        TransmissionFileItemDto item = new TransmissionFileItemDto();

        item.setReferenceDer(tf.getPartenerReference());
        item.setRecipientId(tf.getCustomerCode());
        item.setCountry(tf.getCustomerCode());

        Codification codification = codificationRepository.findByEntityAndCodeSib(ParamEntity.TYPE_CREDIT, tf.getLoanType().getCode());
        if(codification == null) {
            log.warn("Credit Type codification not found");
            item.setLoanType(tf.getLoanType().getCode());
        }
        else {
            item.setLoanType(codification.getCodePartener());
        }

        item.setRateInsurancePremium(tf.getRateInsurancePremium());
        item.setProjectTitle(tf.getProjectTitle());


        codification = codificationRepository.findByEntityAndCodeSib(ParamEntity.SECTEUR, tf.getActivityCode());
        if(codification == null) {
            log.warn("ActivityCode codification not found");
            item.setCodeSector(tf.getActivityCode());
        }
        else {
            item.setCodeSector(codification.getCodePartener());
        }

        codification = codificationRepository.findByEntityAndCodeSib(ParamEntity.ACTIVITY, tf.getSubActivityCode());
        if(codification == null) {
            log.warn("SubActivityCode codification not found");
            item.setCodeActivity(tf.getSubActivityCode());
        }
        else {
            item.setCodeActivity(codification.getCodePartener());
        }

        if(!StringUtils.isEmpty(tf.getCountryCode())){
            codification = codificationRepository.findByEntityAndCodeSib(ParamEntity.PAYS, tf.getCountryCode());
            if(codification == null) {
                log.warn("CountryCode codification not found");
                item.setCountry(tf.getCountryCode());
            }
            else {
                item.setCountry(codification.getCodePartener());
            }
        }

        if(!StringUtils.isEmpty(tf.getRegionCode())) {
            codification = codificationRepository.findByEntityAndCodeSib(ParamEntity.REGION, tf.getRegionCode());
            if (codification == null) {
                log.warn("CountryCode codification not found");
                item.setRegion(tf.getRegionCode());
            } else {
                item.setRegion(codification.getCodePartener());
            }
        }

        if(!StringUtils.isEmpty(tf.getDepartmentCode())) {
            codification = codificationRepository.findByEntityAndCodeSib(ParamEntity.DEPARTEMENT, tf.getDepartmentCode());
            if (codification == null) {
                log.warn("CountryCode codification not found");
                item.setDepartment(tf.getDepartmentCode());
            } else {
                item.setDepartment(codification.getCodePartener());
            }
        }

        if(!StringUtils.isEmpty(tf.getTownCode())){
            codification = codificationRepository.findByEntityAndCodeSib(ParamEntity.VILLE, tf.getTownCode());
            if(codification == null) {
                log.warn("CountryCode codification not found");
                item.setTown(tf.getTownCode());
            }
            else {
                item.setTown(codification.getCodePartener());
            }
        }

        item.setFinancialProduct(tf.getFinancialProduct());
        item.setProjectDesignation(tf.getProjectDesignation());
        item.setPortfolioManager(tf.getPortfolioManagerName());

        item.setStatus(SendStatus.NEW);
        item.setCommitteeDate(tf.getCommitteeDate());
        item.setCommitteeReference(tf.getCommitteeReference());
        item.setAmountAwarded(tf.getAmountAwarded());
        item.setAmountContributed(tf.getAmountContributed());
        item.setAmountRequested(tf.getAmountRequested());
        item.setConditionsPrecedent(tf.getConditionsPecedent());

        //Récupérer les fichiers
        List<FileAttachmentDto> files = new ArrayList<>();
        List<Document> documents = documentRepository.findAllByEntityId(tf.getId());
        if (!documents.isEmpty()) {
            documents.forEach(document -> {
                FileAttachmentDto file = new FileAttachmentDto();
                file.setTypeFile(document.getDocumentType().getCode());
                file.setUrl(openkmBaseUrl+downloadUri+"?uuid="+document.getOpenkmUuid());
                file.setShowId(document.getId());
                files.add(file);
            });
        }

        LoanTermDto loanTerm = new LoanTermDto();
        loanTerm.setGraceTotal(tf.getGraceTotal());
        loanTerm.setInterestRateYear(tf.getInterestRateYear());
        loanTerm.setDeferredInMonths(tf.getDeferredInMonths());
        loanTerm.setDurationInMonths(tf.getDurationInMonths());
        loanTerm.setDeadlineMode(tf.getDeadlineMode());
        loanTerm.setSourceOfFunding(tf.getSourceOfFunding());
        loanTerm.setGuarantee(tf.getGuarantee());
        loanTerm.setLessorAcronym(tf.getLessorAcronym());
        loanTerm.setLessorName(tf.getLessorName());
        loanTerm.setQuotePart(tf.getQuotePart());
        loanTerm.setTermPriority(tf.getTermPriority());
        loanTerm.setTermType(tf.getTermType());

        codification = codificationRepository.findByEntityAndCodeSib(ParamEntity.FINANCING_TYPE, tf.getLoanType().getCode());
        if(codification == null) {
            log.warn("Credit Type codification not found");
            loanTerm.setFinancingType(tf.getLoanType().getCode());
        }
        else {
            loanTerm.setFinancingType(codification.getCodePartener());
        }

        if (tf.getDisbursements() != null) {
            List<DisbursementPartenerDto> disbursementDtos = tf.getDisbursements().stream()
                    .map(d -> DisbursementPartenerDto.builder()
                            .description(d.getDescription())
                            .disbursementAmount(d.getDisbursementAmount())
                            .disbursementPart(d.getDisbursementPart())
                            .disbursementDestination(DisbursementDestination.valueOf(d.getDisbursementDestination()))
                            .account(d.getAccount())
                            .build())
                    .toList();
            loanTerm.setDisbursement(disbursementDtos);
        }

        item.setLoanTerms(List.of(loanTerm));
        return item;
    }


    public TransmissionFile treatementStep(String fileTransmissionId) throws ApiException, JSONException {
        Optional<TransmissionFile> transmissionFileOptional = transmissionFileRepository.findById(fileTransmissionId);
        if(transmissionFileOptional.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Transmission file not found");
        }

        TransmissionFile transmissionFile = transmissionFileOptional.get();

        //1- Vérification et reservation de fonds pour les deposit (Si indProvision = true ou indProvision = null on fait rien)
        transmissionFile = loanProcessService.checkDeposit(transmissionFile);
        if(transmissionFile.getIndProvision() == false && transmissionFile.getIndWarranty() == false) {
            return transmissionFile;
        }

        //2- Création du dossier de crédit à l'état SAISI (indCreatedLoan = true)
        transmissionFile = loanProcessService.createLoan(transmissionFile);
        if(!transmissionFile.getIndCreatedLoan()){
            return transmissionFile;
        }

        //3- TODO Récupération des informations du dossier de crédit (indGetLoanDetail = true) ==> juger pas nécessaire pour le moment

        //4 Création et mise en place des déposits et des garantie (indDeposit = true et indWarranty = true)
        transmissionFile = loanProcessService.createDeposits(transmissionFile);
        if(!transmissionFile.getIndDeposit() == false){
            return transmissionFile;
        }

        //Mise en place des assurances (indInsurance = true)
        transmissionFile = loanProcessService.createInssurance(transmissionFile);
        if(transmissionFile.getIndInsurance() == false){
            return transmissionFile;
        }

        transmissionFile.setStatus(FileStatus.PROCESSED);
        transmissionFile = transmissionFileRepository.save(transmissionFile);

        return transmissionFile;
    }

    public TransmissionFile validateStep(FundsValidationDTO fundsValidationDTO){
        Optional<TransmissionFile> transmissionFileOptional = transmissionFileRepository.findById(fundsValidationDTO.getFileTransmissionId());
        if(transmissionFileOptional.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Transmission file not found");
        }

        TransmissionFile transmissionFile = transmissionFileOptional.get();
        if(!transmissionFile.getIndCreatedLoan()){
            throw new ApiException(HttpStatus.BAD_REQUEST, "Ce dossier n'a pas de crédit crée.");
        }

        if (fundsValidationDTO.getFundsValidationType() == FundsValidationType.BANK_VALIDATION
                || fundsValidationDTO.getFundsValidationType() == FundsValidationType.CUSTOMER_VALIDATION){
            CreateIntermediateValidationStepRequestDTO dto = new CreateIntermediateValidationStepRequestDTO();
            dto.setBranchCode(transmissionFile.getBranchCode());
            dto.setFileNumber(transmissionFile.getFileNumber());
            dto.setOrderNumber(null);
            dto.setAmendmentNumber(Integer.parseInt(transmissionFile.getAmendmentNumber()));
            dto.setValidationType(fundsValidationDTO.getFundsValidationType().name());
            ResponseEntity<CreateIntermediateValidationStepResultDTO> validationResponse = sibClient.createIntermediateValidationStep(dto);
            if(validationResponse.getStatusCode() == HttpStatus.BAD_REQUEST) {
                log.error("Validation step failed: {}", validationResponse.getBody());
                throw new ApiException(HttpStatus.BAD_REQUEST, Objects.requireNonNull(validationResponse.getBody()).getMessage());
            }
            else if(validationResponse.getStatusCode() != HttpStatus.OK) {
                log.error("Validation step failed: {}", validationResponse.getBody());
                throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, Objects.requireNonNull(validationResponse.getBody()).getMessage());
            }

            if(Integer.parseInt(validationResponse.getBody().getStatusCode()) < 0){
                log.error("Validation step failed: {}", validationResponse.getBody());
                throw new ApiException(HttpStatus.BAD_REQUEST, Objects.requireNonNull(validationResponse.getBody()).getMessage());
            }

            if(fundsValidationDTO.getFundsValidationType() == FundsValidationType.BANK_VALIDATION){
                transmissionFile.setIndBankValidation(true);
            } else if(fundsValidationDTO.getFundsValidationType() == FundsValidationType.CUSTOMER_VALIDATION){
                transmissionFile.setIndClientValidation(true);
            }
        }
        else if (fundsValidationDTO.getFundsValidationType().equals(FundsValidationType.TFINAL_VALIDATION)){
            CreateFinalValidationStepRequestDTO dto = new CreateFinalValidationStepRequestDTO();
            dto.setBranchCode(transmissionFile.getBranchCode());
            dto.setFileNumber(transmissionFile.getFileNumber());
            dto.setOrderNumber(transmissionFile.getOrderNumber());
            dto.setAmendmentNumber(Integer.valueOf(transmissionFile.getAmendmentNumber()));
            dto.setCustomerStoppageOverride(transmissionFile.getLoanType().getCustomerStoppageOverride());
            dto.setChargeRepaymentMethodAtImplementation(transmissionFile.getLoanType().getChargeRepaymentMethodAtImplementation());
            ResponseEntity<CreateFinalValidationStepResultDTO> validationResponse = sibClient.createFinalValidationStep(dto);
            if(validationResponse.getStatusCode() == HttpStatus.BAD_REQUEST) {
                log.error("Validation step failed: {}", validationResponse.getBody());
                throw new ApiException(HttpStatus.BAD_REQUEST, Objects.requireNonNull(validationResponse.getBody()).getMessage());
            }
            else if(validationResponse.getStatusCode() != HttpStatus.OK) {
                log.error("Validation step failed: {}", validationResponse.getBody());
                throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, Objects.requireNonNull(validationResponse.getBody()).getMessage());
            }

            if(Integer.parseInt(validationResponse.getBody().getStatusCode()) < 0){
                log.error("Validation step failed: {}", validationResponse.getBody());
                throw new ApiException(HttpStatus.BAD_REQUEST, Objects.requireNonNull(validationResponse.getBody()).getMessage());
            }

            transmissionFile.setIndFinalValidation(true);
        }
        else{
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid funds validation type");
        }


        transmissionFile = transmissionFileRepository.save(transmissionFile);

        return transmissionFile;
    }
}

