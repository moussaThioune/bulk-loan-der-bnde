package com.galsendevs.fichetransmissionservice.dto.partner;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class AmortizationScheduleDto {
    @NotBlank(message = "La référence DER est obligatoire")
    @JsonProperty("reference_der")
    private String referenceDer;

    @NotEmpty(message = "La liste des amortissements ne peut pas être vide")
    @Valid
    @JsonProperty("amortizations")
    private List<AmortizationDto> amortizations;
}