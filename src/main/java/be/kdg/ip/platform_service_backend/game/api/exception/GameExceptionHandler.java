package be.kdg.ip.platform_service_backend.game.api.exception;

import be.kdg.ip.platform_service_backend.game.domain.game.exceptions.GameDomainException;
import be.kdg.ip.platform_service_backend.game.domain.lobby.exception.LobbyDomainException;
import be.kdg.ip.platform_service_backend.game.domain.session.exception.GameSessionDomainException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
public class GameExceptionHandler {

    @ExceptionHandler(GameDomainException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, Object> handleGameDomainException(GameDomainException ex) {
        return Map.of(
                "error", ex.getErrorCode(),
                "message", ex.getMessage(),
                "timestamp", Instant.now()
        );
    }

    @ExceptionHandler(LobbyDomainException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, Object> handleLobbyDomainException(LobbyDomainException ex) {
        return Map.of(
                "error", ex.getErrorCode(),
                "message", ex.getMessage(),
                "timestamp", Instant.now()
        );
    }

    @ExceptionHandler(GameSessionDomainException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, Object> handleGameSessionDomainException(GameSessionDomainException ex) {
        return Map.of(
                "error", ex.getErrorCode(),
                "message", ex.getMessage(),
                "timestamp", Instant.now()
        );
    }
}
