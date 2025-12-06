package be.kdg.ip.platform_service_backend.game.exception;

public class GameNotActiveException extends IllegalStateException {
    public GameNotActiveException(String message) {
        super(message);
    }
}
