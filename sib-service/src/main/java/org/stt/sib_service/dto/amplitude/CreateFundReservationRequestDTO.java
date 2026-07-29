package org.stt.sib_service.dto.amplitude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateFundReservationRequestDTO {
    private String accountBranch;
    private String accountCurrency;
    private String accountNumber;
    private String branch;
    private Double amount;
    private String maturityDate;
}