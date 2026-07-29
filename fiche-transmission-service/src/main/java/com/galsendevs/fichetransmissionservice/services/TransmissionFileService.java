package com.galsendevs.fichetransmissionservice.services;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.galsendevs.fichetransmissionservice.client.CustomerDetailMapper;
import com.galsendevs.fichetransmissionservice.client.PartnerClient;
import com.galsendevs.fichetransmissionservice.client.SibClient;
import com.galsendevs.fichetransmissionservice.config.SecurityUtils;
import com.galsendevs.fichetransmissionservice.dto.CustomerDetailDTO;
import com.galsendevs.fichetransmissionservice.dto.parametrage.workflow.WorkflowInstance;
import com.galsendevs.fichetransmissionservice.dto.parametrage.workflow.mapping.WorkflowDefinitionDto;
import com.galsendevs.fichetransmissionservice.dto.partner.*;
import com.galsendevs.fichetransmissionservice.dto.transmissionFile.*;
import com.galsendevs.fichetransmissionservice.entite.Document;
import com.galsendevs.fichetransmissionservice.entite.loan.*;
import com.galsendevs.fichetransmissionservice.entite.parametrage.*;
import com.galsendevs.fichetransmissionservice.entite.parametrage.general.Codification;
import com.galsendevs.fichetransmissionservice.entite.parametrage.workflow.WorkflowInstanceEntity;
import com.galsendevs.fichetransmissionservice.enums.*;
import com.galsendevs.fichetransmissionservice.exception.ApiException;
import com.galsendevs.fichetransmissionservice.repository.*;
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
import java.util.Optional;


@Slf4j
@Service
@RequiredArgsConstructor
public class TransmissionFileService {
    private final TransmissionFileRepository transmissionFileRepository;
    private final PartnerRepository partnerRepository;
    private final CreditTypeRepository creditTypeRepository;
    private final DisbursementRepository disbursementRepository;
    private final PartnerClient partnerClient;
    private final SibClient sibClient;
    private final CreditTypeDocumentRepository creditTypeDocumentRepository;
    private final DocumentRepository documentRepository;
    private final ObjectMapper objectMapper;
    private final CodificationRepository codificationRepository;
    private final WorkflowDefinitionRepository workflowDefinitionRepository;
    private final WorkflowInstanceRepository workflowInstanceRepository;
    private final ParametreGeneralService parametreGeneralService;
    private final LoanTypeDepositRepository loanTypeDepositRepository;
    private final LoanTypeInsuranceRepository loanTypeInsuranceRepository;
    private final TransversesService transversesService;

    @Value("${openkm.base-url}")
    private String openkmBaseUrl;

    @Value("${openkm.download-uri}")
    private String downloadUri;

    @Value("${loan.app-id}")
    private String appId;

    private final WorkflowDefinitionService workflowDefinitionService;
    private final WorkflowEngine workflowEngine;


