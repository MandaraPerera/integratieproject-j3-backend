package be.kdg.ip.platform_service_backend.user.api.exception;

import be.kdg.ip.platform_service_backend.user.domain.friendship.exception.FriendshipDomainException;
import be.kdg.ip.platform_service_backend.user.domain.player.exception.PlayerDomainException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
public class UserExceptionHandler {

    @ExceptionHandler(FriendshipDomainException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, Object> handleFriendshipDomainException(FriendshipDomainException ex) {
        return Map.of(
                "error", ex.getErrorCode(),
                "message", ex.getMessage(),
                "timestamp", Instant.now()
        );
    }

    @ExceptionHandler(PlayerDomainException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, Object> handlePlayerDomainException(PlayerDomainException ex) {
        return Map.of(
                "error", ex.getErrorCode(),
                "message", ex.getMessage(),
                "timestamp", Instant.now()
        );
    }
}
