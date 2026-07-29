package org.stt.sib_service.dto.amplitude;
import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerLeadersListResultDTO {
    private List<CustomerLeadersDTO> customerLeaders;
}
