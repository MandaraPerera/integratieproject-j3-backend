package be.kdg.ip.platform_service_backend.shop.domain.purchase.exception;

import be.kdg.ip.platform_service_backend.shared.exception.DomainException;

public class GameAlreadyOwnedByPlayerException extends DomainException {
    public GameAlreadyOwnedByPlayerException() {
        super("GAME_ALREADY_OWNED", "This player has already purchased this game.");
    }
}
