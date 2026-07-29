package com.galsendevs.fichetransmissionservice.dto.transmissionFile;

import com.galsendevs.fichetransmissionservice.enums.DeadlineMode;
import com.galsendevs.fichetransmissionservice.enums.TermPriority;
import com.galsendevs.fichetransmissionservice.enums.TermType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class LoanRequestDTO {

    // Partner Info
    @NotBlank(message = "Parnter id  is required")
    private String partner;

    private String idempotencyKey;

    // Customer Info
    @NotBlank(message = "customerCode is required")
    private String customerCode;
    @NotBlank(message = "customerName is required")
    private String customerName;
    @NotBlank(message = "Account number is required")
    private String accountNumber;
    @NotBlank(message = "Account branch is required")
    private String accountBranch;
    @NotBlank(message = "Account currency is required")
    private String accountCurrency;

    //Si personne morale
    private String leaderCode; // C'est le code représentant
    private String leaderName; // C'est le nom représentant
    private String leaderPosition; // C'est le poste occupé représentant

    private String countryCode;
    private String countryName;

    private String regionCode;
    private String regionName;

    private String departmentCode;
    private String departmentName;

    private String townCode;
    private String townName;

    // Loan Info
    @NotBlank(message = "Loan type code is required")
    private String loanType;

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
    private Boolean graceTotal = false;

    @NotNull
    private BigDecimal interestRateYear;

    private Integer deferredInMonths;

    @NotNull
    private Integer durationInMonths;

    @NotNull
    private DeadlineMode deadlineMode;

    private String sourceOfFunding;

    private String guarantee;

    private String lessorAcronym;
    private String lessorName;

    private Integer quotePart;

    private TermPriority termPriority;

    private TermType termType;

    @NotNull
    private BigDecimal amountRequested;

    @Valid
    private List<DisbursementDTO> disbursement;

    @Valid
    private List<FileDTO> files;
}
