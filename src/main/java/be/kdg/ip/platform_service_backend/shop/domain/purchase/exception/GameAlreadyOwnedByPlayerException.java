package be.kdg.ip.platform_service_backend.shop.domain.purchase.exception;

public class GameAlreadyOwnedByPlayerException extends PurchaseDomainException {
    public GameAlreadyOwnedByPlayerException() {
        super("GAME_ALREADY_OWNED", "This player has already purchased this game.");
    }
}
