package sn.sentrust.adminserver.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class AutorisationDTO {
    private String id;
    private String roleCode;
    private String privillegeCode;
}
