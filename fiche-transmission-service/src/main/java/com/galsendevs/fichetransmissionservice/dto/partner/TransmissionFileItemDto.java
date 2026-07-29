package com.galsendevs.fichetransmissionservice.dto.partner;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.galsendevs.fichetransmissionservice.entite.loan.Rccm;
import com.galsendevs.fichetransmissionservice.enums.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TransmissionFileItemDto { // ==> DTO de DER

    @NotBlank
    @JsonProperty("reference_der")
    private String referenceDer;

    @NotBlank
    @JsonProperty("recipient_id")
    private String recipientId;

    @JsonProperty("firstname")
    private String firstname;

    @JsonProperty("lastname")
    private String lastname;

    @JsonProperty("gender")
    private Gender gender;

    @JsonProperty("address")
    private String address;

    @JsonProperty("date_of_birth")
    private LocalDate dateOfBirth;

    @JsonProperty("birthplace")
    private String birthplace;

    @JsonProperty("country")
    private String country;

    @JsonProperty("region")
    private String region;

    @JsonProperty("department")
    private String department;

    @JsonProperty("town")
    private String town;

    @Valid
    @JsonProperty("cid")
    private CidDto cid;

    @Valid
    @JsonProperty("phone")
    private PhoneDto phone;

    @JsonProperty("transfer_order_date")
    private LocalDate transferOrderDate;

    @JsonProperty("counter")
    private Counter counter;

    @JsonProperty("client_type")
    private ClientType clientType;

    @JsonProperty("structure_name")
    private String structureName;

    @JsonProperty("legal_form")
    private LegalForm legalForm;

    @JsonProperty("ninea")
    private String ninea;

    @Valid
    @JsonProperty("rccm")
    private Rccm rccm;

    @Valid
    @JsonProperty("files")
    private List<FileAttachmentDto> files;

    @Valid
    @JsonProperty("signatories")
    private List<SignatoryDto> signatories;

    @JsonProperty("rate_insurance_premium")
    private BigDecimal rateInsurancePremium;

    @JsonProperty("loan_type")
    private String loanType;

    @JsonProperty("project_title")
    private String projectTitle;

    @JsonProperty("code_sector")
    private String codeSector;            // CODIFICATION_CODE_SECTOR

    @JsonProperty("code_activity")
    private String codeActivity;          // CODIFICATION_CODE_ACTIVITY

    @JsonProperty("financial_product")
    private String financialProduct;      // ex: "DETTE"

    @JsonProperty("project_designation")
    private String projectDesignation;

    @JsonProperty("portfolio_manager")
    private String portfolioManager;

    // ── Comité d'investissement ───────────────────────────────
    @JsonProperty("status")
    private SendStatus status;

    @JsonProperty("committee_date")
    private LocalDate committeeDate;

    @JsonProperty("committee_reference")
    private String committeeReference;

    @JsonProperty("amount_awarded")
    private BigDecimal amountAwarded;

    @JsonProperty("amount_contributed")
    private BigDecimal amountContributed;

    @JsonProperty("amount_requested")
    private BigDecimal amountRequested;

    @JsonProperty("conditions_pecedent")
    private String conditionsPrecedent;

    @Valid
    @JsonProperty("loan_terms")
    private List<LoanTermDto> loanTerms;
}