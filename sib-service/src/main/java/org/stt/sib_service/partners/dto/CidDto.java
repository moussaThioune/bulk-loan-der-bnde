package org.stt.sib_service.partners.dto;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.stt.sib_service.partners.enums.CidType;

import java.time.LocalDate;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CidDto {

    @NotNull
    @JsonProperty("issue_date")
    private LocalDate issueDate;

    @NotNull
    @JsonProperty("expire_date")
    private LocalDate expireDate;

    @NotNull
    @JsonProperty("type")
    private CidType type;

    @NotBlank
    @JsonProperty("number")
    private String number;
}