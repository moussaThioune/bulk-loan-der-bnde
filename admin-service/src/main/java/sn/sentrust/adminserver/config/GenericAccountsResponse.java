package sn.sentrust.adminserver.config;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter

public class GenericAccountsResponse<T> {
    private String status;
    private String message;
    private T data;

    public GenericAccountsResponse(String s) {
    }
}
