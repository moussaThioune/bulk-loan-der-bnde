package org.stt.sib_service.dto.amplitude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class CreateCompteRequestDTO {
    private String branchCode;
    private String currencyCode;
    private String customerCode;
    private String accountType;
}

