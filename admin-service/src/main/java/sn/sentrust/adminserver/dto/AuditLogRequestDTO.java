package sn.sentrust.adminserver.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class AuditLogRequestDTO {
    private String action;
    private String entityName;
    private String entityId;
    private Object oldValues;
    private Object newValues;
    private String description;
}
