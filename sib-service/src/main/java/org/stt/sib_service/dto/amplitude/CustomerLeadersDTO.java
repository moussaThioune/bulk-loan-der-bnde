package org.stt.sib_service.dto.amplitude;
import lombok.*;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerLeadersDTO {
    private String leaderCode;
    private String name;
    private String leaderType;
    private String leaderPosition;
    private String orderNumber;
    private String lastName;
    private String firstName;
    private String nationalityCode;
    private String nationalityDesignation;
    private String customerNumber;
    private String customerDisplayedName;
}