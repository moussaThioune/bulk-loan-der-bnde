package sn.sentrust.adminserver.dto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class RoleDTO {
    private String roleId;
    private RoleNameDTO name;
}
