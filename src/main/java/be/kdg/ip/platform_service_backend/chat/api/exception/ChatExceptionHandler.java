package be.kdg.ip.platform_service_backend.chat.api.exception;

import be.kdg.ip.platform_service_backend.chat.exception.AiServiceCommunicationException;
import be.kdg.ip.platform_service_backend.chat.exception.AiServiceNullResponseException;
import be.kdg.ip.platform_service_backend.chat.exception.AiServiceUrlConfigurationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
public class ChatExceptionHandler {

    @ExceptionHandler(AiServiceCommunicationException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public Map<String, Object> handleAiServiceCommunicationException(AiServiceCommunicationException ex) {
        return Map.of(
                "error", ex.getErrorCode(),
                "message", ex.getMessage(),
                "service", ex.getServiceName(),
                "timestamp", Instant.now()
        );
    }

    @ExceptionHandler(AiServiceNullResponseException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public Map<String, Object> handleAiServiceNullResponseException(AiServiceNullResponseException ex) {
        return Map.of(
                "error", ex.getErrorCode(),
                "message", ex.getMessage(),
                "service", ex.getServiceName(),
                "timestamp", Instant.now()
        );
    }

    @ExceptionHandler(AiServiceUrlConfigurationException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Map<String, Object> handleAiServiceUrlConfigurationException(AiServiceUrlConfigurationException ex) {
        return Map.of(
                "error", ex.getErrorCode(),
                "message", ex.getMessage(),
                "service", ex.getServiceName(),
                "timestamp", Instant.now()
        );
    }
}

