package com.galsendevs.fichetransmissionservice.dto.partner;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class RccmDto {

    @JsonProperty("issue_place")
    private String issuePlace;

    @JsonProperty("issue_date")
    private LocalDate issueDate;

    @JsonProperty("number")
    private String number;
}