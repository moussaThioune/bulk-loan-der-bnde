package org.stt.sib_service.dto.amplitude;
import lombok.*;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerLeadersResultDTO {

    private String statusCode;
    private String message;
    private List<LeaderDetailDTO> leaders;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LeaderDetailDTO {

        // Identifiant du dirigeant
        private String leaderCode;
        private String leaderName;
        private String leaderType;
        private String leaderPosition;
        private String orderNumber;

        // Informations personnelles
        private String lastName;
        private String firstName;

        // Nationalité
        private String nationalityCode;
        private String nationalityDesignation;

        // Client lié
        private String customerNumber;
        private String customerDisplayedName;
    }
}