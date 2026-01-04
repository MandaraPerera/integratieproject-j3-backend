package be.kdg.ip.platform_service_backend.chat.api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
public class ChatExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Map<String, Object> handleRuntimeException(RuntimeException ex) {
        // Only handle chat-related exceptions
        if (ex.getMessage() != null && 
            (ex.getMessage().contains("AI service") || 
             ex.getMessage().contains("chat") ||
             ex.getMessage().contains("Failed to communicate"))) {
            return Map.of(
                    "error", "CHAT_SERVICE_ERROR",
                    "message", ex.getMessage(),
                    "timestamp", Instant.now()
            );
        }
        // Re-throw if not a chat-related exception
        throw ex;
    }
}

