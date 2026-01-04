package be.kdg.ip.platform_service_backend.game.domain.game.exceptions;

import be.kdg.ip.platform_service_backend.shared.exception.DomainException;

public class GameNotActiveException extends DomainException {
    public GameNotActiveException() {
        super("GAME_NOT_ACTIVE", "Game is not active");
    }
}
