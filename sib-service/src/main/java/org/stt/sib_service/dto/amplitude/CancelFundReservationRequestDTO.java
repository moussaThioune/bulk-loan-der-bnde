package org.stt.sib_service.dto.amplitude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CancelFundReservationRequestDTO {
    private String branch;
    private String operation;
    private String event;
    private String nature;
}