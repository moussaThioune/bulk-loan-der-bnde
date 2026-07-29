package org.stt.sib_service.partners.dto;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.stt.sib_service.partners.enums.DeadlineMode;
import org.stt.sib_service.partners.enums.TermPriority;
import org.stt.sib_service.partners.enums.TermType;
import java.math.BigDecimal;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class LoanTermDto {

    @JsonProperty("grace_total")
    private Boolean graceTotal;

    @NotNull
    @JsonProperty("amount")
    private BigDecimal amount;

    @JsonProperty("interest_rate_year")
    private Integer interestRateYear;

    @JsonProperty("deferred_in_months")
    private Integer deferredInMonths;

    @JsonProperty("duration_in_months")
    private Integer durationInMonths;

    @JsonProperty("deadline_mode")
    private DeadlineMode deadlineMode;

    @JsonProperty("financing_type")
    private String financingType;

    @JsonProperty("source_of_funding")
    private String sourceOfFunding;

    @JsonProperty("guarantee")
    private String guarantee;

    @JsonProperty("lessor_acronym")
    private String lessorAcronym;

    @JsonProperty("lessor_name")
    private String lessorName;

    @Valid
    @JsonProperty("disbursement")
    private List<DisbursementDto> disbursement;

    @JsonProperty("quote_part")
    private Integer quotePart;

    @JsonProperty("term_priority")
    private TermPriority termPriority;

    @JsonProperty("term_type")
    private TermType termType;
}