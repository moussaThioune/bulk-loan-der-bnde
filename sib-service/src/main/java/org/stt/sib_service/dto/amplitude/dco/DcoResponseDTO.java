package org.stt.sib_service.dto.amplitude.dco;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;


@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DcoResponseDTO {

    @JsonProperty("DATE_COMPTABLE")
    private String dateComptable;

    @JsonProperty("DATE_PRESENTATION")
    private String datePresentation;
}