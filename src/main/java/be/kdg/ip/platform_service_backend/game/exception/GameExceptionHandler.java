package be.kdg.ip.platform_service_backend.game.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
public class GameExceptionHandler {

    @ExceptionHandler(GameNotActiveException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, Object> handleGameNotActive(GameNotActiveException ex) {
        return Map.of(
                "error", "GAME_INACTIVE",
                "message", ex.getMessage(),
                "timestamp", Instant.now()
        );
    }

    @ExceptionHandler(PlayerIsNotHostException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, Object> handleGameNotActive(PlayerIsNotHostException ex) {
        return Map.of(
                "error", "PLAYER_NOT_HOST",
                "message", ex.getMessage(),
                "timestamp", Instant.now()
        );
    }
}
