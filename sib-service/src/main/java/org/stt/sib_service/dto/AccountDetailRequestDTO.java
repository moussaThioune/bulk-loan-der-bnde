package org.stt.sib_service.dto;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class AccountDetailRequestDTO {

    @JsonProperty("branch")
    private String branch;

    @JsonProperty("currency")
    private String currency;

    @JsonProperty("account")
    private String account;

}
