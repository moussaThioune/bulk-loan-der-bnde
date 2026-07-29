package com.galsendevs.fichetransmissionservice.dto.partner;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.galsendevs.fichetransmissionservice.enums.CidType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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