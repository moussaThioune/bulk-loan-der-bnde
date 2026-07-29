package org.stt.sib_service.exception;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class AliasNotFoundException extends RuntimeException {

    public AliasNotFoundException() {
        super();
    }

    public AliasNotFoundException(String message) {
        super(message);
    }

    public AliasNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public AliasNotFoundException(Throwable cause) {
        super(cause);
    }
}

