package be.kdg.ip.platform_service_backend.game.domain.game.exceptions;

public class GameNotActiveException extends GameDomainException {
    public GameNotActiveException() {
        super("GAME_NOT_ACTIVE", "Game is not active");
    }
}
