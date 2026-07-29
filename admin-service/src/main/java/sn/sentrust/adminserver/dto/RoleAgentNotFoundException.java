package sn.sentrust.adminserver.dto;

public class RoleAgentNotFoundException extends RuntimeException {
    public RoleAgentNotFoundException(String message) {
        super(message);
    }
}

