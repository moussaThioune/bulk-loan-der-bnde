package org.stt.sib_service.dto.amplitude.agence;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AgenceResponseDTO {

    @JsonProperty("Agences")
    private AgencesBlock agences;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AgencesBlock {

        @JsonProperty("Agence")
        private List<AgenceItem> agence;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AgenceItem {

        @JsonProperty("CODE_AGENCE")
        private String codeAgence;

        @JsonProperty("LIBELLE_AGENCE")
        private String libelleAgence;
    }
}
