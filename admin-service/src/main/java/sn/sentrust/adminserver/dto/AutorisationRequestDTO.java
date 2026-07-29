package sn.sentrust.adminserver.dto;

import lombok.*;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class AutorisationRequestDTO {
    private String roleCode;
    private List<String> privilleges;
}
