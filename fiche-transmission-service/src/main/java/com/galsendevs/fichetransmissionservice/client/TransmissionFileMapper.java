package com.galsendevs.fichetransmissionservice.client;
import com.galsendevs.fichetransmissionservice.entite.loan.Disbursement;
import com.galsendevs.fichetransmissionservice.entite.loan.TransmissionFile;
import com.galsendevs.fichetransmissionservice.entite.parametrage.DisbursementDto;
import com.galsendevs.fichetransmissionservice.entite.parametrage.TransmissionFileDto;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.stream.Collectors;

@Component
public class TransmissionFileMapper {

    public TransmissionFileDto toDto(TransmissionFile entity) {
        if (entity == null) return null;

        return TransmissionFileDto.builder()
                .id(entity.getId())
                .partnerId(entity.getPartner() != null ? entity.getPartner().getId() : null)
                .partnerName(entity.getPartner() != null ? entity.getPartner().getCode() : null)
                .partenerReference(entity.getPartenerReference())
                .idempotencyKey(entity.getIdempotencyKey())
                .sentToPartner(entity.isSentToPartner())
                .sentDate(entity.getSentDate())
                .sentAuto(entity.isSentAuto())
                .customerCode(entity.getCustomerCode())
                .customerName(entity.getCustomerName())
                .accountNumber(entity.getAccountNumber())
                .accountBranch(entity.getAccountBranch())
                .accountCurrency(entity.getAccountCurrency())
                .loanTypeId(entity.getLoanType() != null ? entity.getLoanType().getId() : null)
                .loanTypeCode(entity.getLoanType() != null ? entity.getLoanType().getCode() : null)
                .loanTypeName(entity.getLoanType() != null ? entity.getLoanType().getCode() : null)
                .rateInsurancePremium(entity.getRateInsurancePremium())
                .projectTitle(entity.getProjectTitle())
                .activityCode(entity.getActivityCode())
                .activityName(entity.getActivityName())
                .subActivityCode(entity.getSubActivityCode())
                .subActivityName(entity.getSubActivityName())
                .financialProduct(entity.getFinancialProduct())
                .projectDesignation(entity.getProjectDesignation())
                .portfolioManagerNumber(entity.getPortfolioManagerNumber())
                .portfolioManagerName(entity.getPortfolioManagerName())

                .graceTotal(entity.getGraceTotal())
                .interestRateYear(entity.getInterestRateYear())
                .deferredInMonths(entity.getDeferredInMonths())
                .durationInMonths(entity.getDurationInMonths())
                .deadlineMode(entity.getDeadlineMode())
                .sourceOfFunding(entity.getSourceOfFunding())
                .guarantee(entity.getGuarantee())
                .lessorAcronym(entity.getLessorAcronym())
                .lessorName(entity.getLessorName())
                .quotePart(entity.getQuotePart())
                .termPriority(entity.getTermPriority())
                .termType(entity.getTermType())

                .committeeDate(entity.getCommitteeDate())
                .committeeReference(entity.getCommitteeReference())
                .amountAwarded(entity.getAmountAwarded())
                .amountContributed(entity.getAmountContributed())
                .amountRequested(entity.getAmountRequested())
                .conditionsPecedent(entity.getConditionsPecedent())

                .dateCreation(entity.getDateCreation())
                .createdByUser(entity.getCreatedByUser())
                .status(entity.getStatus())
                .disbursements(entity.getDisbursements() != null
                        ? entity.getDisbursements().stream()
                        .map(this::toDisbursementDto)
                        .collect(Collectors.toList())
                        : new ArrayList<>())

                .dateValidation(entity.getDateValidation())
                .validatedByUser(entity.getValidatedByUser())
                .dateValidationCommittee(entity.getDateValidationCommittee())
                .commetteValidatedByUser(entity.getCommetteValidatedByUser())
                .dateCancelation(entity.getDateCancelation())
                .canceledByUser(entity.getCanceledByUser())
                .dateReject(entity.getDateReject())
                .rejectedByUser(entity.getRejectedByUser())
                .build();
    }

    private DisbursementDto toDisbursementDto(Disbursement disbursement) {
        return DisbursementDto.builder()
                .id(disbursement.getId())
                .disbursementDestination(disbursement.getDisbursementDestination())
                .account(disbursement.getAccount())
                .description(disbursement.getDescription())
                .disbursementPart(disbursement.getDisbursementPart())
                .disbursementAmount(disbursement.getDisbursementAmount())
                .build();
    }
}