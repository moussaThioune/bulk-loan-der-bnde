package org.stt.sib_service.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class AmplitudeApiException extends RuntimeException {
    private final HttpStatus status;
    private final String     description;

    public AmplitudeApiException(HttpStatus status, String message, String description) {
        super(message);
        this.status      = status;
        this.description = description;
    }
}