    @Transactional
    public TransmissionFile createTransmissionFiles(LoanRequestDTO loanRequestDTO) {

        Partner partner = partnerRepository.findById(loanRequestDTO.getPartner())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Partner not found", "400"));

        CreditType creditType = creditTypeRepository.findById(loanRequestDTO.getLoanType())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Loan type not found", "400"));


        TransmissionFile transmissionFile = new TransmissionFile();
        transmissionFile.setPartner(partner);
        transmissionFile.setPartenerReference(generateReferencePartner(loanRequestDTO.getCustomerCode())); //à générer
        transmissionFile.setIdempotencyKey(loanRequestDTO.getIdempotencyKey());

        transmissionFile.setCustomerCode(loanRequestDTO.getCustomerCode());
        transmissionFile.setCustomerName(loanRequestDTO.getCustomerName());

        transmissionFile.setAccountNumber(loanRequestDTO.getAccountNumber());
        transmissionFile.setAccountBranch(loanRequestDTO.getAccountBranch());
        transmissionFile.setAccountCurrency(loanRequestDTO.getAccountCurrency());

        transmissionFile.setLeaderCode(loanRequestDTO.getLeaderCode());
        transmissionFile.setLeaderName(loanRequestDTO.getLeaderName());
        transmissionFile.setLeaderPosition(loanRequestDTO.getLeaderPosition());

        transmissionFile.setCountryCode(loanRequestDTO.getCountryCode());
        transmissionFile.setCountryName(loanRequestDTO.getCountryName());

        transmissionFile.setRegionCode(loanRequestDTO.getRegionCode());
        transmissionFile.setRegionName(loanRequestDTO.getRegionName());

        transmissionFile.setDepartmentCode(loanRequestDTO.getDepartmentCode());
        transmissionFile.setDepartmentName(loanRequestDTO.getDepartmentName());

        transmissionFile.setTownCode(loanRequestDTO.getTownCode());
        transmissionFile.setTownName(loanRequestDTO.getTownName());

        transmissionFile.setLoanType(creditType); //code type crédit
        transmissionFile.setRateInsurancePremium(loanRequestDTO.getRateInsurancePremium());
        transmissionFile.setProjectTitle(loanRequestDTO.getProjectTitle());
        transmissionFile.setActivityCode(loanRequestDTO.getActivityCode());
        transmissionFile.setActivityName(loanRequestDTO.getActivityName());
        transmissionFile.setSubActivityCode(loanRequestDTO.getSubActivityCode());
        transmissionFile.setSubActivityName(loanRequestDTO.getSubActivityName());
        transmissionFile.setFinancialProduct(loanRequestDTO.getFinancialProduct());
        transmissionFile.setProjectDesignation(loanRequestDTO.getProjectDesignation());
        transmissionFile.setPortfolioManagerNumber(loanRequestDTO.getPortfolioManagerNumber()); //Numéro gestion portefeuille
        transmissionFile.setPortfolioManagerName(loanRequestDTO.getPortfolioManagerName());
        transmissionFile.setGraceTotal(loanRequestDTO.getGraceTotal());
        transmissionFile.setInterestRateYear(loanRequestDTO.getInterestRateYear());
        transmissionFile.setDeferredInMonths(loanRequestDTO.getDeferredInMonths());
        transmissionFile.setDurationInMonths(loanRequestDTO.getDurationInMonths());
        transmissionFile.setDeadlineMode(loanRequestDTO.getDeadlineMode());
        transmissionFile.setSourceOfFunding(loanRequestDTO.getSourceOfFunding());
        transmissionFile.setGuarantee(loanRequestDTO.getGuarantee());
        transmissionFile.setLessorAcronym(loanRequestDTO.getLessorAcronym());
        transmissionFile.setLessorName(loanRequestDTO.getLessorName());
        transmissionFile.setQuotePart(loanRequestDTO.getQuotePart());
        transmissionFile.setTermPriority(loanRequestDTO.getTermPriority());
        transmissionFile.setTermType(loanRequestDTO.getTermType());

        transmissionFile.setAmountRequested(loanRequestDTO.getAmountRequested());

        transmissionFile.setDateCreation(LocalDateTime.now());
      // transmissionFile.setCreatedByUser(SecurityUtils.getCurrentUsername());

        List<LoanTypeDeposit> loanTypeDeposits = loanTypeDepositRepository.findAllByCreditType(creditType);
        if (!loanTypeDeposits.isEmpty()) {
            transmissionFile.setIndDeposit(false);
            transmissionFile.setIndWarranty(false);
            transmissionFile.setIndProvision(false);
        }

        List<LoanTypeInsurance> loanTypeInsuranceList = loanTypeInsuranceRepository.findAllByCreditType(creditType);
        if(!loanTypeInsuranceList.isEmpty()) {
            transmissionFile.setIndInsurance(false);
            transmissionFile.setIndProvision(false);
        }

        TransmissionFile finalTransmissionFile = transmissionFileRepository.save(transmissionFile);


        loanRequestDTO.getDisbursement().forEach(disbursement -> {
            Disbursement newDisbursement = new Disbursement();
            newDisbursement.setTransmissionFile(finalTransmissionFile);
            newDisbursement.setDescription(disbursement.getDescription());
            newDisbursement.setDisbursementAmount(disbursement.getDisbursementAmount());
            newDisbursement.setDisbursementPart(disbursement.getDisbursementPart());
            newDisbursement.setDisbursementDestination(disbursement.getDisbursementDestination()); //ENUM_DISBURSEMENT_DESTINATION",
            newDisbursement.setAccount(disbursement.getAccount());
            disbursementRepository.save(newDisbursement);
        });

        //Démarrer le workflow
        if(creditType.getWorkflowDefinition() != null){
            WorkflowDefinitionDto workflowDefinitionDto = workflowDefinitionService.loadRuntimeDefinition(appId, creditType.getWorkflowDefinition().getWorkflowCode(), creditType.getWorkflowDefinition().getVersion());
            WorkflowInstance workflowInstance = workflowEngine.start(workflowDefinitionDto, null);
            Optional<WorkflowInstanceEntity> workflowInstanceEntityOp = workflowInstanceRepository.findByInstanceId(workflowInstance.getInstanceId());
            if(workflowInstanceEntityOp.isPresent()){
                transmissionFile.setWorkflowInstance(workflowInstanceEntityOp.get());
            }
            else {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Workflow instance not found");
            }
        }

        return transmissionFile;
    }

