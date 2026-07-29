package com.galsendevs.fichetransmissionservice.entite.parametrage;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.galsendevs.fichetransmissionservice.enums.DeadlineMode;
import com.galsendevs.fichetransmissionservice.enums.FileStatus;
import com.galsendevs.fichetransmissionservice.enums.TermPriority;
import com.galsendevs.fichetransmissionservice.enums.TermType;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransmissionFileDto {

    private String id;

    // Info partenaire
    private String partnerId;
    private String partnerName;

    private String partenerReference;
    private String idempotencyKey;
    private boolean sentToPartner;
    private LocalDateTime sentDate;
    private boolean sentAuto;

    // Info client
    private String customerCode;
    private String customerName;
    private String accountNumber;
    private String accountBranch;
    private String accountCurrency;

    // Loan info
    private String loanTypeId;
    private String loanTypeCode;
    private String loanTypeName;
    private BigDecimal rateInsurancePremium;
    private String projectTitle;
    private String activityCode;
    private String activityName;
    private String subActivityCode;
    private String subActivityName;
    private String financialProduct;
    private String projectDesignation;
    private String portfolioManagerNumber;
    private String portfolioManagerName;

    // Loan Term
    private Boolean graceTotal;
    private BigDecimal interestRateYear;
    private Integer deferredInMonths;
    private Integer durationInMonths;
    private DeadlineMode deadlineMode;
    private String sourceOfFunding;
    private String guarantee;
    private String lessorAcronym;
    private String lessorName;
    private Integer quotePart;
    private TermPriority termPriority;
    private TermType termType;

    // Committee information
    private LocalDate committeeDate;
    private String committeeReference;
    private BigDecimal amountAwarded;
    private BigDecimal amountContributed;
    private BigDecimal amountRequested;
    private String conditionsPecedent;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dateCreation;
    private String createdByUser;

    private FileStatus status;

    private List<DisbursementDto> disbursements;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dateValidation;
    private String validatedByUser;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dateValidationCommittee;
    private String commetteValidatedByUser;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dateCancelation;
    private String canceledByUser;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dateReject;
    private String rejectedByUser;
}