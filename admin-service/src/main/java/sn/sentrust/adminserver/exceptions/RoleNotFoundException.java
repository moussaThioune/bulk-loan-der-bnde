package sn.sentrust.adminserver.exceptions;

public class RoleNotFoundException extends RuntimeException {
    public RoleNotFoundException(Long roleId) {
        super("Rôle avec ID " + roleId + " non trouvé.");
    }
}

