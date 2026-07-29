package org.stt.sib_service.partners.dto;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import java.time.LocalDate;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RccmDto {

    @JsonProperty("issue_place")
    private String issuePlace;

    @JsonProperty("issue_date")
    private LocalDate issueDate;

    @JsonProperty("number")
    private String number;
}