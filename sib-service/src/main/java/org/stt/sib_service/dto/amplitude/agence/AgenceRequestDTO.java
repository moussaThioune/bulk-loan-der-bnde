package org.stt.sib_service.dto.amplitude.agence;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgenceRequestDTO {

    @JsonProperty("Agences")
    private AgencesBlock agences;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AgencesBlock {

        @JsonProperty("Agence")
        private List<AgencePayload> agence;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AgencePayload {

        @JsonProperty("Code_Agence")
        private String codeAgence;

        @JsonProperty("Libelle_Agence")
        private String libelleAgence;

        @JsonProperty("Region_Agence")
        private String regionAgence;

        @JsonProperty("longitude")
        private String longitude;

        @JsonProperty("lattitude")
        private String lattitude;
    }
}