    public  TransmissionFile validateTransmissionFile(String transmissionFileId) {
        return transversesService.validateTransmissionFile(transmissionFileId);
    }

    public TransmissionFile validationCommittee(String id, ValidationCommitteeDTO validationCommitteeDTO) {
        return transversesService.validationCommittee(id, validationCommitteeDTO);
    }

    @Transactional(
            noRollbackFor = {
                    FeignException.Conflict.class,
                    Exception.class
            }
    )
    public TransmissionFile sendTransmissionFile(TransmissionFile transmissionFile, boolean isBatch) {
        //Vérifier si l'envoi des fiche de transmission est activé

        return transversesService.sendTransmissionFile(transmissionFile, isBatch);
    }

    private String generateReferencePartner(String customerCode) {
        String partenerReference = transmissionFileRepository.maxReference(customerCode);
        if(partenerReference == null) {
            partenerReference = customerCode+"001";
        }
        else {
            int nb = Integer.parseInt(partenerReference.substring(customerCode.length()));
            nb++;
            partenerReference = customerCode+String.format("%03d", nb);
        }

        return partenerReference;
    }

    @Transactional(readOnly = true)
    public Page<TransmissionFile> getAllTransmissions(Pageable pageable) {
        return transmissionFileRepository.findAll(pageable);
    }

    @Transactional(
            noRollbackFor = {
                    FeignException.Conflict.class,
                    Exception.class
            }
    )
    public TransmissionFile sendTransmissionfile(String partnerReference){
        TransmissionFile transmissionFile = transmissionFileRepository.findByPartenerReference(partnerReference);
        if(transmissionFile == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Transmission file not found");
        }
        if(transmissionFile.getStatus() != FileStatus.COMMITTEE_VALIDATE){
            throw new ApiException(HttpStatus.BAD_REQUEST, "Transmission file status not valid to send");
        }

        transmissionFile = sendTransmissionFile(transmissionFile, false);

        return transmissionFile;
    }


    public TransmissionFile getTransmissionFileById(String id) {
        return transmissionFileRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Fiche de transmission introuvable avec l'id : " + id));
    }

    public PageResponseDto<TransmissionFile> search(
            int page,
            int size,
            String query,
            String customerCode,
            String customerName,
            String partnerCode,
            FileStatus status,
            String loanTypeCode,
            BigDecimal minAmount,
            BigDecimal maxAmount,
            LocalDate startCommitteeDate,
            LocalDate endCommitteeDate
    ) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "dateCreation"));

        Specification<TransmissionFile> spec = Specification
                .where(TransmissionFileSpecification.globalSearch(query))
                .and(TransmissionFileSpecification.hasCustomerCode(customerCode))
                .and(TransmissionFileSpecification.hasCustomerName(customerName))
                .and(TransmissionFileSpecification.hasPartnerCode(partnerCode))
                .and(TransmissionFileSpecification.hasLoanType(loanTypeCode))
                .and(TransmissionFileSpecification.hasStatus(status))
                .and(TransmissionFileSpecification.amountBetween(minAmount, maxAmount))
                .and(TransmissionFileSpecification.committeeDateBetween(startCommitteeDate, endCommitteeDate));

        Page<TransmissionFile> result = transmissionFileRepository.findAll(spec, pageable);

        return PageResponseDto.<TransmissionFile>builder()
                .content(result.getContent())
                .page(result.getNumber())
                .size(result.getSize())
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .build();
    }

    public TransmissionFile treatementStep(String fileTransmissionId) throws ApiException, JSONException {
      return transversesService.treatementStep(fileTransmissionId);
    }

    public TransmissionFile validateStep(FundsValidationDTO fundsValidationDTO){
        return transversesService.validateStep(fundsValidationDTO);
    }
}

