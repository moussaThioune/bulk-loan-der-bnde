package com.galsendevs.fichetransmissionservice.dto.transmissionFile;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class LoanTermDTO {
    private boolean graceTotal;
    private BigDecimal amount;
    private Integer interestRateYear;
    private Integer deferredInMonths;
    private Integer durationInMonths;
    private String deadlineMode; // ENUM_DEADLINE_MODE
    private String financingType; // ENUM_FINANCING_TYPE
    private String sourceOfFunding;
    private String guarantee;
    private String lessorAcronym;
    private String lessorName;
    private Integer quotePart;
    private String termPriority; // ENUM_TERM_PRIORITY
    private String termType; // ENUM_TERM_TYPE
    @JsonProperty("disbursement")
    private List<DisbursementDTO> disbursement;
}

