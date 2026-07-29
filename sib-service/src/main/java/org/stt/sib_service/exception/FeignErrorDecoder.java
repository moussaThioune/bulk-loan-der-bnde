package org.stt.sib_service.exception;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.*;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import java.io.IOException;
import java.util.Map;

@Slf4j
public class FeignErrorDecoder implements ErrorDecoder {

    private final ObjectMapper     objectMapper = new ObjectMapper();
    private final ErrorDecoder     defaultDecoder = new Default();

    @Override
    public Exception decode(String methodKey, Response response) {

        HttpStatus status = HttpStatus.resolve(response.status());
        String message     = "Erreur interne du serveur";
        String description = "Une erreur inattendue s'est produite.";

        try {
            if (response.body() != null) {
                var body = objectMapper.readValue(
                        response.body().asInputStream(),
                        new com.fasterxml.jackson.core.type.TypeReference<Map<String, String>>() {}
                );
                message     = body.getOrDefault("message",     message);
                description = body.getOrDefault("description", description);
            }
        } catch (IOException e) {
            log.warn("Impossible de désérialiser le corps de l'erreur Feign", e);
        }

        return switch (response.status()) {
            case 400 -> new AmplitudeApiException(HttpStatus.BAD_REQUEST,            message, description);
            case 404 -> new AmplitudeApiException(HttpStatus.NOT_FOUND,              message, description);
            case 405 -> new AmplitudeApiException(HttpStatus.METHOD_NOT_ALLOWED,     message, description);
            case 406 -> new AmplitudeApiException(HttpStatus.NOT_ACCEPTABLE,         message, description);
            case 415 -> new AmplitudeApiException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, message, description);
            case 500 -> new AmplitudeApiException(HttpStatus.INTERNAL_SERVER_ERROR,  message, description);
            case 501 -> new AmplitudeApiException(HttpStatus.NOT_IMPLEMENTED,        message, description);
            case 503 -> new AmplitudeApiException(HttpStatus.SERVICE_UNAVAILABLE,    message, description);
            default  -> defaultDecoder.decode(methodKey, response);
        };
    }
}