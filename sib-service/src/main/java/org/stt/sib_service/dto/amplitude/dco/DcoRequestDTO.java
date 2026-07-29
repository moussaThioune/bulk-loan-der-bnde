package org.stt.sib_service.dto.amplitude.dco;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DcoRequestDTO {

    @JsonProperty("DATE_COMPTABLE")
    private String dateComptable;

    @JsonProperty("DATE_PRESENTATION")
    private String datePresentation;
}