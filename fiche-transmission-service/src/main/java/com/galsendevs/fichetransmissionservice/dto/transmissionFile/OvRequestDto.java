package com.galsendevs.fichetransmissionservice.dto.transmissionFile;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class OvRequestDto {

    @JsonProperty("date_ov")
    private LocalDate dateOv;

    @JsonProperty("numero_ov")
    private String numeroOv;

    @JsonProperty("montant_ov")
    private BigDecimal montantOv;

    @NotBlank(message = "account_number is required")
    @JsonProperty("account_number")
    private String accountNumber;

    @NotBlank(message = "partner_code is required")
    @JsonProperty("partner_code")
    private String partnerCode;

    @JsonProperty("url_ov")
    private String urlOv;

    @NotNull(message = "beneficiaries is required")
    private List<BeneficiaryDto> beneficiaries;
}
