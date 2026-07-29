package com.galsendevs.fichetransmissionservice.dto.transmissionFile;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class TransmissionFileDTO {
    private String referenceDer;

    // Informations bénéficiaire
    private String firstname;
    private String lastname;
    private String gender; // ENUM_GENDER
    private String address;
    private LocalDate dateOfBirth;
    private String birthplace;
    private String country; // CODIFICATION_COUNTRY
    private String region; // CODIFICATION_REGION
    private String department; // CODIFICATION_DEPARTMENT
    private String town; // CODIFICATION_TOWN
    private CidDTO cid;
    private PhoneDTO phone;

    // Formalisation
    private LocalDate transferOrderDate;
    private String counter; // ENUM_COUNTER
    private String clientType; // ENUM_CLIENT_TYPE
    private String structureName;
    private String legalForm; // ENUM_LEGAL_FORM
    private String ninea;
    private RccmDTO rccm;

    // Informations prêt
    private Integer rateInsurancePremium;
    private String loanType; // ENUM_LOAN_TYPE
    private String projectTitle;
    private String codeSector; // CODIFICATION_CODE_SECTOR
    private String codeActivity; // CODIFICATION_CODE_ACTIVITY
    private String financialProduct; // DETTE
    private String projectDesignation;
    private String portfolioManager;
    private BigDecimal amountRequested;

    // Comité d’investissement
    private String status; // ENUM_STATUS
    private LocalDate committeeDate;
    private String committeeReference;
    private BigDecimal amountAwarded;
    private BigDecimal amountContributed;
    private String conditionsPecedent;

    // Co-financement, garantie, prêt
    @JsonProperty("loan_terms")
    private List<LoanTermDTO> loanTerms;
}
