package com.galsendevs.fichetransmissionservice.services.parametrage;

import com.galsendevs.fichetransmissionservice.dto.parametrage.CreditTypeCreateRequest;
import com.galsendevs.fichetransmissionservice.dto.parametrage.CreditTypeResponse;
import com.galsendevs.fichetransmissionservice.dto.parametrage.CreditTypeUpdateRequest;
import com.galsendevs.fichetransmissionservice.entite.parametrage.CreditType;
import com.galsendevs.fichetransmissionservice.entite.parametrage.workflow.WorkflowDefinition;
import com.galsendevs.fichetransmissionservice.enums.ModeDeblocage;
import com.galsendevs.fichetransmissionservice.exception.ApiException;
import com.galsendevs.fichetransmissionservice.repository.parametrage.CreditTypeRepository;
import com.galsendevs.fichetransmissionservice.repository.parametrage.workflow.WorkflowDefinitionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreditTypeService {

    private final CreditTypeRepository repo;
    private final WorkflowDefinitionRepository workflowDefinitionRepository;

    @Transactional
    public CreditTypeResponse create(CreditTypeCreateRequest req) {
        if (repo.existsByCode(req.getCode())) {
            throw new ApiException(HttpStatus.CONFLICT, "CreditType code already exists: " + req.getCode(), "409");
        }

        WorkflowDefinition wd = null;
        if(req.getWorkflowDefinitionId() != null) {
            wd = workflowDefinitionRepository.findById(req.getWorkflowDefinitionId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Workflow not found", "404"));
        }

        CreditType c = CreditType.builder()
                .code(req.getCode())
                .libelle(req.getLibelle())
                .modeDeblocage(ModeDeblocage.valueOf(req.getModeDeblocage()))
                .workflowDefinition(wd)
                .businessGetterCode(req.getBusinessGetterCode())
                .calculationBasedOnRealNumber(req.getCalculationBasedOnRealNumber())
                .deferralPeriodManagement(req.getDeferralPeriodManagement())
                .interestType(req.getInterestType())
                .baseRateCode(req.getBaseRateCode())
                .marginValue(req.getMarginValue())
                .scheduleType(req.getScheduleType())
                .periodicityUnit(req.getPeriodicityUnit())
                .realAnnualNumberOfDays(req.getRealAnnualNumberOfDays())
                .periodUsedForCalculationInterestUnpaidAmount(req.getPeriodUsedForCalculationInterestUnpaidAmount())
                .capitalMaturity(req.getCapitalMaturity())
                .capitalPeriodicity(req.getCapitalPeriodicity())
                .interestRate(req.getInterestRate())
                .interestMaturity(req.getInterestMaturity())
                .interestPeriodicity(req.getInterestPeriodicity())
                .defaultRate(req.getDefaultRate())
                .feesAmount(req.getFeesAmount())
                .feesRate(req.getFeesRate())
                .feesMaturity(req.getFeesMaturity())
                .feesPeriodicity(req.getFeesPeriodicity())
                .feesCollectionMethod(req.getFeesCollectionMethod())
                .actorType(req.getActorType())
                .paymentMethod(req.getPaymentMethod())
                .distributedRate(req.getDistributedRate())
                .bankAccountBranch(req.getBankAccountBranch())
                .bankAccountCurrency(req.getBankAccountCurrency())
                .bankAccount(req.getBankAccount())
                .customerStoppageOverride(req.getCustomerStoppageOverride())
                .chargeRepaymentMethodAtImplementation(req.getChargeRepaymentMethodAtImplementation())
                .customerPaymentMethod(req.getCustomerPaymentMethod())
                .build();
        repo.save(c);
        return toResponse(c);
    }

    @Transactional(readOnly = true)
    public CreditTypeResponse get(String id) {
        return toResponse(repo.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "CreditType not found", "404")));
    }

    @Transactional
    public CreditTypeResponse update(String id, CreditTypeUpdateRequest req) {
        CreditType c = repo.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "CreditType not found", "404"));
        c.setLibelle(req.getLibelle());
        c.setModeDeblocage(ModeDeblocage.valueOf(req.getModeDeblocage()));
        c.setIsActive(req.getIsActive());
        c.setBusinessGetterCode(req.getBusinessGetterCode());
        c.setCalculationBasedOnRealNumber(req.getCalculationBasedOnRealNumber());
        c.setDeferralPeriodManagement(req.getDeferralPeriodManagement());
        c.setInterestType(req.getInterestType());
        c.setBaseRateCode(req.getBaseRateCode());
        c.setMarginValue(req.getMarginValue());
        c.setScheduleType(req.getScheduleType());
        c.setPeriodicityUnit(req.getPeriodicityUnit());
        c.setRealAnnualNumberOfDays(req.getRealAnnualNumberOfDays());
        c.setPeriodUsedForCalculationInterestUnpaidAmount(req.getPeriodUsedForCalculationInterestUnpaidAmount());
        c.setCapitalMaturity(req.getCapitalMaturity());
        c.setCapitalPeriodicity(req.getCapitalPeriodicity());
        c.setInterestRate(req.getInterestRate());
        c.setInterestMaturity(req.getInterestMaturity());
        c.setInterestPeriodicity(req.getInterestPeriodicity());
        c.setDefaultRate(req.getDefaultRate());
        c.setFeesAmount(req.getFeesAmount());
        c.setFeesRate(req.getFeesRate());
        c.setFeesMaturity(req.getFeesMaturity());
        c.setFeesPeriodicity(req.getFeesPeriodicity());
        c.setFeesCollectionMethod(req.getFeesCollectionMethod());
        c.setActorType(req.getActorType());
        c.setPaymentMethod(req.getPaymentMethod());
        c.setDistributedRate(req.getDistributedRate());
        c.setBankAccountBranch(req.getBankAccountBranch());
        c.setBankAccountCurrency(req.getBankAccountCurrency());
        c.setBankAccount(req.getBankAccount());
        c.setCustomerStoppageOverride(req.getCustomerStoppageOverride());
        c.setChargeRepaymentMethodAtImplementation(req.getChargeRepaymentMethodAtImplementation());
        c.setCustomerPaymentMethod(req.getCustomerPaymentMethod());

        WorkflowDefinition workflowDefinition = workflowDefinitionRepository.findById(req.getWorkflowDefinitionId()).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Workflow not found", "404"));
        c.setWorkflowDefinition(workflowDefinition);

        return toResponse(c);
    }

    @Transactional
    public void delete(String id) {
        if (!repo.existsById(id)) throw new ApiException(HttpStatus.NOT_FOUND, "CreditType not found", "404");
        repo.deleteById(id);
    }

    private CreditTypeResponse toResponse(CreditType c) {
        CreditTypeResponse r = new CreditTypeResponse();
        r.setId(c.getId());
        r.setCode(c.getCode());
        r.setLibelle(c.getLibelle());
        r.setModeDeblocage(c.getModeDeblocage().name());
        if(c.getWorkflowDefinition() != null) {
            r.setWorflowDefinitionId(c.getWorkflowDefinition().getId());
            r.setWorflowDefinitionName(c.getWorkflowDefinition().getName());
        }
        r.setIsActive(c.getIsActive());
        r.setBusinessGetterCode(c.getBusinessGetterCode());
        r.setCalculationBasedOnRealNumber(c.getCalculationBasedOnRealNumber());
        r.setDeferralPeriodManagement(c.getDeferralPeriodManagement());
        r.setInterestType(c.getInterestType());
        r.setBaseRateCode(c.getBaseRateCode());
        r.setMarginValue(c.getMarginValue());
        r.setScheduleType(c.getScheduleType());
        r.setPeriodicityUnit(c.getPeriodicityUnit());
        r.setRealAnnualNumberOfDays(c.getRealAnnualNumberOfDays());
        r.setPeriodUsedForCalculationInterestUnpaidAmount(c.getPeriodUsedForCalculationInterestUnpaidAmount());
        r.setCapitalMaturity(c.getCapitalMaturity());
        r.setCapitalPeriodicity(c.getCapitalPeriodicity());
        r.setInterestRate(c.getInterestRate());
        r.setInterestMaturity(c.getInterestMaturity());
        r.setInterestPeriodicity(c.getInterestPeriodicity());
        r.setDefaultRate(c.getDefaultRate());
        r.setFeesAmount(c.getFeesAmount());
        r.setFeesRate(c.getFeesRate());
        r.setFeesMaturity(c.getFeesMaturity());
        r.setFeesPeriodicity(c.getFeesPeriodicity());
        r.setFeesCollectionMethod(c.getFeesCollectionMethod());
        r.setActorType(c.getActorType());
        r.setPaymentMethod(c.getPaymentMethod());
        r.setDistributedRate(c.getDistributedRate());
        r.setBankAccountBranch(c.getBankAccountBranch());
        r.setBankAccountCurrency(c.getBankAccountCurrency());
        r.setBankAccount(c.getBankAccount());
        r.setCustomerStoppageOverride(c.getCustomerStoppageOverride());
        r.setChargeRepaymentMethodAtImplementation(c.getChargeRepaymentMethodAtImplementation());
        r.setCustomerPaymentMethod(c.getCustomerPaymentMethod());

        return r;
    }

    @Transactional(readOnly = true)
    public Page<CreditTypeResponse> search(String q, String code, Pageable pageable) {
        return repo.search(blankToNull(q), blankToNull(code), pageable)
                .map(this::toResponse);
    }

    private String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}

