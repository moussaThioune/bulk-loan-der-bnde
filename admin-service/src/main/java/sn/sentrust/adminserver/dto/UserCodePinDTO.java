package sn.sentrust.adminserver.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@AllArgsConstructor
@NoArgsConstructor
@Data
public class UserCodePinDTO {
    private String customerCode;
    private String codePin;
}
