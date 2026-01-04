package be.kdg.ip.platform_service_backend.game.domain.game.exceptions;

import be.kdg.ip.platform_service_backend.shared.exception.DomainException;

public class GameNotPurchasedException extends DomainException {
    public GameNotPurchasedException() {
        super("GAME_NOT_PURCHASED", "Game is not purchased by the player");
    }
}
